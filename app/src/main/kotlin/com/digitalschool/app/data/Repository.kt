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
    ).addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4).build()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    /** Every collector started by [startObserving]; all are cancelled before a new set starts. */
    private val observeJobs = mutableListOf<kotlinx.coroutines.Job>()

    private fun startObserving(childId: String) {
        stopObserving()
        observeJobs += scope.launch {
            database.sessionEventDao().observeForChild(childId).collectLatest { events ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceSessionLog(events.map { AppStore.SessionEvent(AppStore.SessionEventType.valueOf(it.type), it.atMillis) })
                }
            }
        }
        observeJobs += scope.launch {
            database.sessionEventDao().observeCountsForChild(childId).collectLatest { rows ->
                val counts = rows.mapNotNull { row ->
                    runCatching { AppStore.SessionEventType.valueOf(row.type) }.getOrNull()?.let { it to row.count }
                }.toMap()
                withContext(Dispatchers.Main) {
                    AppStore.replaceEventCounts(counts)
                }
            }
        }
        observeJobs += scope.launch {
            database.storyBookmarkDao().observeForChild(childId).collectLatest { marks ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceBookmarks(childId, marks.associate { it.storyId to it.pageIndex })
                }
            }
        }
        observeJobs += scope.launch {
            database.attemptDao().observeCompletedLessonIds(childId).collectLatest { lessonIds ->
                withContext(Dispatchers.Main) {
                    AppStore.replaceCompletedLessons(childId, lessonIds.toSet())
                }
            }
        }
        observeJobs += scope.launch {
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

    /** Cancels every collector from the previous child so stale flows can never overwrite state. */
    private fun stopObserving() {
        observeJobs.forEach { it.cancel() }
        observeJobs.clear()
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
        if (childId != null) startObserving(childId) else stopObserving()
    }

    /** Persists a finalized screen-time delta into the child's per-day total (fire-and-forget). */
    fun addScreenTime(childId: String, dayEpoch: Long, millis: Long) {
        scope.launch {
            database.screenTimeDayDao().addMillis(childId, dayEpoch, millis)
        }
    }

    /** The child's persisted screen-time total for one day (0 when nothing was tracked). */
    suspend fun screenTimeForDay(childId: String, dayEpoch: Long): Long =
        database.screenTimeDayDao().millisForDay(childId, dayEpoch) ?: 0L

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

    /** Reads every table into a backup payload (IO thread). Media and PIN data are excluded. */
    suspend fun exportBackup(): BackupPayload = withContext(Dispatchers.IO) {
        val children = database.childDao().selectAll().map {
            ChildDto(it.id, it.nickname, it.classLevel, it.avatarIndex, it.lessonLanguage, it.createdAtMillis)
        }
        BackupPayload(
            schemaVersion = BackupCodec.SCHEMA_VERSION,
            app = BackupCodec.APP_ID,
            exportedAtMillis = System.currentTimeMillis(),
            children = children,
            events = database.sessionEventDao().selectAll().map { EventDto(it.childId, it.type, it.atMillis) },
            bookmarks = database.storyBookmarkDao().selectAll().map { BookmarkDto(it.childId, it.storyId, it.pageIndex) },
            attempts = database.attemptDao().selectAllAttempts().map { AttemptDto(it.childId, it.lessonId, it.stepId, it.kind, it.atMillis) },
            progress = database.attemptDao().selectAllProgress().map { ProgressDto(it.childId, it.lessonId, it.completedAtMillis, it.attemptsCount, it.skipCount) },
            completions = database.completionDao().selectAll().map {
                CompletionDto(it.childId, it.lessonId, it.completedAtMillis, it.attemptsCount, it.skipCount, it.stepCount)
            },
        )
    }

    sealed interface ImportResult {
        data class Invalid(val problems: List<String>) : ImportResult
        data class Imported(val childrenCount: Int, val rowCount: Int) : ImportResult
    }

    /**
     * Validate-then-commit import: the payload is validated and remapped to FRESH child ids,
     * and everything is written in ONE Room transaction. Existing rows are never touched, so
     * a failed import leaves the database exactly as it was (rollback by construction).
     */
    suspend fun importBackup(payload: BackupPayload): ImportResult = withContext(Dispatchers.IO) {
        val plan = RestorePlan.build(payload)
        if (plan == null) {
            ImportResult.Invalid(BackupValidator.validate(payload).ifEmpty { listOf("unsupported backup") })
        } else {
            database.withTransaction {
                database.childDao().insertAll(plan.children)
                database.sessionEventDao().insertAll(plan.events)
                database.storyBookmarkDao().insertAll(plan.bookmarks)
                database.attemptDao().insertAttempts(plan.attempts)
                database.attemptDao().insertAllProgress(plan.progress)
                database.completionDao().insertAll(plan.completions)
            }
            ImportResult.Imported(plan.children.size, plan.rowCount)
        }
    }

    fun drawingsDir(childId: String): File =
        File(File(appContext.filesDir, "drawings"), childId)

    fun legacyDrawingsDirs(): List<File> = listOf(
        File(appContext.filesDir, "drawings"),
        File(appContext.filesDir, "drawings/_unassigned"),
    )

    fun newChildId(): String = "child-" + UUID.randomUUID().toString()
}
