package com.digitalschool.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.digitalschool.app.audio.CharacterVoices.VoiceRole
import java.util.Locale

/**
 * On-device speech wrapper for the character-voice pilot. Honesty rules:
 *  - No cloud synthesis: the engine is whatever the device ships (TextToSpeech).
 *  - If the engine is missing or a language is not installed, callers get a null/false —
 *    screens keep showing captions and the parent sees the real availability matrix.
 *  - Audio focus is requested before speaking and abandoned when speech ends or is stopped,
 *    so other apps' audio is respected and nothing plays in the background.
 *  - Nothing spoken or about the child is logged.
 */
object VoiceNarrator {

    /** null while init is still running, "ready" or "failed" once the engine answered. */
    @Volatile
    var initStatus: String? = null
        private set

    @Volatile
    var enabled: Boolean = true
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private val availability = mutableMapOf<String, Int>() // language code → raw tts result

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }

    /** Idempotent engine warm-up; safe to call from any thread. */
    fun ensureStarted(context: Context) {
        if (!enabled || tts != null) return
        onMain {
            if (tts != null || !enabled) return@onMain
            audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    initStatus = "ready"
                    refreshAvailability()
                } else {
                    initStatus = "failed"
                    tts = null
                }
            }
            tts?.setOnUtteranceProgressListener(ProgressListener)
        }
    }

    private fun refreshAvailability() {
        val engine = tts ?: return
        for (lang in listOf("en", "ur")) {
            availability[lang] = engine.isLanguageAvailable(Locale(lang))
        }
    }

    /** Real availability for a lesson language; null = engine still initialising (shown as "checking"). */
    fun availabilityFor(language: String): Boolean? {
        val raw = availability[language] ?: return null
        return CharacterVoices.statusOf(raw) == LanguageStatus.AVAILABLE
    }

    fun setPersisted(value: Boolean) {
        enabled = value
    }

    fun setEnabled(value: Boolean, context: Context) {
        enabled = value
        if (!value) {
            stop()
            onMain {
                tts?.shutdown()
                tts = null
                initStatus = null
                availability.clear()
            }
        } else {
            ensureStarted(context)
        }
    }

    /** Speaks one line with the role's voice; a no-op when disabled, engine missing, or language unavailable. */
    fun speak(role: VoiceRole, text: String, language: String) {
        if (!enabled) return
        val raw = availability[language] ?: return
        if (CharacterVoices.statusOf(raw) != LanguageStatus.AVAILABLE) return
        val profile = CharacterVoices.profileFor(role)
        onMain {
            val active = tts ?: return@onMain
            if (!requestFocus()) return@onMain
            active.setLanguage(Locale(language))
            active.setPitch(profile.pitch)
            active.setSpeechRate(profile.rate)
            active.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ds-${role.name.lowercase()}-${System.nanoTime()}")
        }
    }

    fun stop() {
        onMain {
            tts?.stop()
            abandonFocus()
        }
    }

    private fun requestFocus(): Boolean {
        val manager = audioManager ?: return false
        val request = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
                ) {
                    onMain { tts?.stop() }
                }
            }
            .build()
            .also { focusRequest = it }
        return manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    internal fun abandonFocus() {
        val request = focusRequest ?: return
        try {
            audioManager?.abandonAudioFocusRequest(request)
        } catch (e: Exception) {
            // focus cleanup is best-effort; never crash narration on it
        }
    }

    /** Abandons focus whenever the engine finishes, errors or is stopped mid-line. */
    private object ProgressListener : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}

        override fun onDone(utteranceId: String?) = abandonFocus()

        override fun onError(utteranceId: String?) = abandonFocus()

        override fun onStop(utteranceId: String?, interrupted: Boolean) = abandonFocus()
    }
}
