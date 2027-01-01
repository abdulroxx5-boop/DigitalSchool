package com.digitalschool.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterVoicesTest {

    @Test
    fun `momo and teacher have distinct, bounded voices`() {
        val momo = CharacterVoices.profileFor(CharacterVoices.VoiceRole.MOMO)
        val teacher = CharacterVoices.profileFor(CharacterVoices.VoiceRole.TEACHER)
        assertNotEquals(momo, teacher)
        // Distinct character without distortion: pitch/rate stay inside safe device bounds.
        for (profile in listOf(momo, teacher)) {
            assertTrue(profile.pitch in 0.5f..2.0f)
            assertTrue(profile.rate in 0.5f..2.0f)
        }
        assertTrue(momo.pitch > teacher.pitch) // Momo is the higher-pitched character
        assertTrue(momo.rate > teacher.rate)   // storyteller is deliberately a touch slower
    }

    @Test
    fun `profiles are deterministic`() {
        assertEquals(
            CharacterVoices.profileFor(CharacterVoices.VoiceRole.MOMO),
            CharacterVoices.profileFor(CharacterVoices.VoiceRole.MOMO),
        )
        assertEquals(
            CharacterVoices.profileFor(CharacterVoices.VoiceRole.TEACHER),
            CharacterVoices.profileFor(CharacterVoices.VoiceRole.TEACHER),
        )
    }

    @Test
    fun `tts codes map to honest availability`() {
        assertEquals(
            LanguageStatus.AVAILABLE,
            CharacterVoices.statusOf(TextToSpeechCodes.LANG_COUNTRY_VAR_AVAILABLE),
        )
        assertEquals(LanguageStatus.AVAILABLE, CharacterVoices.statusOf(TextToSpeechCodes.LANG_AVAILABLE))
        assertEquals(LanguageStatus.AVAILABLE, CharacterVoices.statusOf(TextToSpeechCodes.LANG_COUNTRY_AVAILABLE))
        assertEquals(LanguageStatus.NOT_ON_DEVICE, CharacterVoices.statusOf(TextToSpeechCodes.LANG_MISSING_DATA))
        assertEquals(LanguageStatus.NOT_ON_DEVICE, CharacterVoices.statusOf(TextToSpeechCodes.LANG_NOT_SUPPORTED))
        // anything unknown-below-range is treated as unavailable, never as available
        assertEquals(LanguageStatus.NOT_ON_DEVICE, CharacterVoices.statusOf(-99))
    }
}
