package com.digitalschool.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * In-memory Room tests for the durable data layer: child records, per-child event isolation
 * (queries are filtered by childId), story bookmark upsert, and delete-cascades behaviour.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class RoomDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun child(id: String) = ChildEntity(
        id = id, nickname = id, classLevel = "NURSERY", avatarIndex = 0,
        lessonLanguage = "en", createdAtMillis = System.currentTimeMillis(),
    )

    @Test
    fun `children are inserted and listed in creation order`() = runBlocking {
        db.childDao().insert(child("c2"))
        Thread.sleep(2)
        db.childDao().insert(child("c1"))
        val all = db.childDao().observeAll().first()
        assertEquals(listOf("c2", "c1"), all.map { it.id })
    }

    @Test
    fun `event counts are isolated per child`() = runBlocking {
        db.childDao().insert(child("a"))
        db.childDao().insert(child("b"))
        repeat(3) { db.sessionEventDao().insert(SessionEventEntity(childId = "a", type = "LESSON_COMPLETED", atMillis = 1L)) }
        repeat(1) { db.sessionEventDao().insert(SessionEventEntity(childId = "b", type = "LESSON_COMPLETED", atMillis = 2L)) }
        assertEquals(3, db.sessionEventDao().countForChild("a", "LESSON_COMPLETED"))
        assertEquals(1, db.sessionEventDao().countForChild("b", "LESSON_COMPLETED"))
        assertEquals(0, db.sessionEventDao().countForChild("b", "GAME_PLAYED"))
    }

    @Test
    fun `deleting a child cascades events and bookmarks`() = runBlocking {
        db.childDao().insert(child("a"))
        db.sessionEventDao().insert(SessionEventEntity(childId = "a", type = "GAME_PLAYED", atMillis = 1L))
        db.storyBookmarkDao().upsert(StoryBookmarkEntity("a", "momo-carrot", 2))
        assertEquals(1, db.sessionEventDao().countForChild("a", "GAME_PLAYED"))
        db.childDao().delete("a")
        assertEquals(0, db.sessionEventDao().countForChild("a", "GAME_PLAYED"))
        assertTrue(db.storyBookmarkDao().observeForChild("a").first().isEmpty())
    }

    @Test
    fun `bookmark upsert replaces the page index`() = runBlocking {
        db.childDao().insert(child("a"))
        db.storyBookmarkDao().upsert(StoryBookmarkEntity("a", "story", 0))
        db.storyBookmarkDao().upsert(StoryBookmarkEntity("a", "story", 3))
        val marks = db.storyBookmarkDao().observeForChild("a").first()
        assertEquals(1, marks.size)
        assertEquals(3, marks.first().pageIndex)
    }

    // ---- S1: persisted per-child, per-day screen time (regression) ----

    @Test
    fun `screen time accumulates per child per day`() = runBlocking {
        db.childDao().insert(child("a"))
        db.childDao().insert(child("b"))
        db.screenTimeDayDao().addMillis("a", 100L, 5_000L)
        db.screenTimeDayDao().addMillis("a", 100L, 7_000L) // same day: accumulates
        db.screenTimeDayDao().addMillis("a", 101L, 2_000L) // next day: separate row
        db.screenTimeDayDao().addMillis("b", 100L, 9_000L) // other child: separate total
        assertEquals(12_000L, db.screenTimeDayDao().millisForDay("a", 100L))
        assertEquals(2_000L, db.screenTimeDayDao().millisForDay("a", 101L))
        assertEquals(9_000L, db.screenTimeDayDao().millisForDay("b", 100L))
        assertEquals(null, db.screenTimeDayDao().millisForDay("a", 999L))
        assertEquals(null, db.screenTimeDayDao().millisForDay("nobody", 100L))
    }

    @Test
    fun `screen time survives and is listed newest day first`() = runBlocking {
        db.childDao().insert(child("a"))
        db.screenTimeDayDao().addMillis("a", 100L, 1_000L)
        db.screenTimeDayDao().addMillis("a", 103L, 3_000L)
        db.screenTimeDayDao().addMillis("a", 102L, 2_000L)
        val rows = db.screenTimeDayDao().observeForChild("a").first()
        assertEquals(listOf(103L, 102L, 100L), rows.map { it.dayEpoch })
        assertEquals(listOf(3_000L, 2_000L, 1_000L), rows.map { it.millis })
    }

    @Test
    fun `deleting a child cascades screen time`() = runBlocking {
        db.childDao().insert(child("a"))
        db.screenTimeDayDao().addMillis("a", 100L, 5_000L)
        assertEquals(5_000L, db.screenTimeDayDao().millisForDay("a", 100L))
        db.childDao().delete("a")
        assertEquals(null, db.screenTimeDayDao().millisForDay("a", 100L))
    }

    // ---- S2: dashboard totals are not capped; recent window is newest-first (regression) ----

    @Test
    fun `counts are true totals beyond the recent window cap`() = runBlocking {
        db.childDao().insert(child("a"))
        // 150 lesson completions + 5 games: the recent window caps at 100 rows.
        repeat(150) { i ->
            db.sessionEventDao().insert(SessionEventEntity(childId = "a", type = "LESSON_COMPLETED", atMillis = 1_000L + i))
        }
        repeat(5) { i ->
            db.sessionEventDao().insert(SessionEventEntity(childId = "a", type = "GAME_PLAYED", atMillis = 5_000L + i))
        }
        val counts = db.sessionEventDao().observeCountsForChild("a").first()
            .associate { it.type to it.count }
        assertEquals(150, counts["LESSON_COMPLETED"])
        assertEquals(5, counts["GAME_PLAYED"])
        assertEquals(null, counts["DRAWING_SAVED"])
        // Counts stay per-child.
        assertTrue(db.sessionEventDao().observeCountsForChild("b").first().isEmpty())
    }

    @Test
    fun `recent window holds the newest events newest first`() = runBlocking {
        db.childDao().insert(child("a"))
        repeat(150) { i ->
            db.sessionEventDao().insert(SessionEventEntity(childId = "a", type = "LESSON_COMPLETED", atMillis = 1_000L + i))
        }
        val window = db.sessionEventDao().observeForChild("a").first()
        assertEquals(100, window.size)
        assertEquals(1_149L, window.first().atMillis) // newest overall leads the window
        assertEquals(1_050L, window.last().atMillis)
        assertTrue(window.zipWithNext().all { (x, y) -> x.atMillis >= y.atMillis })
    }

    @Test
    fun `events of one child never leak into another child query`() = runBlocking {
        db.childDao().insert(child("x"))
        db.childDao().insert(child("y"))
        repeat(10) { db.sessionEventDao().insert(SessionEventEntity(childId = "x", type = "STORY_OPENED", atMillis = it.toLong())) }
        db.sessionEventDao().insert(SessionEventEntity(childId = "y", type = "DRAWING_SAVED", atMillis = 99L))
        val xEvents = db.sessionEventDao().observeForChild("x").first()
        assertTrue(xEvents.all { it.childId == "x" })
        assertEquals(10, xEvents.size)
    }
}
