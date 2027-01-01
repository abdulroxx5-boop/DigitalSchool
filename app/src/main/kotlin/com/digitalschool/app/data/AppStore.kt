package com.digitalschool.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App-wide session state backed by Room via [Repository]. The public API from Stage 1d is kept
 * (children, sessionLog, storyBookmarks, recordEvent, countOf) so screens did not have to change
 * their read patterns; the durable source of truth is now the database, and this facade is kept
 * in sync with it. Nothing here invents data — lists only ever mirror real records.
 */
object AppStore {
    enum class SessionEventType { LESSON_COMPLETED, GAME_PLAYED, DRAWING_SAVED, DRAWING_DELETED, STORY_OPENED, READING_COMPLETED, WRITING_COMPLETED, SPEAKING_PRACTICED }

    data class SessionEvent(val type: SessionEventType, val atMillis: Long)

    val children = mutableStateListOf<Child>()
    val sessionLog = mutableStateListOf<SessionEvent>()
    /** Keyed by "$childId|$storyId" so bookmarks are isolated per child. */
    val storyBookmarks = mutableStateMapOf<String, Int>()
    /** Keyed by childId — lesson IDs completed with a real recorded attempt transaction. */
    val completedLessons = mutableStateMapOf<String, Set<String>>()
    /** Keyed by childId — append-only completion history powering revision scheduling. */
    val completionHistory = mutableStateMapOf<String, List<com.digitalschool.app.engine.CompletionRecord>>()

    var currentChildId by mutableStateOf<String?>(null)
        private set

    val currentChild: Child?
        get() = children.firstOrNull { it.id == currentChildId }

    val completedForCurrentChild: Set<String>
        get() = currentChildId?.let { completedLessons[it] } ?: emptySet()

    /** Accumulated screen time (milliseconds) for the current child, including the live session. */
    var screenTimeMillis by mutableStateOf(0L)
        private set

    /** Wall-clock millis when the current child's session started, or null if no session is active. */
    private var sessionStartMillis: Long? = null

    private var screenTimeStore: ScreenTimeStore? = null

    fun completionHistoryForChild(childId: String?): Map<String, List<com.digitalschool.app.engine.CompletionRecord>> {
        val records = childId?.let { completionHistory[it] } ?: emptyList()
        return records.groupBy { it.lessonId }
    }

