package com.digitalschool.app.data

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import com.digitalschool.app.engine.AttemptRecord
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
 * Owns the Room database and the pack/catalog lifecycle, and keeps the in-memory [AppStore]
 * state in sync with durable storage. All durable writes go through here on one IO scope.
 */
class Repository private constructor(private val context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        AppDatabase.NAME,
    ).addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3).build()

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
        scope.launch {
            database.attemptDao().observeCompletedLessonIds(childId).collectLatest { lessonIds ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceCompletedLessons(childId, lessonIds.toSet())
                }
            }
        }
        scope.launch {
            database.completionDao().observeForChild(childId).collectLatest { rows ->
                val zone = java.time.ZoneId.systemDefault()
                val records = rows.map {
                    com.digitalschool.app.engine.CompletionRecord(
                        lessonId = it.lessonId,
                        completedOn = java.time.Instant.ofEpochMilli(it.completedAtMillis).atZone(zone).toLocalDate(),
                        attemptsCount = it.attemptsCount,
                        skipCount = it.skipCount,
                        stepCount = it.stepCount,
                    )
                }
                withContext(Dispatchers.Main) {
                    AppStore.replaceCompletionHistory(childId, records)
                }
            }
        }
    }

    /** Loads and validates the curriculum pack; publishes it or sets the honest error state. */
    suspend fun loadCatalog() {
        when (val result = PackLoader.loadFromAssets(appContext)) {
            is PackLoader.LoadResult.Success -> withContext(Dispatchers.Main) { CatalogStore.publish(result.subjects) }
            is PackLoader.LoadResult.Invalid -> withContext(Dispatchers.Main) { CatalogStore.markFailed() }
            PackLoader.LoadResult.NotFound -> withContext(Dispatchers.Main) { CatalogStore.markFailed() }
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

    /**
     * Records a finished lesson: attempt rows + derived progress + append-only completion
     * history are written in ONE Room transaction, so counts and scheduling evidence can
     * never be half-written.
     */
    fun recordLessonCompletion(childId: String, lessonId: String, attempts: List<AttemptRecord>, atMillis: Long, stepCount: Int) {
        scope.launch {
            database.withTransaction {
                database.attemptDao().insertAttempts(
                    attempts.map {
                        AttemptEntity(
                            childId = childId,
                            lessonId = lessonId,
                            stepId = it.stepId,
                            kind = it.kind.name,
                            atMillis = atMillis,
                        )
                    },
                )
                database.attemptDao().upsertProgress(
                    LessonProgressEntity(
                        childId = childId,
                        lessonId = lessonId,
                        completedAtMillis = atMillis,
                        attemptsCount = attempts.size,
                        skipCount = attempts.count { it.kind == com.digitalschool.app.engine.AttemptKind.SKIP },
                    ),
                )
                database.completionDao().insert(
                    CompletionEntity(
                        childId = childId,
                        lessonId = lessonId,
                        completedAtMillis = atMillis,
                        attemptsCount = attempts.size,
                        skipCount = attempts.count { it.kind == com.digitalschool.app.engine.AttemptKind.SKIP },
                        stepCount = stepCount,
                    ),
                )
            }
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
     * Deletes a child with all their records (Room cascades events, bookmarks, attempts and
     * progress) and their drawings folder on disk. Only called after explicit confirmation.
     */
    suspend fun deleteChild(childId: String) {
        database.childDao().delete(childId) // cascades all child-scoped tables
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
