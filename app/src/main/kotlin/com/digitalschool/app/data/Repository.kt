package com.digitalschool.app.data

import android.content.Context
import androidx.room.Room
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns the Room database and keeps the in-memory [AppStore] state in sync with it.
 * All durable writes go through here on a single IO scope; UI reads stay synchronous.
 */
class Repository private constructor(context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        AppDatabase.NAME,
    ).build()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    private var observeJob: kotlinx.coroutines.Job? = null

    private fun startObserving(childId: String) {
        observeJob?.cancel()
        observeJob = scope.launch {
            database.sessionEventDao().observeForChild(childId).collectLatest { events ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceSessionLog(events.map { AppStore.SessionEvent(AppStore.SessionEventType.valueOf(it.type), it.atMillis) })
                }
            }
        }
        scope.launch {
            database.storyBookmarkDao().observeForChild(childId).collectLatest { marks ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceBookmarks(childId, marks.associate { it.storyId to it.pageIndex })
                }
            }
        }
    }

    companion object {
        @Volatile private var instance: Repository? = null

        fun init(context: Context): Repository =
            instance ?: synchronized(this) {
                instance ?: Repository(context).also { repo ->
                    instance = repo
                    repo.scope.launch {
                        repo.database.childDao().observeAll().collectLatest { entities ->
                            val children = entities.map {
                                Child(
                                    id = it.id,
                                    nickname = it.nickname,
                                    classLevel = ClassLevel.valueOf(it.classLevel),
                                    avatarIndex = it.avatarIndex,
                                    lessonLanguage = it.lessonLanguage,
                                )
                            }
                            withContext(Dispatchers.Main) {
                                AppStore.replaceChildren(children)
                            }
                        }
                    }
                }
            }

        fun get(): Repository? = instance
    }

    fun insertChild(child: Child, createdAtMillis: Long) {
        scope.launch {
            database.childDao().insert(
                ChildEntity(
                    id = child.id,
                    nickname = child.nickname,
                    classLevel = child.classLevel.name,
                    avatarIndex = child.avatarIndex,
                    lessonLanguage = child.lessonLanguage,
                    createdAtMillis = createdAtMillis,
                ),
            )
        }
    }

    fun setCurrentChild(childId: String?) {
        if (childId != null) startObserving(childId)
    }

    fun recordEvent(type: AppStore.SessionEventType, childId: String) {
        scope.launch {
            database.sessionEventDao().insert(
                SessionEventEntity(childId = childId, type = type.name, atMillis = System.currentTimeMillis()),
            )
        }
    }

    suspend fun countEvents(childId: String, type: AppStore.SessionEventType): Int =
        database.sessionEventDao().countForChild(childId, type.name)

    fun setBookmark(childId: String, storyId: String, pageIndex: Int) {
        scope.launch {
            database.storyBookmarkDao().upsert(StoryBookmarkEntity(childId, storyId, pageIndex))
        }
    }

    /**
     * Deletes a child with all their records (Room cascades events and bookmarks) and their
     * drawings folder on disk. Called only after the parent's explicit confirmation.
     */
    suspend fun deleteChild(childId: String) {
        database.childDao().delete(childId) // cascades events + bookmarks
        val dir = drawingsDir(childId)
        dir.listFiles()?.forEach { it.delete() }
        dir.delete()
    }

    fun drawingsDir(childId: String): File =
        File(File(appContext.filesDir, "drawings"), childId)

    fun legacyDrawingsDirs(): List<File> = listOf(
        File(appContext.filesDir, "drawings"),
        File(appContext.filesDir, "drawings/_unassigned"),
    )

    fun newChildId(): String = "child-" + UUID.randomUUID().toString()
}
