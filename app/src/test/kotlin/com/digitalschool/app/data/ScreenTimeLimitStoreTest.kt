package com.digitalschool.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Parent-set daily screen-time limits persist per child in DataStore: default is no limit,
 * a set limit reads back for that child only, clearing (0) removes it, deletion removes it,
 * and out-of-range values are clamped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreenTimeLimitStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val store = ScreenTimeLimitStore(context)

    @Before
    fun clear() = runBlocking {
        store.remove("child-a")
        store.remove("child-b")
        Unit
    }

    @Test
    fun `no limit by default`() = runBlocking {
        assertEquals(0, store.minutesFor("child-a"))
        assertEquals(emptyMap<String, Int>(), store.all())
    }

    @Test
    fun `limit persists per child`() = runBlocking {
        store.setMinutes("child-a", 30)
        store.setMinutes("child-b", 60)
        assertEquals(30, store.minutesFor("child-a"))
        assertEquals(60, store.minutesFor("child-b"))
        assertEquals(mapOf("child-a" to 30, "child-b" to 60), store.all())
    }

    @Test
    fun `zero clears the limit`() = runBlocking {
        store.setMinutes("child-a", 45)
        store.setMinutes("child-a", 0)
        assertEquals(0, store.minutesFor("child-a"))
        assertEquals(emptyMap<String, Int>(), store.all())
    }

    @Test
    fun `deleting a child drops only their limit`() = runBlocking {
        store.setMinutes("child-a", 30)
        store.setMinutes("child-b", 90)
        store.remove("child-a")
        assertEquals(0, store.minutesFor("child-a"))
        assertEquals(90, store.minutesFor("child-b"))
    }

    @Test
    fun `limits are clamped to a day`() = runBlocking {
        store.setMinutes("child-a", 5000)
        assertEquals(24 * 60, store.minutesFor("child-a"))
        store.setMinutes("child-a", -10)
        assertEquals(0, store.minutesFor("child-a"))
    }
}
