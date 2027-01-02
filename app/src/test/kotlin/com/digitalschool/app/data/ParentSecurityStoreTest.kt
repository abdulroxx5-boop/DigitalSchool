package com.digitalschool.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.time.Duration
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

/**
 * S1 regression: after a PIN lockout expires, the failed-attempt count restarts.
 * Previously the store always passed `wasLocked = false`, so the first wrong PIN after an
 * expired lockout was counted as attempt 6 and immediately re-locked the parent out.
 * The clock is advanced with Robolectric's shadow clock (no real 60-second wait).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ParentSecurityStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val store = ParentSecurityStore(context)

    @Before
    fun setUp() = runBlocking {
        // Fresh PIN each test: setupPin also zeroes the attempt count and any lockout.
        store.setupPin("1234")
        Unit
    }

    @Test
    fun `five wrong attempts lock the gate`() = runBlocking {
        repeat(4) { attempt ->
            val result = store.unlock("9999")
            assertTrue("attempt ${attempt + 1}: expected Wrong, got $result", result is ParentSecurityStore.UnlockResult.Wrong)
            assertEquals(4 - attempt, (result as ParentSecurityStore.UnlockResult.Wrong).attemptsLeft)
        }
        val fifth = store.unlock("9999")
        assertTrue("fifth failure should lock, got $fifth", fifth is ParentSecurityStore.UnlockResult.Locked)
        // While locked, even the correct PIN is refused.
        assertTrue(store.unlock("1234") is ParentSecurityStore.UnlockResult.Locked)
    }

    @Test
    fun `first failure after an expired lockout restarts the count`() = runBlocking {
        repeat(5) { store.unlock("9999") }
        assertTrue(store.unlock("9999") is ParentSecurityStore.UnlockResult.Locked)

        ShadowSystemClock.advanceBy(Duration.ofSeconds(61))

        val afterExpiry = store.unlock("9999")
        assertTrue(
            "first failure after expiry must be a fresh Wrong (attempt 1 of 5), got $afterExpiry",
            afterExpiry is ParentSecurityStore.UnlockResult.Wrong,
        )
        assertEquals(4, (afterExpiry as ParentSecurityStore.UnlockResult.Wrong).attemptsLeft)
        assertEquals(1, store.currentSnapshot().failedAttempts)

        // And the correct PIN works again after expiry.
        assertTrue(store.unlock("1234") is ParentSecurityStore.UnlockResult.Success)
        assertEquals(0, store.currentSnapshot().failedAttempts)
    }
}
