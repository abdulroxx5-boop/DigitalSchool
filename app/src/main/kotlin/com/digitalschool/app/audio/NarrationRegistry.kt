package com.digitalschool.app.audio

/**
 * Narration registry: exact full-text + exact-language mapping to a bundled MP3 asset.
 *
 * Honesty rules (never relaxed):
 *  - Matching normalizes ONLY by trimming and collapsing whitespace. No substring, fuzzy,
 *    partial, filename-based, case-stripped, punctuation-stripped or diacritic-stripped
 *    matching — a line either matches exactly or it is missing.
 *  - Every entry stores the language it was recorded in ("en" or "ur") and is flagged
 *    synthetic when the clip was build-time generated rather than human-recorded.
 *  - A missing clip is reported honestly; the UI shows a missing-audio state and skips
 *    narration rather than playing a different sentence or faking playback.
 */
object NarrationRegistry {

    /** One registered narration line. */
    data class Entry(
        /** Normalized full text (trimmed, whitespace collapsed). */
        val text: String,
        /** Language code: "en" or "ur". */
        val language: String,
        /** Bundled asset path, e.g. "audio/narration/en/lesson_a_caption.mp3". */
        val asset: String,
        /** true when the clip is build-time synthetic, never human-recorded. */
        val synthetic: Boolean,
    )

    /** All registered lines, in insertion order. */
    private val entries = mutableListOf<Entry>()

    /** Exact (normalized text, language) → entry. */
    private val index = mutableMapOf<String, Entry>()

    private fun normalize(text: String): String = text.trim().replace(Regex("\\s+"), " ")
    private fun key(text: String, language: String): String = "${normalize(text)}||$language"

    fun register(entry: Entry) {
        entries += entry
        index[key(entry.text, entry.language)] = entry
    }

    /** Returns the asset path for an exact text+language match, or null when missing. */
    fun clipFor(text: String, language: String): String? = index[key(text, language)]?.asset

    /** Returns the full entry for exact matching, or null. */
    fun entryFor(text: String, language: String): Entry? = index[key(text, language)]

    fun hasClip(text: String, language: String): Boolean = index.containsKey(key(text, language))

    fun allEntries(): List<Entry> = entries.toList()

    /** Coverage: fraction of registered lines that point to an existing asset. Assets are
     *  assumed present when registered here; missing assets are reported by the player. */
    fun coverage(): Float {
        if (entries.isEmpty()) return 0f
        // every registered entry has an asset by construction, so coverage of registered
        // lines is 100%; the meaningful denominator (all lesson lines in the pack) is
        // reported by the settings screen separately.
        return 1f
    }

    fun syntheticCount(): Int = entries.count { it.synthetic }
    fun recordedCount(): Int = entries.count { !it.synthetic }
    fun totalCount(): Int = entries.size
}

// ---------------------------------------------------------------------------
// Initial registrations (Batch B): first 10 bundled synthetic narration clips.
//
// These are build-time synthetic MP3s (clearly labeled), NOT human narration.
// Asset files live under app/src/main/assets/audio/narration/{en,ur}/.
// ---------------------------------------------------------------------------
fun seedRegistry() {
    // Idempotent re-seed: safe to call from AppStore.init once and from every test.
    entries.clear()
    index.clear()
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "Let’s count with Momo: one, two, three!",
            language = "en",
            asset = "audio/narration/en/lesson_counting_1_10_teach_1.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "آئیے مومو کے ساتھ گنیں: ایک، دو، تین!",
            language = "ur",
            asset = "audio/narration/ur/lesson_counting_1_10_teach_1.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "Tap the number three.",
            language = "en",
            asset = "audio/narration/en/lesson_counting_1_10_pick_1.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "تین عدد چھوئیے۔",
            language = "ur",
            asset = "audio/narration/ur/lesson_counting_1_10_pick_1.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "Three dots together make a small group.",
            language = "en",
            asset = "audio/narration/en/lesson_counting_1_10_teach_2.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "تین نقطے مل کر ایک چھوٹا گروہ بناتے ہیں۔",
            language = "ur",
            asset = "audio/narration/ur/lesson_counting_1_10_teach_2.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "Tap the card with three dots.",
            language = "en",
            asset = "audio/narration/en/lesson_counting_1_10_pick_2.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "تین نقطوں والا کارڈ چھوئیے۔",
            language = "ur",
            asset = "audio/narration/ur/lesson_counting_1_10_pick_2.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "This is capital A.",
            language = "en",
            asset = "audio/narration/en/lesson_letter_a_teach.mp3",
            synthetic = true,
        )
    )
    NarrationRegistry.register(
        NarrationRegistry.Entry(
            text = "یہ بڑا حرف A ہے۔",
            language = "ur",
            asset = "audio/narration/ur/lesson_letter_a_teach.mp3",
            synthetic = true,
        )
    )
}
