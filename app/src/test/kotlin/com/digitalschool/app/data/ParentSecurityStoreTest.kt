package com.digitalschool.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * S1 regression: after a PIN lockout expires, the failed-attempt count restarts.
 * Previously the store always passed `wasLocked = false`, so the first wrong PIN after an
 * expired lockout was counted as attempt 6 and immediately re-locked the parent out.
 * Time is controlled through the store's injectable clock (no real 60-second wait, and no
 * dependence on Robolectric's shadow-clock semantics).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ParentSecurityStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    /** Mutable fake wall clock (epoch millis), starting at a fixed realistic instant. */
    private var fakeNow = 1_700_000_000_000L
    private val store = ParentSecurityStore(context) { fakeNow }

    @Before
    fun setUp() = runBlocking {
        fakeNow = 1_700_000_000_000L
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

        fakeNow += 61_000L // one second past the 60-second lockout window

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
