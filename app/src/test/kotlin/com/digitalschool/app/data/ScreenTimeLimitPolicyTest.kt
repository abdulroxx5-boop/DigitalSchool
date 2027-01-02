package com.digitalschool.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The daily-limit gate maths: off means never reached, the exact boundary counts as
 * reached, and the live total is finalized time plus the current foreground session —
 * nothing more, nothing estimated.
 */
class ScreenTimeLimitPolicyTest {

    private val minute = 60_000L

    @Test
    fun `no limit is never reached`() {
        assertFalse(ScreenTimeLimitPolicy.isReached(0, 0))
        assertFalse(ScreenTimeLimitPolicy.isReached(0, 24 * 60 * minute))
        assertFalse(ScreenTimeLimitPolicy.isReached(-5, 24 * 60 * minute))
    }

    @Test
    fun `reached exactly at the limit, not before`() {
        assertFalse(ScreenTimeLimitPolicy.isReached(30, 29 * minute))
        assertFalse(ScreenTimeLimitPolicy.isReached(30, 30 * minute - 1))
        assertTrue(ScreenTimeLimitPolicy.isReached(30, 30 * minute))
        assertTrue(ScreenTimeLimitPolicy.isReached(30, 31 * minute))
    }

    @Test
    fun `live total adds only the current session`() {
        val start = 1_000_000L
        assertEquals(10 * minute, ScreenTimeLimitPolicy.liveTodayMillis(10 * minute, null, start + 5 * minute))
        assertEquals(15 * minute, ScreenTimeLimitPolicy.liveTodayMillis(10 * minute, start, start + 5 * minute))
        assertEquals(10 * minute, ScreenTimeLimitPolicy.liveTodayMillis(10 * minute, start, start))
        assertEquals(10 * minute, ScreenTimeLimitPolicy.liveTodayMillis(10 * minute, start, start - 1))
    }

    @Test
    fun `clamping keeps limits sane`() {
        assertEquals(0, ScreenTimeLimitPolicy.clampMinutes(-1))
        assertEquals(30, ScreenTimeLimitPolicy.clampMinutes(30))
        assertEquals(24 * 60, ScreenTimeLimitPolicy.clampMinutes(100_000))
        assertEquals(30 * minute, ScreenTimeLimitPolicy.limitMillis(30))
        assertTrue(ScreenTimeLimitPolicy.PRESET_MINUTES.containsAll(listOf(0, 15, 30, 60, 90, 120)))
    }
}
