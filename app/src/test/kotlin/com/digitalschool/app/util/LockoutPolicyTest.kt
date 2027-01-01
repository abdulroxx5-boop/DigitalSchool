package com.digitalschool.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockoutPolicyTest {

    @Test
    fun `five failures trigger lockout`() {
        val now = 1_000_000L
        var attempts = 0
        repeat(5) { i ->
            attempts = LockoutPolicy.onFail(attempts, wasLocked = false)
            val until = LockoutPolicy.lockoutUntilMillis(attempts, now)
            if (i < 4) {
                assertEquals(0L, until)
            } else {
                assertEquals(now + LockoutPolicy.LOCKOUT_MILLIS, until)
            }
        }
    }

    @Test
    fun `success resets attempts`() {
        assertEquals(0, LockoutPolicy.onSuccess())
    }

    @Test
    fun `failure after expired lockout starts a fresh count`() {
        assertEquals(1, LockoutPolicy.onFail(failedAttempts = 4, wasLocked = true))
    }

    @Test
    fun `seconds remaining rounds up and expires`() {
        val now = 500_000L
        val until = now + 61_500L
        assertEquals(62, LockoutPolicy.secondsRemaining(until, now))
        assertEquals(0, LockoutPolicy.secondsRemaining(now - 1, now))
        assertFalse(LockoutPolicy.isLocked(now - 1, now))
        assertTrue(LockoutPolicy.isLocked(now + 1, now))
    }

    @Test
    fun `no lockout below threshold`() {
        val now = 0L
        assertEquals(0L, LockoutPolicy.lockoutUntilMillis(4, now))
    }
}