    fun init(context: android.content.Context) {
        val repo = Repository.init(context)
        screenTimeStore = ScreenTimeStore(context)
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            repo.loadCatalog()
        }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            // Voice toggle persists across restarts; the engine itself warms up lazily on first use.
            com.digitalschool.app.audio.VoiceNarrator.setPersisted(VoiceSettingsStore(context).current())
        // Seed the exact-text narration registry (bundled MP3 clips, build-time synthetic).
        com.digitalschool.app.audio.NarrationRegistry.seedRegistry()
        }
    }

    fun replaceChildren(updated: List<Child>) {
        children.clear()
        children.addAll(updated)
    }

    fun replaceSessionLog(updated: List<SessionEvent>) {
        sessionLog.clear()
        sessionLog.addAll(updated)
    }

    fun replaceBookmarks(childId: String, marks: Map<String, Int>) {
        val prefix = "$childId|"
        storyBookmarks.keys.filter { it.startsWith(prefix) }.forEach { storyBookmarks.remove(it) }
        marks.forEach { (storyId, page) -> storyBookmarks[prefix + storyId] = page }
    }

    fun replaceCompletedLessons(childId: String, lessonIds: Set<String>) {
        completedLessons[childId] = lessonIds
    }

    fun replaceCompletionHistory(childId: String, records: List<com.digitalschool.app.engine.CompletionRecord>) {
        completionHistory[childId] = records
    }

    /** Durable attempt transaction + session event. Called once when a lesson reaches SUMMARY. */
    fun recordLessonCompletion(lessonId: String, attempts: List<com.digitalschool.app.engine.AttemptRecord>, stepCount: Int) {
        val childId = currentChildId ?: return
        val atMillis = System.currentTimeMillis()
        Repository.get()?.recordLessonCompletion(childId, lessonId, attempts, atMillis, stepCount)
        recordEvent(SessionEventType.LESSON_COMPLETED)
    }

    /** Re-attempts the pack load after a visible failure — never a silent retry. */
    fun retryCatalog() {
        val repo = Repository.get() ?: return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            repo.loadCatalog()
        }
    }

    fun addChild(nickname: String, classLevel: ClassLevel, avatarIndex: Int, lessonLanguage: String): Child {
        val child = Child(
            id = Repository.get()?.newChildId() ?: ("child-" + java.util.UUID.randomUUID().toString()),
            nickname = nickname,
            classLevel = classLevel,
            avatarIndex = avatarIndex,
            lessonLanguage = lessonLanguage,
        )
        children.add(child)
        Repository.get()?.insertChild(child, System.currentTimeMillis())
        currentChildId = child.id
        return child
    }

    /** Switches the active child. Finalizes the previous child's screen-time session and starts a new one. */
    fun setCurrentChild(id: String) {
        finalizeCurrentSession()
        currentChildId = id
        Repository.get()?.setCurrentChild(id)
        sessionLog.clear()
        startSession()
        // Load this child's accumulated screen time from persistent storage.
        screenTimeStore?.let { store ->
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
                val total = store.current(id)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    screenTimeMillis = total
                }
            }
        }
    }

    /** Call when the app comes to the foreground — starts/stretches the current child's session. */
    fun resumeSession() {
        startSession()
    }

    /** Call when the app goes to the background — finalizes the current child's screen-time session. */
    fun pauseSession() {
        finalizeCurrentSession()
    }

    private fun startSession() {
        sessionStartMillis = System.currentTimeMillis()
    }

    /** Adds the elapsed time since sessionStartMillis to the current child's accumulated screen time. */
    private fun finalizeCurrentSession() {
        val childId = currentChildId ?: return
        val start = sessionStartMillis ?: return
        val now = System.currentTimeMillis()
        val elapsed = now - start
        if (elapsed > 0) {
            screenTimeStore?.let { store ->
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
                    store.add(childId, elapsed)
                    val total = store.current(childId)
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        screenTimeMillis = total
                    }
                }
            }
        }
        sessionStartMillis = null
    }

    fun recordEvent(type: SessionEventType) {
        val childId = currentChildId ?: return // activity always belongs to a child profile
        sessionLog.add(SessionEvent(type, System.currentTimeMillis()))
        Repository.get()?.recordEvent(type, childId)
    }

    fun countOf(type: SessionEventType): Int = sessionLog.count { it.type == type }

    fun bookmarkFor(childId: String?, storyId: String): Int =
        childId?.let { storyBookmarks["$it|$storyId"] } ?: 0

    fun setBookmark(childId: String?, storyId: String, page: Int) {
        if (childId == null) return
        storyBookmarks["$childId|$storyId"] = page
        Repository.get()?.setBookmark(childId, storyId, page)
    }

    /** Called only after the parent's explicit confirmation. Room cascades the child's records. */
    fun deleteChild(childId: String, onDone: (Boolean) -> Unit) {
        children.removeAll { it.id == childId }
        if (currentChildId == childId) currentChildId = null
        val repo = Repository.get()
        if (repo == null) {
            onDone(false)
            return
        }
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            try {
                repo.deleteChild(childId)
                withContext(Dispatchers.Main) { onDone(true) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onDone(false) }
            }
        }
    }

    // ---- Parent tools: backup / restore (device-local files, restore-as-new only) ----

    sealed interface ImportOutcome {
        data class Invalid(val problems: List<String>) : ImportOutcome
        data class Imported(val childrenCount: Int, val rowCount: Int) : ImportOutcome
        data object Failed : ImportOutcome
    }

    /** Builds the backup JSON off the main thread; onDone receives the document or null on failure. */
    fun exportBackup(onDone: (String?) -> Unit) {
        val repo = Repository.get()
        if (repo == null) {
            onDone(null)
            return
        }
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            try {
                val payload = repo.exportBackup()
                withContext(Dispatchers.Main) { onDone(BackupCodec.encode(payload)) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onDone(null) }
            }
        }
    }

    /**
     * Decodes + validates + imports the backup on the IO thread. Malformed or invalid files
     * report exactly why and write NOTHING; a valid file is restored as NEW profiles only.
     */
    fun importBackup(jsonText: String, onDone: (ImportOutcome) -> Unit) {
        val repo = Repository.get()
        if (repo == null) {
            onDone(ImportOutcome.Failed)
            return
        }
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            val outcome = when (val decoded = BackupCodec.decode(jsonText)) {
                is BackupCodec.DecodeResult.Malformed -> ImportOutcome.Invalid(listOf(decoded.reason))
                is BackupCodec.DecodeResult.Success ->
                    try {
                        when (val result = repo.importBackup(decoded.payload)) {
                            is Repository.ImportResult.Invalid -> ImportOutcome.Invalid(result.problems)
                            is Repository.ImportResult.Imported -> ImportOutcome.Imported(result.childrenCount, result.rowCount)
                        }
                    } catch (e: Exception) {
                        ImportOutcome.Failed
                    }
            }
            withContext(Dispatchers.Main) { onDone(outcome) }
        }
    }
}
