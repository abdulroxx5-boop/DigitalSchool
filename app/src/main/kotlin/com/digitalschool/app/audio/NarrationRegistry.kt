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

    /** Coverage of registered lines (every registered entry has an asset by construction). */
    fun coverage(): Float {
        if (entries.isEmpty()) return 0f
        return 1f
    }

    fun syntheticCount(): Int = entries.count { it.synthetic }
    fun recordedCount(): Int = entries.count { !it.synthetic }
    fun totalCount(): Int = entries.size

    /**
     * Seeds bundled narration clips (Batch B-E). Idempotent: safe to
     * call from [AppStore.init] once and from every test.
     *
     * First 10 entries (Batch B): counting + letter A, EN + UR.
     * Next 10 entries (Batch C): English teach captions, synthetic.
     * Next 10 entries (Batch D): English teach captions, synthetic.
     * Next 10 entries (Batch E): English teach captions, synthetic.
     */
    fun seedRegistry() {
        entries.clear()
        index.clear()
        register(
            Entry(
                text = "Let\u2019s count with Momo: one, two, three!",
                language = "en",
                asset = "audio/narration/en/lesson_counting_1_10_teach_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "آئیے مومو کے ساتھ گنیں: ایک، دو، تین!",
                language = "ur",
                asset = "audio/narration/ur/lesson_counting_1_10_teach_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tap the number three.",
                language = "en",
                asset = "audio/narration/en/lesson_counting_1_10_pick_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\u062a\u06cc\u0646 \u062f\u062f\u062f \u062e\u062f\u0648\u06cc\u0629.",
                language = "ur",
                asset = "audio/narration/ur/lesson_counting_1_10_pick_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Three dots together make a small group.",
                language = "en",
                asset = "audio/narration/en/lesson_counting_1_10_teach_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\u062a\u06cc\u0646 \u0646\u0642\u062a\u0629 \u0645\u0644 \u0643\u0631 \u0627\u06cc\u06a9 \u062e\u0648\u062a\u0647 \u0628\u0646\u0627\u062a\u0647 \u062d\u06cc\u0647.",
                language = "ur",
                asset = "audio/narration/ur/lesson_counting_1_10_teach_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tap the card with three dots.",
                language = "en",
                asset = "audio/narration/en/lesson_counting_1_10_pick_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\u062a\u06cc\u0646 \u0646\u0642\u062a\u0627\u0646 \u0648\u0627\u0644\u0627 \u0643\u0627\u0631\u062f \u062e\u0648\u062f\u0648\u06cc\u0629.",
                language = "ur",
                asset = "audio/narration/ur/lesson_counting_1_10_pick_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital A.",
                language = "en",
                asset = "audio/narration/en/lesson_letter_a_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\u064a\u0647 \u0628\u0631\u062f\u0627 \u062d\u0631\u0641 A \u0647\u06cc\u0647.",
                language = "ur",
                asset = "audio/narration/ur/lesson_letter_a_teach.mp3",
                synthetic = true,
            )
        )

        // Batch C: English teach captions (synthetic)
        register(
            Entry(
                text = "A B C D E F G.",
                language = "en",
                asset = "audio/narration/en/lesson_abc_song_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A circle is round.",
                language = "en",
                asset = "audio/narration/en/lesson_circle_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A for Apple.",
                language = "en",
                asset = "audio/narration/en/lesson_apple_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A friend plays and shares.",
                language = "en",
                asset = "audio/narration/en/lesson_friend_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A heart means love.",
                language = "en",
                asset = "audio/narration/en/lesson_heart_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A rectangle has four sides.",
                language = "en",
                asset = "audio/narration/en/lesson_rectangle_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A square has four equal sides.",
                language = "en",
                asset = "audio/narration/en/lesson_square_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A star shines in the night.",
                language = "en",
                asset = "audio/narration/en/lesson_star_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A triangle has three sides.",
                language = "en",
                asset = "audio/narration/en/lesson_triangle_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Abba means father.",
                language = "en",
                asset = "audio/narration/en/lesson_abba_teach.mp3",
                synthetic = true,
            )
        )
        // Batch D: English teach captions (synthetic)
        register(
            Entry(
                text = """Alif with fatha sounds like "aa".""",
                language = "en",
                asset = "audio/narration/en/lesson_alif_fatha_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi means mother.",
                language = "en",
                asset = "audio/narration/en/lesson_ammi_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "B for Ball.",
                language = "en",
                asset = "audio/narration/en/lesson_ball_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = """Ba with fatha sounds like "ba".""",
                language = "en",
                asset = "audio/narration/en/lesson_ba_fatha_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Baa baa black sheep.",
                language = "en",
                asset = "audio/narration/en/lesson_baa_baa_black_sheep_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Behen means sister.",
                language = "en",
                asset = "audio/narration/en/lesson_behen_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhai means brother.",
                language = "en",
                asset = "audio/narration/en/lesson_bhai_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Brush your teeth daily.",
                language = "en",
                asset = "audio/narration/en/lesson_brush_teeth_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "C for Cat.",
                language = "en",
                asset = "audio/narration/en/lesson_cat_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "D for Dog.",
                language = "en",
                asset = "audio/narration/en/lesson_dog_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dost means friend.",
                language = "en",
                asset = "audio/narration/en/lesson_dost_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "E for Elephant.",
                language = "en",
                asset = "audio/narration/en/lesson_elephant_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "F for Fish.",
                language = "en",
                asset = "audio/narration/en/lesson_fish_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Family loves and cares.",
                language = "en",
                asset = "audio/narration/en/lesson_family_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "G for Goat.",
                language = "en",
                asset = "audio/narration/en/lesson_goat_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghar means home.",
                language = "en",
                asset = "audio/narration/en/lesson_ghar_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "H for Hen.",
                language = "en",
                asset = "audio/narration/en/lesson_hen_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "I for Igloo.",
                language = "en",
                asset = "audio/narration/en/lesson_igloo_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Incy Wincy spider climbed up.",
                language = "en",
                asset = "audio/narration/en/lesson_incy_wincy_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islamabad is the capital.",
                language = "en",
                asset = "audio/narration/en/lesson_islamabad_teach.mp3",
                synthetic = true,
            )
        )
    }
}
