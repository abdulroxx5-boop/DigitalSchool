package com.digitalschool.app.audio

/**
 * Pure character-voice definitions for the Stage 7 pilot: distinct characters are produced by
 * varying pitch/rate of the device's own speech engine — no cloud synthesis, no voice cloning,
 * and the teacher voice stays separate from character voices. Values are deliberately bounded
 * so no character ever sounds distorted.
 */
object CharacterVoices {

    enum class VoiceRole { MOMO, TEACHER }

    data class Profile(val pitch: Float, val rate: Float)

    fun profileFor(role: VoiceRole): Profile = when (role) {
        VoiceRole.MOMO -> Profile(pitch = 1.35f, rate = 1.0f)
        VoiceRole.TEACHER -> Profile(pitch = 1.0f, rate = 0.95f)
    }

    /**
     * Maps a TextToSpeech `isLanguageAvailable` result to an honest status.
     * Values: >= LANG_AVAILABLE means the language is installed; MISSING_DATA / NOT_SUPPORTED
     * mean the device genuinely cannot speak it — reported, never faked.
     */
    fun statusOf(ttsResult: Int): LanguageStatus = when {
        ttsResult >= TextToSpeechCodes.LANG_AVAILABLE -> LanguageStatus.AVAILABLE
        else -> LanguageStatus.NOT_ON_DEVICE
    }
}

/** Honest per-language availability: null means "not known yet" (init still running). */
enum class LanguageStatus { AVAILABLE, NOT_ON_DEVICE }

/**
 * Compile-time copies of TextToSpeech constants so pure tests can exercise the mapping
 * without touching the Android runtime. Values match the platform contract.
 */
object TextToSpeechCodes {
    const val LANG_NOT_SUPPORTED = -2
    const val LANG_MISSING_DATA = -1
    const val LANG_AVAILABLE = 0
    const val LANG_COUNTRY_AVAILABLE = 1
    const val LANG_COUNTRY_VAR_AVAILABLE = 2
}
