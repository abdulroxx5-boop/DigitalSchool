package com.digitalschool.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The active-child selection is persisted in DataStore so it survives process death:
 * default is no selection, a set id reads back, and clearing removes it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChildSessionStoreTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearSelection() = runBlocking {
        // The DataStore file is shared across methods in this sandbox: start from a known state.
        ChildSessionStore(context).setCurrentChildId(null)
    }

    @Test
    fun `no selection by default`() = runBlocking {
        assertNull(ChildSessionStore(context).current())
    }

    @Test
    fun `persisted selection reads back`() = runBlocking {
        val store = ChildSessionStore(context)
        store.setCurrentChildId("child-42")
        assertEquals("child-42", store.current())
    }

    @Test
    fun `clearing the selection removes it`() = runBlocking {
        val store = ChildSessionStore(context)
        store.setCurrentChildId("child-42")
        store.setCurrentChildId(null)
        assertNull(store.current())
    }
}
