package com.digitalschool.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Durable child profile. Stable random ID is the join key for every record below. */
@Entity(tableName = "children")
data class ChildEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val classLevel: String,
    val avatarIndex: Int,
    val lessonLanguage: String,
    val createdAtMillis: Long,
)

/** Real activity events, one row per finished lesson/game/drawing/story action. Child-scoped. */
@Entity(
    tableName = "session_events",
    indices = [Index(value = ["childId"]), Index(value = ["childId", "atMillis"])],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SessionEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val type: String,
    val atMillis: Long,
)

/** Story resume position, isolated per child; deleted with the child. */
@Entity(
    tableName = "story_bookmarks",
    primaryKeys = ["childId", "storyId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class StoryBookmarkEntity(
    val childId: String,
    val storyId: String,
    val pageIndex: Int,
)

@Dao
interface ChildDao {
    @Query("SELECT * FROM children ORDER BY createdAtMillis")
    fun observeAll(): Flow<List<ChildEntity>>

    @Query("SELECT * FROM children ORDER BY createdAtMillis")
    suspend fun selectAll(): List<ChildEntity>

    @Insert
    suspend fun insert(child: ChildEntity)

    @Insert
    suspend fun insertAll(children: List<ChildEntity>)

    @Query("DELETE FROM children WHERE id = :childId")
    suspend fun delete(childId: String)

    @Query("SELECT COUNT(*) FROM children")
    suspend fun count(): Int
}

/** One row of a GROUP BY type count over session_events. */
data class SessionEventTypeCount(val type: String, val count: Int)

@Dao
interface SessionEventDao {
    /**
     * Recent-activity window: the newest 100 events, newest first. This window feeds the
     * "recent" list and the in-memory session log ONLY — totals must come from
     * [observeCountsForChild], never from counting this capped list.
     */
    @Query("SELECT * FROM session_events WHERE childId = :childId ORDER BY atMillis DESC, id DESC LIMIT 100")
    fun observeForChild(childId: String): Flow<List<SessionEventEntity>>

    /** True per-type totals for a child, over ALL rows (no LIMIT). Feeds dashboard counts. */
    @Query("SELECT type AS type, COUNT(*) AS count FROM session_events WHERE childId = :childId GROUP BY type")
    fun observeCountsForChild(childId: String): Flow<List<SessionEventTypeCount>>

    @Query("SELECT * FROM session_events")
    suspend fun selectAll(): List<SessionEventEntity>

    @Query("SELECT COUNT(*) FROM session_events WHERE childId = :childId AND type = :type")
    suspend fun countForChild(childId: String, type: String): Int

    @Insert
    suspend fun insert(event: SessionEventEntity)

    @Insert
    suspend fun insertAll(events: List<SessionEventEntity>)

    @Query("DELETE FROM session_events WHERE childId = :childId")
    suspend fun deleteForChild(childId: String)
}

/** One recorded answer: correct, retry or skip — child-scoped, lesson-scoped, timestamped. */
@Entity(
    tableName = "attempts",
    indices = [Index(value = ["childId"]), Index(value = ["childId", "lessonId"])],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val lessonId: String,
    val stepId: String,
    val kind: String,
    val atMillis: Long,
)

/** Derived lesson progress, upserted in the same transaction as its attempts. */
@Entity(
    tableName = "lesson_progress",
    indices = [Index(value = ["childId"])],
    primaryKeys = ["childId", "lessonId"],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LessonProgressEntity(
    val childId: String,
    val lessonId: String,
    val completedAtMillis: Long,
    val attemptsCount: Int,
    val skipCount: Int,
)

@Dao
interface AttemptDao {

    /** Insert every attempt of a finished lesson and upsert its progress in ONE transaction. */
    @androidx.room.Transaction
    suspend fun recordCompletion(
        attempts: List<AttemptEntity>,
        progress: LessonProgressEntity,
    ) {
        insertAttempts(attempts)
        upsertProgress(progress)
    }

    @Insert
    suspend fun insertAttempts(attempts: List<AttemptEntity>)

    @androidx.room.Upsert
    suspend fun upsertProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM attempts")
    suspend fun selectAllAttempts(): List<AttemptEntity>

    @Query("SELECT * FROM lesson_progress")
    suspend fun selectAllProgress(): List<LessonProgressEntity>

    @Insert
    suspend fun insertAllProgress(rows: List<LessonProgressEntity>)

    @Query("SELECT lessonId FROM lesson_progress WHERE childId = :childId")
    fun observeCompletedLessonIds(childId: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE childId = :childId AND lessonId = :lessonId")
    suspend fun isCompleted(childId: String, lessonId: String): Int

    @Query("SELECT COUNT(*) FROM attempts WHERE childId = :childId")
    suspend fun attemptsForChild(childId: String): Int
}

/** Append-only completion history: one row per real lesson completion, used for revision scheduling. */
@Entity(
    tableName = "lesson_completions",
    indices = [Index(value = ["childId"]), Index(value = ["childId", "completedAtMillis"])],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val lessonId: String,
    val completedAtMillis: Long,
    val attemptsCount: Int,
    val skipCount: Int,
    val stepCount: Int,
)

@Dao
interface CompletionDao {
    @Insert
    suspend fun insert(completion: CompletionEntity)

    @Insert
    suspend fun insertAll(completions: List<CompletionEntity>)

    @Query("SELECT * FROM lesson_completions")
    suspend fun selectAll(): List<CompletionEntity>

    @Query("SELECT * FROM lesson_completions WHERE childId = :childId ORDER BY completedAtMillis")
    fun observeForChild(childId: String): Flow<List<CompletionEntity>>

    @Query("DELETE FROM lesson_completions WHERE childId = :childId")
    suspend fun deleteForChild(childId: String)
}

/**
 * Accumulated foreground screen time for one child on one calendar day (epoch day).
 * Written when a session is finalized (pause / child switch) so the total survives process
 * death; deleted with the child. Screen time is usage data, not learning evidence, so it is
 * deliberately not part of the backup payload.
 */
@Entity(
    tableName = "screen_time_daily",
    primaryKeys = ["childId", "dayEpoch"],
    indices = [Index(value = ["childId"])],
    foreignKeys = [
        ForeignKey(
            entity = ChildEntity::class,
            parentColumns = ["id"],
            childColumns = ["childId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ScreenTimeDayEntity(
    val childId: String,
    val dayEpoch: Long,
    val millis: Long,
)

@Dao
interface ScreenTimeDayDao {
    @Query("SELECT millis FROM screen_time_daily WHERE childId = :childId AND dayEpoch = :dayEpoch")
    suspend fun millisForDay(childId: String, dayEpoch: Long): Long?

    /** Atomically adds [millis] to the child's total for the day, creating the row if needed. */
    @Query(
        "INSERT INTO screen_time_daily (childId, dayEpoch, millis) VALUES (:childId, :dayEpoch, :millis) " +
            "ON CONFLICT(childId, dayEpoch) DO UPDATE SET millis = millis + excluded.millis",
    )
    suspend fun addMillis(childId: String, dayEpoch: Long, millis: Long)

    @Query("SELECT * FROM screen_time_daily WHERE childId = :childId ORDER BY dayEpoch DESC")
    fun observeForChild(childId: String): Flow<List<ScreenTimeDayEntity>>

    @Query("SELECT * FROM screen_time_daily")
    suspend fun selectAll(): List<ScreenTimeDayEntity>
}

@Dao
interface StoryBookmarkDao {
    @Query("SELECT * FROM story_bookmarks WHERE childId = :childId")
    fun observeForChild(childId: String): Flow<List<StoryBookmarkEntity>>

    @Query("SELECT * FROM story_bookmarks")
    suspend fun selectAll(): List<StoryBookmarkEntity>

    @Insert
    suspend fun insertAll(bookmarks: List<StoryBookmarkEntity>)

    @Upsert
    suspend fun upsert(bookmark: StoryBookmarkEntity)

    @Query("DELETE FROM story_bookmarks WHERE childId = :childId AND storyId = :storyId")
    suspend fun clear(childId: String, storyId: String)
}

/**
 * App database v4. Schema JSON is exported to app/schemas (KSP arg) so future migrations are
 * non-destructive and testable; every migration below is additive and hand-written.
 */
@Database(
    entities = [
        ChildEntity::class,
        SessionEventEntity::class,
        StoryBookmarkEntity::class,
        AttemptEntity::class,
        LessonProgressEntity::class,
        CompletionEntity::class,
        ScreenTimeDayEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun sessionEventDao(): SessionEventDao
    abstract fun storyBookmarkDao(): StoryBookmarkDao
    abstract fun attemptDao(): AttemptDao
    abstract fun completionDao(): CompletionDao
    abstract fun screenTimeDayDao(): ScreenTimeDayDao

    companion object {
        const val NAME = "digitalschool.db"

        /** v3 → v4: add per-child per-day screen time. Existing rows are untouched. */
        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `screen_time_daily` (" +
                        "`childId` TEXT NOT NULL, `dayEpoch` INTEGER NOT NULL, `millis` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`childId`, `dayEpoch`), " +
                        "FOREIGN KEY(`childId`) REFERENCES `children`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_screen_time_daily_childId` ON `screen_time_daily` (`childId`)")
            }
        }

        /** v2 → v3: add append-only lesson_completions. Existing rows are untouched. */
        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `lesson_completions` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`childId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, " +
                        "`completedAtMillis` INTEGER NOT NULL, `attemptsCount` INTEGER NOT NULL, " +
                        "`skipCount` INTEGER NOT NULL, `stepCount` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`childId`) REFERENCES `children`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_completions_childId` ON `lesson_completions` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_completions_childId_completedAtMillis` ON `lesson_completions` (`childId`, `completedAtMillis`)")
            }
        }

        /** v1 → v2: add attempts + lesson_progress. Existing rows are untouched. */
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `attempts` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`childId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `stepId` TEXT NOT NULL, " +
                        "`kind` TEXT NOT NULL, `atMillis` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`childId`) REFERENCES `children`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_attempts_childId` ON `attempts` (`childId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_attempts_childId_lessonId` ON `attempts` (`childId`, `lessonId`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `lesson_progress` (" +
                        "`childId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, " +
                        "`completedAtMillis` INTEGER NOT NULL, `attemptsCount` INTEGER NOT NULL, " +
                        "`skipCount` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`childId`, `lessonId`), " +
                        "FOREIGN KEY(`childId`) REFERENCES `children`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lesson_progress_childId` ON `lesson_progress` (`childId`)")
            }
        }
    }
}
