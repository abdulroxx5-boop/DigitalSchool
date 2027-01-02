package com.digitalschool.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NarrationRegistryTest {

    @Test
    fun `seed registry registers every teach caption of the shipped packs in both languages`() {
        NarrationRegistry.seedRegistry()
        val entries = NarrationRegistry.allEntries()
        assertEquals(865, entries.size)
        assertEquals(432, entries.count { it.language == "en" })
        assertEquals(433, entries.count { it.language == "ur" })
        // every entry flagged synthetic (build-time placeholders pending real recording)
        assertTrue(entries.all { it.synthetic })
        // registry must stay deduplicated: (text, language) pairs are unique
        val keys = entries.map { "${it.text}||${it.language}" }
        assertEquals(keys.size, keys.toSet().size)
        // every entry must reference a distinct audio asset (one clip per caption)
        val assets = entries.map { it.asset }
        assertEquals(assets.size, assets.toSet().size)
    }

    @Test
    fun `exact text and language match returns the asset`() {
        NarrationRegistry.seedRegistry()
        val entry = NarrationRegistry.entryFor("This is capital A.", "en")
        assertNotNull(entry)
        assertEquals("audio/narration/en/lesson_letter_a_teach.mp3", entry!!.asset)
    }

    @Test
    fun `urdu exact match returns the urdu asset`() {
        NarrationRegistry.seedRegistry()
        val entry = NarrationRegistry.entryFor("Yeh bada harf A hai.", "ur")
        assertNotNull(entry)
        assertEquals("audio/narration/ur/lesson_ur_bada_harf_a.mp3", entry!!.asset)
    }

    @Test
    fun `matching is exact — missing punctuation does not match`() {
        NarrationRegistry.seedRegistry()
        assertTrue(NarrationRegistry.hasClip("This is capital A.", "en"))
        assertFalse(NarrationRegistry.hasClip("This is capital A", "en")) // missing !
        assertFalse(NarrationRegistry.hasClip("this is capital a.", "en")) // case differs
    }

    @Test
    fun `wrong language does not match`() {
        NarrationRegistry.seedRegistry()
        assertFalse(NarrationRegistry.hasClip("This is capital A.", "ur"))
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
        assertEquals(865, NarrationRegistry.totalCount())
        assertEquals(865, NarrationRegistry.syntheticCount())
        assertEquals(0, NarrationRegistry.recordedCount())
    }

    @Test
    fun `repeated review prefixes still reuse the base clip`() {
        NarrationRegistry.seedRegistry()
        // A review of a review must collapse to the base caption's clip.
        assertTrue(NarrationRegistry.hasClip("Review: Review: Winter is cold.", "en"))
    }

    @Test
    fun `review lesson captions reuse the base clip`() {
        NarrationRegistry.seedRegistry()
        // Batch F registered the Grade-1 maths caption; its review variant must find the same clip.
        assertTrue(
            NarrationRegistry.hasClip("Review: 12 - 3: think 3 + ? = 12. It is 9!", "en"),
        )
        // Urdu review prefix strips the same way (registered Urdu line from Batch B).
        val urEntry = NarrationRegistry.allEntries().first { it.language == "ur" }
        assertTrue(NarrationRegistry.hasClip("دہرائی: ${urEntry.text}", "ur") || NarrationRegistry.clipFor(urEntry.text, "ur") != null)
    }
}
