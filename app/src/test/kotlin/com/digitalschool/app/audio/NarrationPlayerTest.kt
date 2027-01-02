package com.digitalschool.app.audio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * NarrationPlayer is the bundled-MP3 replacement for the on-device TTS path.
 *
 * Robolectric's MediaPlayer shadow cannot resolve real asset file descriptors, so
 * successful playback is verified on a device (release checklist) rather than here.
 * These tests cover the deterministic decision logic: missing text, missing asset,
 * narration-off gating, and stop/isSpeaking safety.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationPlayerTest {

    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `unregistered text reports missing`() {
        NarrationRegistry.seedRegistry()
        val result: NarrationPlayer.PlayResult = NarrationPlayer.play(
            context = context(),
            key = "player-test-1",
            text = "This line is not in the registry.",
            language = "en",
        )
        assertEquals(false, result.played)
        assertEquals(true, result.missing)
        assertNull(result.entry)
    }

    @Test
    fun `registered text with no bundled asset reports missing`() {
        NarrationRegistry.seedRegistry()
        NarrationRegistry.register(
            NarrationRegistry.Entry(
                text = "A line whose clip is missing.",
                language = "en",
                asset = "audio/narration/en/does-not-exist.mp3",
                synthetic = true,
            )
        )
        val result: NarrationPlayer.PlayResult = NarrationPlayer.play(
            context = context(),
            key = "player-test-2",
            text = "A line whose clip is missing.",
            language = "en",
        )
        assertEquals(false, result.played)
        assertEquals(true, result.missing)
        assertNotNull(result.entry)
        assertEquals("audio/narration/en/does-not-exist.mp3", result.entry!!.asset)
    }

    @Test
    fun `registered text with a bundled asset has a resolvable clip`() {
        NarrationRegistry.seedRegistry()
        // exact registry match
        assertTrue(NarrationRegistry.hasClip("This is capital A.", "en"))
        val entry = NarrationRegistry.entryFor("This is capital A.", "en")
        assertNotNull(entry)
        assertEquals(true, entry!!.synthetic)
        // the bundled asset must exist so playback can proceed on a real device
        context().assets.openFd(entry.asset).use { fd -> assertNotNull(fd) }
    }

    @Test
    fun `stop and isSpeaking are safe for unknown keys`() {
        NarrationRegistry.seedRegistry()
        NarrationPlayer.stop("never-played-key")
        assertEquals(false, NarrationPlayer.isSpeaking("never-played-key"))
    }

    @Test
    fun `stopAll is safe with nothing playing`() {
        // S1: the app stops all narration when backgrounded (MainActivity.onPause).
        // With nothing playing it must be a harmless no-op, never a crash.
        NarrationPlayer.stopAll()
        assertEquals(false, NarrationPlayer.isSpeaking("never-played-key"))
    }

    @Test
    fun `narration off means nothing plays`() {
        NarrationRegistry.seedRegistry()
        NarrationPlayer.setEnabled(false)
        try {
            val result: NarrationPlayer.PlayResult = NarrationPlayer.play(
                context = context(),
                key = "player-test-5",
                text = "This is capital A.",
                language = "en",
            )
            assertEquals(false, result.played)
            assertEquals(false, result.missing)
        } finally {
            NarrationPlayer.setEnabled(true)
        }
    }
}
