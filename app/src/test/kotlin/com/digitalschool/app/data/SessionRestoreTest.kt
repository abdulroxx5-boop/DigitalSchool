package com.digitalschool.app.data

import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The restore rule: the persisted child becomes current only when it still exists in the
 * loaded children list. Nothing persisted, children not loaded yet, or a deleted child all
 * restore nothing — the selection is never invented.
 */
class SessionRestoreTest {

    private val a = Child("a", "A", ClassLevel.NURSERY, 0, "en")
    private val b = Child("b", "B", ClassLevel.NURSERY, 0, "en")

    @Test
    fun `persisted child that still exists is restored`() {
        assertEquals("b", restoredChildId("b", listOf(a, b)))
    }

    @Test
    fun `nothing persisted restores nothing`() {
        assertNull(restoredChildId(null, listOf(a, b)))
    }

    @Test
    fun `persisted child that no longer exists restores nothing`() {
        assertNull(restoredChildId("ghost", listOf(a, b)))
    }

    @Test
    fun `children not loaded yet restores nothing`() {
        assertNull(restoredChildId("a", emptyList()))
    }
}
