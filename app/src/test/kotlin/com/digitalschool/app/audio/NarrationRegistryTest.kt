package com.digitalschool.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NarrationRegistryTest {

    @Test
    fun `seed registry registers exactly ten bilingual entries`() {
        NarrationRegistry.seedRegistry()
        val entries = NarrationRegistry.allEntries()
        assertEquals(10, entries.size)
        assertEquals(5, entries.count { it.language == "en" })
        assertEquals(5, entries.count { it.language == "ur" })
        // every entry flagged synthetic (build-time placeholders pending real recording)
        assertTrue(entries.all { it.synthetic })
    }

    @Test
    fun `exact text and language match returns the asset`() {
        NarrationRegistry.seedRegistry()
        val entry = NarrationRegistry.entryFor("Let\u2019s count with Momo: one, two, three!", "en")
        assertNotNull(entry)
        assertEquals("audio/narration/en/lesson_counting_1_10_teach_1.mp3", entry!!.asset)
    }

    @Test
    fun `urdu exact match returns the urdu asset`() {
        NarrationRegistry.seedRegistry()
        val entry = NarrationRegistry.entryFor("\u0622\u06cc\u0644\u064a\u0626 \u0645\u0648\u0645\u0648 \u0643\u0649 \u0633\u0627\u062b \u06af\u06cc\u0646\u064a\u0646: \u0627\u06cc\u06a9\u0648\u0627\u0646\u0627, \u062f\u0648, \u062a\u06cc\u0646\u0627!", "ur")
        assertNotNull(entry)
        assertTrue(entry!!.asset.contains("audio/narration/ur/"))
    }

    @Test
    fun `matching is exact — missing punctuation does not match`() {
        NarrationRegistry.seedRegistry()
        assertTrue(NarrationRegistry.hasClip("Let\u2019s count with Momo: one, two, three!", "en"))
        assertFalse(NarrationRegistry.hasClip("Let\u2019s count with Momo: one, two, three", "en")) // missing !
        assertFalse(NarrationRegistry.hasClip("lets count with momo: one, two, three!", "en")) // case differs
    }

    @Test
    fun `wrong language does not match`() {
        NarrationRegistry.seedRegistry()
        assertFalse(NarrationRegistry.hasClip("Let\u2019s count with Momo: one, two, three!", "ur"))
        assertFalse(NarrationRegistry.hasClip("\u0622\u06cc\u0644\u064a\u0626 \u0645\u0648\u0645\u0648", "en"))
    }

    @Test
    fun `clipFor returns null for unregistered lines`() {
        NarrationRegistry.seedRegistry()
        assertNull(NarrationRegistry.clipFor("This line was never registered.", "en"))
    }

    @Test
    fun `coverage and counters are honest`() {
        NarrationRegistry.seedRegistry()
        assertEquals(10, NarrationRegistry.totalCount())
        assertEquals(10, NarrationRegistry.syntheticCount())
        assertEquals(0, NarrationRegistry.recordedCount())
    }
}
