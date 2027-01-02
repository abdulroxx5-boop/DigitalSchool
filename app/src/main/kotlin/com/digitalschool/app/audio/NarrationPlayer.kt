package com.digitalschool.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import java.util.concurrent.ConcurrentHashMap

/**
 * Bundled-MP3 narration player. Replaces the on-device TextToSpeech path for lesson and story
 * narration in the release flow.
 *
 * Honesty rules:
 *  - Plays ONLY bundled MP3 assets registered in [NarrationRegistry]. No runtime synthesis,
 *    no remote fetch, no fallback to a different sentence.
 *  - When a clip is missing from the registry/assets, the caller is told (missing = true) and
 *    must show an honest missing-audio state — never fake playback.
 *  - Audio focus is requested before play and abandoned on stop/completion/error so other
 *    apps' audio is respected and nothing plays in the background.
 *  - Line-start callbacks fire exactly when a clip begins; isSpeaking reflects real state.
 */
object NarrationPlayer {

    /** Result of a play request. */
    data class PlayResult(
        /** true when a clip was found and playback started. */
        val played: Boolean,
        /** true when no registry entry or asset exists for the requested line. */
        val missing: Boolean,
        val entry: NarrationRegistry.Entry?,
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private val players = ConcurrentHashMap<String, MediaPlayer>()

    /** Persisted parent toggle: narration on/off across restarts. Defaults to on. */
    var enabled: Boolean = true
        private set

    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var hasFocus = false

    fun setEnabled(value: Boolean) {
        enabled = value
        if (!value) stopAll()
    }

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else mainHandler.post(block)
    }

    /** Ensure audio focus before speaking. */
    private fun ensureFocus(context: Context): Boolean {
        if (hasFocus) return true
        audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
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
                    onMain { stopAll() }
                }
            }
            .build()
            .also { focusRequest = it }
        hasFocus = manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    private fun abandonFocus() {
        val request = focusRequest ?: return
        try { audioManager?.abandonAudioFocusRequest(request) } catch (e: Exception) {}
        focusRequest = null
        hasFocus = false
    }

    /** Releases audio focus as soon as nothing is playing, so other apps are never ducked. */
    private fun abandonFocusIfIdle() {
        if (players.isEmpty()) abandonFocus()
    }

    private fun playerFor(key: String): MediaPlayer? = players[key]

    private fun putPlayer(key: String, player: MediaPlayer) {
        players[key] = player
    }

    private fun removePlayer(key: String) {
        players.remove(key)
    }

    /**
     * Plays one narration line from the bundled assets.
     *
     * @param context Android context (for assets + audio focus).
     * @param key Unique playback key (screen + line id) so concurrent lines don't collide.
     * @param text Exact full text (must match a registry entry exactly after trim/collapse).
     * @param language "en" or "ur".
     * @param onLineStart Called on the main thread when a clip actually starts playing.
     * @param onComplete Called on the main thread when playback finishes, stops or errors.
     * @return PlayResult indicating whether playback started or the line is missing.
     */
    fun play(
        context: Context,
        key: String,
        text: String,
        language: String,
        onLineStart: (() -> Unit)? = null,
        onComplete: (() -> Unit)? = null,
        onError: (() -> Unit)? = null,
    ): PlayResult {
        if (!enabled) return PlayResult(false, false, null)
        stop(key) // never overlap the same key

        val entry = NarrationRegistry.entryFor(text, language) ?: return PlayResult(false, true, null)
        val assetPath = entry.asset

        // Verify the asset exists before claiming playback.
        val assetFd = try {
            context.assets.openFd(assetPath)
        } catch (e: Exception) {
            return PlayResult(false, true, entry) // registered but asset missing — honest
        }

        if (!ensureFocus(context)) return PlayResult(false, true, entry)

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            setDataSource(assetFd.fileDescriptor, assetFd.startOffset, assetFd.length)
            assetFd.close()
            setOnCompletionListener { onMain { releasePlayer(key); abandonFocusIfIdle(); onComplete?.invoke() } }
            setOnErrorListener { _, _, _ ->
                onMain { releasePlayer(key); abandonFocusIfIdle(); onError?.invoke(); onComplete?.invoke() }
                false // handled
            }
            prepare()
            start()
        }
        putPlayer(key, player)

        onMain { onLineStart?.invoke() }
        return PlayResult(true, false, entry)
    }

    /** Stops playback for a key and releases its player; abandons focus when nothing remains. */
    fun stop(key: String) {
        playerFor(key)?.let { p ->
            try { p.stop() } catch (_: Exception) {}
            p.release()
        }
        removePlayer(key)
        abandonFocusIfIdle()
    }

    /** Stops and releases every player; abandons audio focus. */
    fun stopAll() {
        players.keys.toList().forEach { key ->
            players[key]?.let { p ->
                try { p.stop() } catch (_: Exception) {}
                p.release()
            }
        }
        players.clear()
        abandonFocus()
    }

    fun isSpeaking(key: String): Boolean = playerFor(key)?.isPlaying == true

    private fun releasePlayer(key: String) {
        players[key]?.release()
        removePlayer(key)
    }
}
