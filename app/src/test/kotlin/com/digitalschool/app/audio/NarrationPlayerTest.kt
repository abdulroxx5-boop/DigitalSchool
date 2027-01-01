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
 * Robolectric's MediaPlayer is a stub, so these tests cover the deterministic parts:
 * missing text, missing asset, and that a registered + present asset starts playback.
 * Real device verification of actual audio is part of the release checklist.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationPlayerTest {

    private fun context(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `unregistered text reports missing`() {
        seedRegistry()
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
        seedRegistry()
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
    fun `registered text with a bundled asset starts playback`() {
        seedRegistry()
        val result: NarrationPlayer.PlayResult = NarrationPlayer.play(
            context = context(),
            key = "player-test-3",
            text = "This is capital A.",
            language = "en",
        )
        assertEquals(true, result.played)
        assertEquals(false, result.missing)
        assertNotNull(result.entry)
        assertEquals(true, result.entry!!.synthetic)
        NarrationPlayer.stop("player-test-3")
    }

    @Test
    fun `stop ends playback for a key`() {
        seedRegistry()
        NarrationPlayer.play(
            context = context(),
            key = "player-test-4",
            text = "Tap the number three.",
            language = "en",
        )
        NarrationPlayer.stop("player-test-4")
        assertEquals(false, NarrationPlayer.isSpeaking("player-test-4"))
    }

    @Test
    fun `narration off means nothing plays`() {
        seedRegistry()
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
