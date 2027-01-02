package com.digitalschool.app.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * S2 regression: dashboard counts used to be scraped from the session log, which the DAO
 * caps at LIMIT 100 — a child with 150 lessons showed far fewer. Counts now come from the
 * DB GROUP BY totals ([AppStore.eventCounts]); the capped log only feeds recent activity,
 * which must show the NEWEST events first (it previously took the tail of the newest-first
 * list and displayed the oldest).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class DashboardCountsTest {

    private fun event(type: AppStore.SessionEventType, at: Long) = AppStore.SessionEvent(type, at)

    @Test
    fun `countOf reads true totals, not the capped recent window`() {
        AppStore.replaceSessionLog(
            List(100) { event(AppStore.SessionEventType.LESSON_COMPLETED, 1_000L + it) },
        )
        AppStore.replaceEventCounts(
            mapOf(
                AppStore.SessionEventType.LESSON_COMPLETED to 150,
                AppStore.SessionEventType.GAME_PLAYED to 5,
            ),
        )
        assertEquals(150, AppStore.countOf(AppStore.SessionEventType.LESSON_COMPLETED))
        assertEquals(5, AppStore.countOf(AppStore.SessionEventType.GAME_PLAYED))
        assertEquals(0, AppStore.countOf(AppStore.SessionEventType.DRAWING_SAVED))
    }

    @Test
    fun `recentEvents returns the newest first from a newest-first log`() {
        // Exactly what the DAO emits: DESC, capped at 100.
        AppStore.replaceSessionLog(List(100) { event(AppStore.SessionEventType.GAME_PLAYED, 2_000L - it) })
        val recent = AppStore.recentEvents(8)
        assertEquals(8, recent.size)
        assertEquals(2_000L, recent.first().atMillis)
        assertEquals(1_993L, recent.last().atMillis)
    }

    @Test
    fun `recentEvents finds the newest even if the log order is wrong`() {
        AppStore.replaceSessionLog(
            listOf(
                event(AppStore.SessionEventType.STORY_OPENED, 10L),
                event(AppStore.SessionEventType.GAME_PLAYED, 99L),
                event(AppStore.SessionEventType.LESSON_COMPLETED, 50L),
                event(AppStore.SessionEventType.DRAWING_SAVED, 70L),
            ),
        )
        val recent = AppStore.recentEvents(2)
        assertEquals(listOf(99L, 70L), recent.map { it.atMillis })
        assertTrue(AppStore.recentEvents(100).size == 4)
    }

    @Test
    fun `recentEvents of an empty log is empty`() {
        AppStore.replaceSessionLog(emptyList())
        assertTrue(AppStore.recentEvents().isEmpty())
    }
}
