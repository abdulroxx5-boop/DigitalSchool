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

    @Insert
    suspend fun insert(child: ChildEntity)

    @Query("DELETE FROM children WHERE id = :childId")
    suspend fun delete(childId: String)

    @Query("SELECT COUNT(*) FROM children")
    suspend fun count(): Int
}

@Dao
interface SessionEventDao {
    @Query("SELECT * FROM session_events WHERE childId = :childId ORDER BY atMillis DESC LIMIT 100")
    fun observeForChild(childId: String): Flow<List<SessionEventEntity>>

    @Query("SELECT COUNT(*) FROM session_events WHERE childId = :childId AND type = :type")
    suspend fun countForChild(childId: String, type: String): Int

    @Insert
    suspend fun insert(event: SessionEventEntity)

    @Query("DELETE FROM session_events WHERE childId = :childId")
    suspend fun deleteForChild(childId: String)
}

@Dao
interface StoryBookmarkDao {
    @Query("SELECT * FROM story_bookmarks WHERE childId = :childId")
    fun observeForChild(childId: String): Flow<List<StoryBookmarkEntity>>

    @Upsert
    suspend fun upsert(bookmark: StoryBookmarkEntity)

    @Query("DELETE FROM story_bookmarks WHERE childId = :childId AND storyId = :storyId")
    suspend fun clear(childId: String, storyId: String)
}

/**
 * App database v1. Schema JSON is exported to app/schemas (KSP arg) and committed so future
 * migrations are non-destructive and testable.
 */
@Database(
    entities = [ChildEntity::class, SessionEventEntity::class, StoryBookmarkEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun sessionEventDao(): SessionEventDao
    abstract fun storyBookmarkDao(): StoryBookmarkDao

    companion object {
        const val NAME = "digitalschool.db"
    }
}
