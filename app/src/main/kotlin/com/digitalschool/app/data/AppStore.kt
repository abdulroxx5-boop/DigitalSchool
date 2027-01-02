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

    /**
     * Recent-activity window (newest first, capped by the DAO query). Display only — never
     * scrape totals out of this list; [eventCounts] carries the true per-type totals.
     */
    val sessionLog = mutableStateListOf<SessionEvent>()

    /** True per-type event totals for the current child, from `GROUP BY type` over all rows. */
    val eventCounts = mutableStateMapOf<SessionEventType, Int>()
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
    private var childSessionStore: ChildSessionStore? = null
    private var screenTimeLimitStore: ScreenTimeLimitStore? = null

    /** Parent-set daily screen-time limits in minutes, keyed by childId (absent = no limit). */
    val screenTimeLimits = mutableStateMapOf<String, Int>()

    /** Persisted active-child id, loaded once at startup; restore runs after children load. */
    @Volatile private var persistedChildId: String? = null
    @Volatile private var persistedChildIdLoaded = false
    private var restoreDone = false

    fun completionHistoryForChild(childId: String?): Map<String, List<com.digitalschool.app.engine.CompletionRecord>> {
        val records = childId?.let { completionHistory[it] } ?: emptyList()
        return records.groupBy { it.lessonId }
    }

    fun init(context: android.content.Context) {
        val repo = Repository.init(context)
        screenTimeStore = ScreenTimeStore()
        childSessionStore = ChildSessionStore(context)
        screenTimeLimitStore = ScreenTimeLimitStore(context)
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            val stored = screenTimeLimitStore?.all().orEmpty()
            withContext(Dispatchers.Main) {
                screenTimeLimits.clear()
                screenTimeLimits.putAll(stored)
            }
        }
        restoreDone = false
        persistedChildId = null
        persistedChildIdLoaded = false
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            repo.loadCatalog()
        }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            // Narration toggle persists across restarts. Runtime TTS is gone from the release
            // path: narration is played only from bundled offline MP3 clips.
            com.digitalschool.app.audio.NarrationPlayer.setEnabled(VoiceSettingsStore(context).current())
        // Seed the exact-text narration registry (bundled MP3 clips, build-time synthetic).
        com.digitalschool.app.audio.NarrationRegistry.seedRegistry()
        }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob()).launch {
            val persisted = childSessionStore?.current()
            withContext(Dispatchers.Main) {
                persistedChildId = persisted
                persistedChildIdLoaded = true
                maybeRestoreChild()
            }
        }
    }

    fun replaceChildren(updated: List<Child>) {
        children.clear()
        children.addAll(updated)
        maybeRestoreChild()
    }

    /**
     * Restores the persisted active child once the children list has loaded. Runs at most
     * once per process start, only when nothing is selected yet, and only when the persisted
     * child still exists — a deleted or unknown id is ignored, never invented.
     */
    private fun maybeRestoreChild() {
        if (restoreDone || !persistedChildIdLoaded || currentChildId != null) return
        val target = restoredChildId(persistedChildId, children)
        if (target != null) {
            restoreDone = true
            setCurrentChild(target)
        } else if (persistedChildId == null || children.isNotEmpty()) {
            // Nothing persisted, or children loaded and the persisted child is gone — done.
            restoreDone = true
        }
        // Otherwise the children list has not loaded yet — replaceChildren will retry.
    }

    /** Persists the active-child selection so it survives process death and restarts. */
    private fun persistChildId(id: String?) {
        val store = childSessionStore ?: return
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            store.setCurrentChildId(id)
        }
    }

    fun replaceSessionLog(updated: List<SessionEvent>) {
        sessionLog.clear()
        sessionLog.addAll(updated)
    }

    fun replaceEventCounts(updated: Map<SessionEventType, Int>) {
        eventCounts.clear()
        eventCounts.putAll(updated)
    }

    /**
     * The newest events, newest first. The session log arrives newest-first from the DAO,
     * but this sorts explicitly so callers can never silently show the oldest activity
     * (taking the tail of a descending list) regardless of the log's current order.
     */
    fun recentEvents(limit: Int = 8): List<SessionEvent> =
        sessionLog.sortedByDescending { it.atMillis }.take(limit)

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
        // A new child becomes active through the exact same path as a switch: observers start,
        // the screen-time session restarts and the selection is persisted.
        setCurrentChild(child.id)
        return child
    }

    /** Switches the active child. Finalizes the previous child's screen-time session and starts a new one. */
    fun setCurrentChild(id: String) {
        finalizeCurrentSession()
        currentChildId = id
        persistChildId(id)
        Repository.get()?.setCurrentChild(id)
        sessionLog.clear()
        eventCounts.clear()
        startSession()
        // Load this child's persisted screen-time total for today.
        loadScreenTime(id)
    }

    private fun todayEpochDay(): Long = java.time.LocalDate.now().toEpochDay()

    /**
     * Loads the child's persisted screen-time total for today into the cache. The persisted
     * value is the source of truth; the cache can only be ahead of it by a delta whose write
     * is still in flight, so the larger of the two is the honest total.
     */
    private fun loadScreenTime(childId: String) {
        // Show the cached total immediately; the persisted value reconciles it below.
        screenTimeMillis = screenTimeStore?.current(childId) ?: 0L
        val repo = Repository.get() ?: return
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            val persisted = repo.screenTimeForDay(childId, todayEpochDay())
            withContext(Dispatchers.Main) {
                if (currentChildId == childId) {
                    val total = maxOf(persisted, screenTimeStore?.current(childId) ?: 0L)
                    screenTimeStore?.set(childId, total)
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

    /**
     * Adds the elapsed time since sessionStartMillis to the current child's accumulated
     * screen time and persists the delta to Room, so the total survives process death.
     */
    private fun finalizeCurrentSession() {
        val childId = currentChildId ?: return
        val start = sessionStartMillis ?: return
        val now = System.currentTimeMillis()
        val elapsed = now - start
        if (elapsed > 0) {
            screenTimeStore?.add(childId, elapsed)
            screenTimeMillis = screenTimeStore?.current(childId) ?: 0L
            Repository.get()?.addScreenTime(childId, todayEpochDay(), elapsed)
        }
        sessionStartMillis = null
    }

    fun recordEvent(type: SessionEventType) {
        val childId = currentChildId ?: return // activity always belongs to a child profile
        sessionLog.add(SessionEvent(type, System.currentTimeMillis()))
        // Optimistic total; the Room counts flow replaces it with the true persisted total.
        eventCounts[type] = (eventCounts[type] ?: 0) + 1
        Repository.get()?.recordEvent(type, childId)
    }

    /** True total for a type, from the DB counts — not capped by the recent-activity window. */
    fun countOf(type: SessionEventType): Int = eventCounts[type] ?: 0

    // ---- Daily screen-time limit (parent-set, per child) ----

    /** The daily limit for a child in minutes (0 = no limit). */
    fun dailyLimitMinutes(childId: String?): Int =
        childId?.let { screenTimeLimits[it] } ?: 0

    /** Sets, updates or clears (0 minutes) a child's daily limit and persists it. */
    fun setDailyLimit(childId: String, minutes: Int) {
        val clamped = ScreenTimeLimitPolicy.clampMinutes(minutes)
        if (clamped <= 0) screenTimeLimits.remove(childId) else screenTimeLimits[childId] = clamped
        val store = screenTimeLimitStore ?: return
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            store.setMinutes(childId, clamped)
        }
    }

    /** Drops a deleted child's limit from cache and storage. */
    private fun removeDailyLimit(childId: String) {
        screenTimeLimits.remove(childId)
        val store = screenTimeLimitStore ?: return
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            store.remove(childId)
        }
    }

    /**
     * Today's live screen time for the current child: finalized persisted total plus the
     * current foreground session. Only meaningful while a child is active.
     */
    fun todayScreenTimeMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        ScreenTimeLimitPolicy.liveTodayMillis(screenTimeMillis, sessionStartMillis, nowMillis)

    /** True when the current child has reached today's parent-set limit. */
    fun isDailyLimitReached(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val childId = currentChildId ?: return false
        if (dailyLimitMinutes(childId) <= 0) return false
        return ScreenTimeLimitPolicy.isReached(dailyLimitMinutes(childId), todayScreenTimeMillis(nowMillis))
    }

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
        removeDailyLimit(childId)
        if (currentChildId == childId) {
            currentChildId = null
            persistChildId(null)
        }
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
