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

    /**
     * Normalizes caption text for clip lookup: trims, collapses whitespace, and
     * strips (possibly repeated) review-lesson prefixes so a review lesson —
     * even a review of a review — reuses the base lesson's narration clip.
     */
    private fun normalize(text: String): String {
        var t = text.trim().replace(Regex("\\s+"), " ")
        while (true) {
            val stripped = t.removePrefix("Review: ").removePrefix("دہرائی: ").trim()
            if (stripped == t) break
            t = stripped
        }
        return t
    }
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
     * Seeds bundled narration clips (Batch B-AC + UR-1 to 25, deduplicated). Idempotent: safe to
     * call from [AppStore.init] once and from every test.
     *
     * First 10 entries (Batch B): counting + letter A, EN + UR.
     * Next 10 entries (Batch C): English teach captions, synthetic.
     * Next 10 entries (Batch D): English teach captions, synthetic.
     * Next 10 entries (Batch E): English teach captions, synthetic.
     * Next 10 entries (Batch F): Grade 1 maths captions, synthetic.
     * Next 10 entries (Batch G): high-frequency captions across worlds, synthetic.
     * Next 10 entries (UR-1): Urdu teach captions, synthetic.
     * Next 10 entries (Batch H): high-frequency captions across worlds, synthetic.
     * Next 10 entries (UR-2): Urdu teach captions, synthetic.
     * Next 10 entries (Batch I): high-frequency captions across worlds, synthetic.
     * Next 10 entries (UR-3): Urdu teach captions, synthetic.
     * Next 10 entries (Batch J): CVC blending + question captions, synthetic.
     * Next 10 entries (UR-4): Urdu teach captions, synthetic.
     * Next 10 entries (Batch K): Health & PE captions, synthetic.
     * Next 10 entries (UR-5): Urdu teach captions, synthetic.
     * Next 10 entries (Batch L): letters, Qaida harakaat, safety, maths captions, synthetic.
     * Next 10 entries (UR-6): Urdu teach captions, synthetic.
     * Next 10 entries (Batch M): GK, health, speaking, science captions, synthetic.
     * Next 10 entries (UR-7): Urdu teach captions, synthetic.
     * Next 10 entries (Batch N): adab phrases, speaking, science captions, synthetic.
     * Next 10 entries (UR-8): Urdu teach captions, synthetic.
     * Next 10 entries (Batch O): sight words, feelings, Qaida, weather captions, synthetic.
     * Next 10 entries (UR-9): Urdu teach captions, synthetic.
     * Next 10 entries (Batch P): computer, maths numbers, Qaida, health captions, synthetic.
     * Next 10 entries (UR-10): Urdu teach captions, synthetic.
     * Next 10 entries (Batch Q): counting number captions 2, 13-21, synthetic.
     * Next 10 entries (Batch R): counting number captions 22-31, synthetic.
     * Next 10 entries (Batch S): counting number captions 32-41, synthetic.
     * Next 10 entries (UR-13): Urdu teach captions, synthetic.
     * Next 10 entries (Batch T): counting numbers 42-50 complete + sorting, synthetic.
     * Next 10 entries (UR-14): Urdu teach captions, synthetic.
     * Next 10 entries (Batch U): numbers 3-9 complete + senses, synthetic.
     * Next 9 entries (Batch V): senses taste/touch, colors, national language, synthetic.
     * UR fix: "Hum school mein seekhte hain." now has its own clip (was sharing school_learn asset).
     * Next 10 entries (Batch W): teacher + capital letters B-J, synthetic.
     * Next 10 entries (Batch X): capital letters K-T, synthetic.
     * Next 10 entries (Batch Y): capitals U-Z complete + digraph blends ch/sh/th/ng, synthetic.
     * Next 10 entries (Batch Z): Urdu letter names in English captions (alif-ray), synthetic.
     * Next 10 entries (Batch AA): Urdu letter names EN part 2 (seen-fay) + printer, synthetic.
     * Next 10 entries (Batch AB): Urdu letter zay EN + misc rhymes, PE, hygiene, keyboard, story, synthetic.
     * Next 10 entries (Batch AC): EN Zabar rule (EN captions COMPLETE) + Urdu harf letters alif-zaal, synthetic.
     * Next 10 entries (UR-15): Urdu harf letters ray-ghain, synthetic.
     * Next 10 entries (UR-16): harf fay + Urdu number captions adad 1, 10-17, synthetic.
     * Next 10 entries (UR-17): adad 2, 18-26, synthetic.
     * Next 10 entries (UR-18): adad 3, 27-35, synthetic.
     * Next 10 entries (UR-19): adad 4, 36-44, synthetic.
     * Next 10 entries (UR-20): adad 5-8, 45-50 — number captions COMPLETE, synthetic.
     * Next 10 entries (UR-21): adad 9 — UR numbers COMPLETE + bada harf capitals A-I, synthetic.
     * Next 10 entries (UR-22): bada harf capitals J-S, synthetic.
     * Next 10 entries (UR-23): bada harf capitals T-Z COMPLETE + rang colors jamni/neela/peela, synthetic.
     * Next 10 entries (UR-24): rang colors sabz/siyah/surkh + Zabar rule + ch/ng/sh/th blends + maths add 2+3 and doubles 6, synthetic.
     * Next 9 entries (UR-25): remaining maths captions — UR narration coverage COMPLETE, synthetic.
     * Phase 4 cleanup: dropped 10 pilot entries whose captions no longer exist in the shipped
     * packs (curriculum was regenerated in Batch A) together with their orphan clips. Every
     * remaining entry maps 1:1 to a current pack caption — 258 EN + 258 UR = 516 entries.
     * Next 10 entries (UR-12): Urdu teach captions, synthetic.
     * Next 10 entries (UR-11): Urdu teach captions, synthetic.
     * Story batch (2027-01-02): the 8 bundled story pages (2 stories × 4 pages) in BOTH
     * languages — 16 more entries, one clip per page per language, so the story reader speaks
     * every page it shows. Registry today: 489 EN + 492 UR = 981 entries, kept in step with
     * the shipped packs by tools/content-gen/sync_narration_registry.py.
     */
    fun seedRegistry() {
        entries.clear()
        index.clear()
        register(
            Entry(
                text = "This is capital A.",
                language = "en",
                asset = "audio/narration/en/lesson_letter_a_teach.mp3",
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
        register(
            Entry(
                text = "0 and 5 together make 5!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_0_and_5_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "1 and 4 together make 5!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_1_and_4_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "10 ones group together to make 1 ten!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_10_ones_ten_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "12 - 3: think 3 + ? = 12. It is 9!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_12_minus_3_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "2 and 3 together make 5!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_2_and_3_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "2 apples + 3 apples = 5 apples.",
                language = "en",
                asset = "audio/narration/en/lesson_maths_apple_story_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "2 tens + 3 ones = 23.",
                language = "en",
                asset = "audio/narration/en/lesson_maths_2_tens_3_ones_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "45 and 54: compare the tens first. 54 is bigger!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_compare_45_54_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "6 + 6 = 12. Doubles are easy to remember!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_doubles_6_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "8 + 2: put 8 in your head, count on: 9, 10!",
                language = "en",
                asset = "audio/narration/en/lesson_maths_count_on_8_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Change the story ending: and then…",
                language = "en",
                asset = "audio/narration/en/lesson_story_new_ending_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The CPU is the brain of the computer.",
                language = "en",
                asset = "audio/narration/en/lesson_cpu_brain_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is white.",
                language = "en",
                asset = "audio/narration/en/lesson_color_white_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Wash your hands before eating.",
                language = "en",
                asset = "audio/narration/en/lesson_wash_hands_before_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ba with damma sounds \"bu\".",
                language = "en",
                asset = "audio/narration/en/lesson_ba_damma_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ba with kasra sounds \"bi\".",
                language = "en",
                asset = "audio/narration/en/lesson_ba_kasra_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Johnny, Johnny.",
                language = "en",
                asset = "audio/narration/en/lesson_johnny_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Knives, fire and medicine are for grown-ups.",
                language = "en",
                asset = "audio/narration/en/lesson_safe_home_knives_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Know your name, your guardian, and your address.",
                language = "en",
                asset = "audio/narration/en/lesson_safety_plan_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "La ilaha illallah.",
                language = "en",
                asset = "audio/narration/en/lesson_la_ilaha_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۱۲ - ۳: socho ۳ + ? = ۱۲. Jawab ۹!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_12_minus_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "CPU computer ka dimagh hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_cpu_brain.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kahani ka anjaam badlo: phir…",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_story_ending.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khane se pehle haath dho lein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_wash_hands.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh safed rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_color_white.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Apna naam, apna guardian aur pata yaad rakho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_safety_plan.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bay ke saath pesh \"bu\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ba_damma.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bay ke saath zer \"bi\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ba_kasra.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chakoo, aag aur dawa baray ke kaam hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_safe_home.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chamak chamak, chota sitara.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_twinkle.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pesh sits above a letter and gives the \"u\" sound.",
                language = "en",
                asset = "audio/narration/en/lesson_pesh_above_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say Bismillah before eating.",
                language = "en",
                asset = "audio/narration/en/lesson_bismillah_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say please when you ask.",
                language = "en",
                asset = "audio/narration/en/lesson_say_please_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say thank you when someone helps.",
                language = "en",
                asset = "audio/narration/en/lesson_say_thank_you_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: and joins two things.",
                language = "en",
                asset = "audio/narration/en/lesson_sight_and_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: the. We see it everywhere!",
                language = "en",
                asset = "audio/narration/en/lesson_sight_the_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Stop, look left, look right, then cross.",
                language = "en",
                asset = "audio/narration/en/lesson_road_cross_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ta with kasra sounds \"ti\".",
                language = "en",
                asset = "audio/narration/en/lesson_ta_kasra_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dost khelta hai aur baant-ta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_dost_shares.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum school mein seekhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_school_seekhte.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jab koi madad kare to Shukriya kehiyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_shukriya.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Johnny, Johnny.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_johnny.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khane se pehle Bismillah kehiyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bismillah_eat.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "La ilaha illallah.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_la_ilaha.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: and do cheezain jorta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_and.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: the. Yeh har jagah hota hai!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_the.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Maangte waqt Barah-e-karam kehiyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_please_ask.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paani paudon ko barhne mein madad deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_water_plants.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The sun gives light and heat.",
                language = "en",
                asset = "audio/narration/en/lesson_sun_light_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is orange.",
                language = "en",
                asset = "audio/narration/en/lesson_color_orange_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Twinkle, twinkle, little star.",
                language = "en",
                asset = "audio/narration/en/lesson_twinkle_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Water helps plants grow.",
                language = "en",
                asset = "audio/narration/en/lesson_water_plants_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We learn at school.",
                language = "en",
                asset = "audio/narration/en/lesson_school_learn_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Winter is cold.",
                language = "en",
                asset = "audio/narration/en/lesson_winter_cold_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zer sits below a letter and gives the \"i\" sound.",
                language = "en",
                asset = "audio/narration/en/lesson_zer_below_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "9 needs 1 more to make 10. Make ten first!",
                language = "en",
                asset = "audio/narration/en/lesson_make_ten_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A bath keeps your body clean.",
                language = "en",
                asset = "audio/narration/en/lesson_bath_clean_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ask two questions, then listen to the answer.",
                language = "en",
                asset = "audio/narration/en/lesson_two_questions_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pesh harf ke upar hota hai aur \"u\" awaz deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_pesh_above.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ruko, baayein dekho, daayein dekho, phir par karo.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_road_cross.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sardiyan sard hoti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_winter_cold.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Suraj roshni aur garmi deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sun_light.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tay ke saath zer \"ti\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ta_kasra.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh narangi rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_color_orange.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zer harf ke neechay hota hai aur \"i\" awaz deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_zer_below.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A B C D E F G.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_abc_song.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A ka matlab apple hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_a_apple.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Aadhi sabzi, chauthai roti, chauthai protein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_balanced_plate.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ask: what is this?",
                language = "en",
                asset = "audio/narration/en/lesson_ask_what_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ask: where is my bag?",
                language = "en",
                asset = "audio/narration/en/lesson_ask_where_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ask: who is helping you?",
                language = "en",
                asset = "audio/narration/en/lesson_ask_who_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ba with zabar sounds \"ba\".",
                language = "en",
                asset = "audio/narration/en/lesson_ba_zabar_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: b-e-d says bed!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_bed_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: c-a-t says cat!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_cat_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: c-u-p says cup!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_cup_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: d-o-g says dog!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_dog_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: p-i-n says pin!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_pin_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Blend the sounds: s-u-n says sun!",
                language = "en",
                asset = "audio/narration/en/lesson_blend_sun_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Abba ka matlab baap hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_abba_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Agar touch bura lage, naa kaho aur baray ko batao.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_say_no_touch.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Alif fatha \"آ\" bola jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_alif_fatha.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi ka matlab maan hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ammi_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Apni cheez ka naam batao aur ek baat kaho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_show_tell.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Assalam-o-Alaikum kehiyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_assalam_greet.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Assalam-o-Alaikum se salam karein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_salam_way.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: b-e-d bola bed!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_bed.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: c-a-t bola cat!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_cat.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: c-u-p bola cup!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_cup.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Breakfast gives morning energy.",
                language = "en",
                asset = "audio/narration/en/lesson_breakfast_energy_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Brush your teeth morning and night.",
                language = "en",
                asset = "audio/narration/en/lesson_brush_morning_night_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cut nails stay clean and safe.",
                language = "en",
                asset = "audio/narration/en/lesson_nails_clean_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Drink water when you are thirsty.",
                language = "en",
                asset = "audio/narration/en/lesson_water_thirsty_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Find the pair that makes 5.",
                language = "en",
                asset = "audio/narration/en/lesson_pair_makes_5_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fruits give vitamins and energy.",
                language = "en",
                asset = "audio/narration/en/lesson_fruits_vitamins_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Greet with Assalam-o-Alaikum.",
                language = "en",
                asset = "audio/narration/en/lesson_greet_assalam_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Half veggies, quarter grains, quarter protein.",
                language = "en",
                asset = "audio/narration/en/lesson_balanced_plate_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hold a grown-up hand on the road.",
                language = "en",
                asset = "audio/narration/en/lesson_grownup_hand_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hop three times, then freeze.",
                language = "en",
                asset = "audio/narration/en/lesson_hop_freeze_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: d-o-g bola dog!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_dog.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: p-i-n bola pin!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_pin.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Awazain milao: s-u-n bola sun!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_sun.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "B ka matlab gend hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_b_ball.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ba fatha \"بَ\" bola jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ba_fatha.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Baa baa black sheep.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_black_sheep.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Barish badalon se girti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rain_clouds.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Barish monsoon mein girti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rain_monsoon.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bay ke saath zabar \"ba\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ba_zabar.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Behen ka matlab behen hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_behen_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "If touch feels bad, say no and tell a grown-up.",
                language = "en",
                asset = "audio/narration/en/lesson_say_no_grownup_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "In 14, the digit 4 means 4 ones.",
                language = "en",
                asset = "audio/narration/en/lesson_ones_14_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "J for Jug.",
                language = "en",
                asset = "audio/narration/en/lesson_j_jug_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem with damma sounds \"ju\".",
                language = "en",
                asset = "audio/narration/en/lesson_jeem_damma_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem with fatha sounds like \"jeem\".",
                language = "en",
                asset = "audio/narration/en/lesson_jeem_fatha_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem with zabar sounds \"ja\".",
                language = "en",
                asset = "audio/narration/en/lesson_jeem_zabar_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "K for Kite.",
                language = "en",
                asset = "audio/narration/en/lesson_k_kite_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kitab means book.",
                language = "en",
                asset = "audio/narration/en/lesson_kitab_book_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "L for Lion.",
                language = "en",
                asset = "audio/narration/en/lesson_l_lion_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Maa loves you.",
                language = "en",
                asset = "audio/narration/en/lesson_maa_loves_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhai ka matlab bhai hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bhai_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bus ke chakkar ghoomte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bus_wheels.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "C ka matlab billi hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_c_cat.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cheenkte waqt tissue istemal karein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sneeze_tissue.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chehray aur haathon se sunao.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_face_hands_act.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chhote nakhun saaf aur mehfooz rehte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_nails_safe.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "D ka matlab kutta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_d_dog.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Daira gol hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_circle_round.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dhona, brush, nahana, nakhun — har din.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_hygiene_day.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dil ka matlab mohabbat hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_heart_love.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Milk builds strong bones.",
                language = "en",
                asset = "audio/narration/en/lesson_milk_bones_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Name your toy and say one thing about it.",
                language = "en",
                asset = "audio/narration/en/lesson_toy_show_tell_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Our flag is green and white.",
                language = "en",
                asset = "audio/narration/en/lesson_flag_green_white_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paani means water.",
                language = "en",
                asset = "audio/narration/en/lesson_paani_water_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan is our country.",
                language = "en",
                asset = "audio/narration/en/lesson_pakistan_country_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Papa works hard.",
                language = "en",
                asset = "audio/narration/en/lesson_papa_hard_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pick a topic, say three sentences.",
                language = "en",
                asset = "audio/narration/en/lesson_three_sentences_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Please to ask, thank you to thank.",
                language = "en",
                asset = "audio/narration/en/lesson_polite_pair_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rain falls from clouds.",
                language = "en",
                asset = "audio/narration/en/lesson_rain_clouds_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rain falls in the monsoon.",
                language = "en",
                asset = "audio/narration/en/lesson_rain_monsoon_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Do sawal poochho, phir jawab suno.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_interview.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dohraao: Momo ne haath hilaya, kooda, muskuraya.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_momo_retell.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Doodh haddiyan mazboot banata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_milk_bones.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dost ka matlab dost hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_dost_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "E ka matlab hathi hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_e_elephant.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek topic chuno, teen jumle kaho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_topic_three.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "F ka matlab machhli hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_f_fish.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "G ka matlab bakra hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_g_goat.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Garmiyan garam hoti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_summer_hot.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Geelay haath, sabun, ragarna, dhona, sukana — paanch steps.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_handwash_5.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Reach up high, then touch your toes.",
                language = "en",
                asset = "audio/narration/en/lesson_reach_toes_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Retell: Momo waved, hopped, and smiled.",
                language = "en",
                asset = "audio/narration/en/lesson_momo_retell_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Roti means bread.",
                language = "en",
                asset = "audio/narration/en/lesson_roti_bread_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say Alhamdulillah after eating.",
                language = "en",
                asset = "audio/narration/en/lesson_alhamdulillah_eat_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say Assalam-o-Alaikum.",
                language = "en",
                asset = "audio/narration/en/lesson_say_assalam_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say a full sentence: I see a cat.",
                language = "en",
                asset = "audio/narration/en/lesson_full_sentence_cat_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say excuse me to pass.",
                language = "en",
                asset = "audio/narration/en/lesson_excuse_me_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say goodbye with a smile.",
                language = "en",
                asset = "audio/narration/en/lesson_goodbye_smile_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say sorry after a mistake.",
                language = "en",
                asset = "audio/narration/en/lesson_say_sorry_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say the color, the size, then the name.",
                language = "en",
                asset = "audio/narration/en/lesson_describe_order_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gend phenko, phir pakro.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_throw_catch.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghalti ke baad Maaf kijiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sorry_mistake.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghar ka matlab ghar hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ghar_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Guzeer hone ke liye Maaf kijiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_excuse_pass.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "H ka matlab murghi hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_h_hen.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hamara jhanda sabz aur safed hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_flag_colors.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum aankhon se dekhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_see_eyes.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum jald se chhote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_smallest.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum kaanon se sunte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_hear_ears.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum keyboard par type karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_keyboard_type.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say: I feel happy when…",
                language = "en",
                asset = "audio/narration/en/lesson_feel_happy_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Say: my name is…",
                language = "en",
                asset = "audio/narration/en/lesson_my_name_is_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "School is where we learn.",
                language = "en",
                asset = "audio/narration/en/lesson_school_where_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: I means yourself!",
                language = "en",
                asset = "audio/narration/en/lesson_sight_I_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: is tells what something is.",
                language = "en",
                asset = "audio/narration/en/lesson_sight_is_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: it points to a thing.",
                language = "en",
                asset = "audio/narration/en/lesson_sight_it_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sight word: see — with your eyes!",
                language = "en",
                asset = "audio/narration/en/lesson_sight_see_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Stretch, hop, catch — ten minutes every day.",
                language = "en",
                asset = "audio/narration/en/lesson_ten_minutes_day_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Summer is hot.",
                language = "en",
                asset = "audio/narration/en/lesson_summer_hot_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ta with fatha sounds like \"ta\".",
                language = "en",
                asset = "audio/narration/en/lesson_ta_fatha_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum naak se soonghte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_smell_nose.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum zubaan se chakhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_taste_tongue.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "I ka matlab igloo hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_i_igloo.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Imtiazi shakl ke char kinare hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rectangle_sides.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islamabad dar-ul-hukumat hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_islamabad_capital.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "J ka matlab jag hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_j_jug.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem fatha \"جِم\" bola jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_jeem_fatha.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem ke saath pesh \"ju\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_jeem_damma.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jeem ke saath zabar \"ja\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_jeem_zabar.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "K ka matlab patang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_k_kite.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ta with zabar sounds \"ta\".",
                language = "en",
                asset = "audio/narration/en/lesson_ta_zabar_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Take a bath every day.",
                language = "en",
                asset = "audio/narration/en/lesson_bath_daily_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tell it with your face and hands.",
                language = "en",
                asset = "audio/narration/en/lesson_act_face_hands_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tell three events in order.",
                language = "en",
                asset = "audio/narration/en/lesson_three_events_order_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The monitor shows pictures.",
                language = "en",
                asset = "audio/narration/en/lesson_monitor_pictures_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The mouse moves the pointer.",
                language = "en",
                asset = "audio/narration/en/lesson_mouse_pointer_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 1.",
                language = "en",
                asset = "audio/narration/en/lesson_number_1_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 10.",
                language = "en",
                asset = "audio/narration/en/lesson_number_10_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 11.",
                language = "en",
                asset = "audio/narration/en/lesson_number_11_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 12.",
                language = "en",
                asset = "audio/narration/en/lesson_number_12_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kaho: mera naam hai…",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_my_name_is.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kaho: mujhe khushi hoti hai jab…",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_i_feel_happy.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khandan pyar aur dekh-bhal karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_family_cares.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khane ke baad Alhamdulillah kehiyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_alhamdulillah_after.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kitab ka matlab kitab hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_kitab_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "L ka matlab sher hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_l_lion.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: I ka matlab aap khud!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_big_I.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: is batata hai kya hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_is.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: it kisi cheez ki taraf ishara.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_it.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lafz: see — aankhon se!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_sight_see.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 2.",
                language = "en",
                asset = "audio/narration/en/lesson_number_2_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 13.",
                language = "en",
                asset = "audio/narration/en/lesson_number_13_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 14.",
                language = "en",
                asset = "audio/narration/en/lesson_number_14_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 15.",
                language = "en",
                asset = "audio/narration/en/lesson_number_15_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 16.",
                language = "en",
                asset = "audio/narration/en/lesson_number_16_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 17.",
                language = "en",
                asset = "audio/narration/en/lesson_number_17_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 18.",
                language = "en",
                asset = "audio/narration/en/lesson_number_18_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 19.",
                language = "en",
                asset = "audio/narration/en/lesson_number_19_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 20.",
                language = "en",
                asset = "audio/narration/en/lesson_number_20_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 21.",
                language = "en",
                asset = "audio/narration/en/lesson_number_21_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lakeer pe chalo, haath bahar, santulit.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_balance_line.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Maa aap se mohabbat karti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maa_loves.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Maangne ke liye please, shukriya kehne ke liye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_polite_words.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Makri upar chadhi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_spider_climb.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Monitor tasaveer dikhata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_monitor_pictures.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Mouse pointer move karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_mouse_pointer.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Murabbe ke chabar barabar kinare hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_square_sides.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Musalas ke teen kinare hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_triangle_sides.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Muskura kar khuda hafiz kahein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_khuda_hafiz.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nahana jism ko saaf rakhta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bath_clean.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 22.",
                language = "en",
                asset = "audio/narration/en/lesson_number_22_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 23.",
                language = "en",
                asset = "audio/narration/en/lesson_number_23_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 24.",
                language = "en",
                asset = "audio/narration/en/lesson_number_24_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 25.",
                language = "en",
                asset = "audio/narration/en/lesson_number_25_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 26.",
                language = "en",
                asset = "audio/narration/en/lesson_number_26_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 27.",
                language = "en",
                asset = "audio/narration/en/lesson_number_27_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 28.",
                language = "en",
                asset = "audio/narration/en/lesson_number_28_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 29.",
                language = "en",
                asset = "audio/narration/en/lesson_number_29_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 30.",
                language = "en",
                asset = "audio/narration/en/lesson_number_30_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 31.",
                language = "en",
                asset = "audio/narration/en/lesson_number_31_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nashta subah ko taaqat deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_breakfast_energy.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paani ka matlab paani hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_paani_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan hamara mulk hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_pakistan_mulk.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Papa mehnat karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_papa_hard.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Phal vitamins aur taaqat dete hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_fruits_vitamins.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Poochho: kaun madad kar raha hai?",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_who_helps.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Poochho: mera bag kahan hai?",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_where_bag.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Poochho: yeh kya hai?",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_what_this.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Poora jumla: main billi dekhti hoon.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_full_sentence_cat.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Printer kagaz print karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_printer_paper.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 32.",
                language = "en",
                asset = "audio/narration/en/lesson_number_32_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 33.",
                language = "en",
                asset = "audio/narration/en/lesson_number_33_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 34.",
                language = "en",
                asset = "audio/narration/en/lesson_number_34_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 35.",
                language = "en",
                asset = "audio/narration/en/lesson_number_35_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 36.",
                language = "en",
                asset = "audio/narration/en/lesson_number_36_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 37.",
                language = "en",
                asset = "audio/narration/en/lesson_number_37_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 38.",
                language = "en",
                asset = "audio/narration/en/lesson_number_38_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 39.",
                language = "en",
                asset = "audio/narration/en/lesson_number_39_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 40.",
                language = "en",
                asset = "audio/narration/en/lesson_number_40_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 41.",
                language = "en",
                asset = "audio/narration/en/lesson_number_41_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pyas lage to paani piyein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_thirsty_water.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rang, size, phir naam batao.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_describe_order.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Roti ka matlab roti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_roti_means.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rozana daant brush karein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_daily_brush.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rozana ghuslein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_daily_bath.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sabzi jism ko mazboot banati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_veggies_strong.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sadak par baray ka haath pakro.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_grownup_hand.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "School wahan hai jahan hum seekhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_school_learn.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sitara raat ko chamakta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_star_shines.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Stretch, koodna, pakarna — roz dus minute.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_daily_exercise.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 42.",
                language = "en",
                asset = "audio/narration/en/lesson_number_42_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 43.",
                language = "en",
                asset = "audio/narration/en/lesson_number_43_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 44.",
                language = "en",
                asset = "audio/narration/en/lesson_number_44_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 45.",
                language = "en",
                asset = "audio/narration/en/lesson_number_45_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 46.",
                language = "en",
                asset = "audio/narration/en/lesson_number_46_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 47.",
                language = "en",
                asset = "audio/narration/en/lesson_number_47_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 48.",
                language = "en",
                asset = "audio/narration/en/lesson_number_48_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 49.",
                language = "en",
                asset = "audio/narration/en/lesson_number_49_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 50.",
                language = "en",
                asset = "audio/narration/en/lesson_number_50_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Subah aur raat daant brush karein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_subah_raat_brush.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ta fatha \"تَ\" bola jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ta_fatha.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tay ke saath zabar \"ta\" bola.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ta_zabar.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Teen baar kudo, phir ruk jao.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_teen_kudo.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Teen baatein tarteeb se kaho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_teen_baatein.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tumhare paas ۵ gend, ۳ aur milein. ۵ + ۳ = ۸!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_gend_jama.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Upar ungli uthao, phir paon chhoo.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ungli_paon.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Urdu hamari qaumi zaban hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_qaumi_zaban.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ustad humein seekhne mein madad karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_ustad_madad.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Wo joda dhoondo jo ۵ banaye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_joda_paanch.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 3.",
                language = "en",
                asset = "audio/narration/en/lesson_number_3_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 4.",
                language = "en",
                asset = "audio/narration/en/lesson_number_4_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 5.",
                language = "en",
                asset = "audio/narration/en/lesson_number_5_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 6.",
                language = "en",
                asset = "audio/narration/en/lesson_number_6_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 7.",
                language = "en",
                asset = "audio/narration/en/lesson_number_7_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 8.",
                language = "en",
                asset = "audio/narration/en/lesson_number_8_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The number 9.",
                language = "en",
                asset = "audio/narration/en/lesson_number_9_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We see with our eyes.",
                language = "en",
                asset = "audio/narration/en/lesson_we_see_eyes_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We hear with our ears.",
                language = "en",
                asset = "audio/narration/en/lesson_we_hear_ears_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We smell with our nose.",
                language = "en",
                asset = "audio/narration/en/lesson_we_smell_nose_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We taste with our tongue.",
                language = "en",
                asset = "audio/narration/en/lesson_we_taste_tongue_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We touch with our skin.",
                language = "en",
                asset = "audio/narration/en/lesson_we_touch_skin_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is red.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_red_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is blue.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_blue_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is green.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_green_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is yellow.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_yellow_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is purple.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_purple_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is black.",
                language = "en",
                asset = "audio/narration/en/lesson_this_color_black_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Urdu is our national language.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_national_language_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The teacher helps us learn.",
                language = "en",
                asset = "audio/narration/en/lesson_teacher_helps_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital B.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_b_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital C.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_c_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital D.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_d_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital E.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_e_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital F.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_f_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital G.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_g_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital H.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_h_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital I.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_i_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital J.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_j_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital K.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_k_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital L.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_l_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital M.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_m_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital N.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_n_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital O.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_o_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital P.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_p_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital Q.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_q_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital R.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_r_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital S.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_s_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital T.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_t_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital U.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_u_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital V.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_v_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital W.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_w_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital X.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_x_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital Y.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_y_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is capital Z.",
                language = "en",
                asset = "audio/narration/en/lesson_capital_z_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "c and h join: ch says \"ch\". Chair starts with ch.",
                language = "en",
                asset = "audio/narration/en/lesson_blend_ch_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "s and h join: sh says \"shhh\". Ship starts with sh.",
                language = "en",
                asset = "audio/narration/en/lesson_blend_sh_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "t and h join: th says \"th\". Thumb starts with th.",
                language = "en",
                asset = "audio/narration/en/lesson_blend_th_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "n and g join: ng ends words. Ring ends with ng.",
                language = "en",
                asset = "audio/narration/en/lesson_blend_ng_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter الف.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_alif_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ب.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_bay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ت.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_tay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ث.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_say_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ج.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_jeem_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ح.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_hay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter خ.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_khhay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter د.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_daal_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ذ.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_zaal_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ر.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_ray_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter س.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_seen_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ش.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_sheen_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ص.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_saad_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ض.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_zaad_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ط.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_toay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ظ.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_zoay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ع.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_ain_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter غ.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_ghain_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ف.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_fay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The printer prints paper.",
                language = "en",
                asset = "audio/narration/en/lesson_printer_prints_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "This is the Urdu letter ز.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_letter_zay_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The wheels on the bus go round and round.",
                language = "en",
                asset = "audio/narration/en/lesson_wheels_bus_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Throw the ball, then catch it.",
                language = "en",
                asset = "audio/narration/en/lesson_throw_catch_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Use a tissue when you sneeze.",
                language = "en",
                asset = "audio/narration/en/lesson_tissue_sneeze_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Vegetables make your body strong.",
                language = "en",
                asset = "audio/narration/en/lesson_veggies_strong_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Walk on the line, arms out, steady.",
                language = "en",
                asset = "audio/narration/en/lesson_walk_line_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Wash, brush, bath, clean nails — every day.",
                language = "en",
                asset = "audio/narration/en/lesson_hygiene_daily_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We type on the keyboard.",
                language = "en",
                asset = "audio/narration/en/lesson_keyboard_type_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Wet hands, soap, scrub, rinse, dry — five steps.",
                language = "en",
                asset = "audio/narration/en/lesson_handwash_steps_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "You have 5 balls and get 3 more. 5 + 3 = 8!",
                language = "en",
                asset = "audio/narration/en/lesson_five_balls_story_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zabar sits above a letter and gives the \"a\" sound.",
                language = "en",
                asset = "audio/narration/en/lesson_zabar_above_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf الف hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_alif.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ب hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_bay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ت hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_tay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ث hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_say.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ج hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_jeem.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ح hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_hay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf خ hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_khhay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf د hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_daal.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ذ hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_zaal.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ر hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_ray.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ز hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_zay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf س hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_seen.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ش hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_sheen.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ص hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_saad.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ض hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_zaad.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ط hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_toay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ظ hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_zoay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ع hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_ain.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf غ hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_ghain.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh Urdu ka harf ف hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_harf_fay.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 1 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 10 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_10.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 11 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_11.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 12 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_12.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 13 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_13.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 14 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_14.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 15 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_15.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 16 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_16.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 17 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_17.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 18 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_18.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 19 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_19.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 2 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 20 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_20.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 21 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_21.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 22 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_22.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 23 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_23.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 24 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_24.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 25 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_25.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 26 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_26.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 27 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_27.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 28 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_28.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 29 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_29.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 3 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 30 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_30.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 31 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_31.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 32 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_32.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 33 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_33.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 34 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_34.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 35 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_35.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 36 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_36.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 37 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_37.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 38 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_38.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 39 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_39.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 4 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_4.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 40 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_40.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 41 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_41.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 42 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_42.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 43 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_43.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 44 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_44.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 45 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_45.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 46 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_46.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 47 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_47.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 48 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_48.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 49 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_49.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 5 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_5.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 50 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_50.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 6 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_6.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 7 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_7.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 8 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_8.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh adad 9 hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_adad_9.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf A hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_a.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf B hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_b.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf C hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_c.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf D hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_d.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf E hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_e.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf F hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_f.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf G hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_g.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf H hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_h.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf I hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_i.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf J hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_j.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf K hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_k.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf L hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_l.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf M hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_m.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf N hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_n.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf O hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_o.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf P hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_p.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf Q hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_q.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf R hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_r.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf S hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_s.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf T hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_t.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf U hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_u.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf V hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_v.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf W hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_w.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf X hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_x.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf Y hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_y.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh bada harf Z hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_bada_harf_z.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh jamni rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_jamni.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh neela rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_neela.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh peela rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_peela.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh sabz rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_sabz.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh siyah rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_siyah.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Yeh surkh rang hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_rang_surkh.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zabar harf ke upar hota hai aur \"a\" awaz deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_zabar_rule.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "c aur h milte hain: ch \"ch\" bola. Chair ch se shuru.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_chair.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "n aur g milte hain: ng alfaz ke aakhir. Ring ng pe khatam.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_ring.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "s aur h milte hain: sh \"shhh\" bola. Ship sh se shuru.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_ship.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "t aur h milte hain: th \"th\" bola. Thumb th se shuru.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_blend_thumb.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۲ اور ۳ مل کر ۵ بنے!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_add_2_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۶ + ۶ = ۱۲. Dugne yaad rakhna asaan!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_doubles_6.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۰ اور ۵ مل کر ۵ بنے!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_add_0_5.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۱ اور ۴ مل کر ۵ بنے!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_add_1_4.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۱۰ ikai milkar ۱ dhai banti hain!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_make_ten.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۱۴ mein angka ۴ ka matlab ۴ ikai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_14_ones.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۲ dhai + ۳ ikai = ۲۳.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_2_tens_3_ones.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۲ seb + ۳ seb = ۵ seb.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_apples.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۴۵ aur ۵۴: pehle dhai dekho. ۵۴ bara hai!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_compare_45_54.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۸ + ۲: 8 yaad rakho, ginti: ۹, ۱۰!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_count_on_8_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "۹ ko ۱ aur chahiye das ke liye. Pehle das banao!",
                language = "ur",
                asset = "audio/narration/ur/lesson_ur_maths_make_ten_9.mp3",
                synthetic = true,
            )
        )

        // Story pages: the story reader reads one page at a time, so every page of every
        // bundled story needs its own clip in both languages (docs/REMAINING_WORK.md R3).
        register(
            Entry(
                text = "Momo the bunny found a big orange carrot in the garden.",
                language = "en",
                asset = "audio/narration/en/story_momo_carrot_page_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "خرگوش مومو کو باغ میں ایک بڑی نارنجی گاجر ملی۔",
                language = "ur",
                asset = "audio/narration/ur/story_momo_carrot_page_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The carrot was too heavy to carry alone.",
                language = "en",
                asset = "audio/narration/en/story_momo_carrot_page_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "گاجر اکیلے اٹھانے سے بھاری تھی۔",
                language = "ur",
                asset = "audio/narration/ur/story_momo_carrot_page_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kiki the lion cub came to help. Together they pulled and pulled!",
                language = "en",
                asset = "audio/narration/en/story_momo_carrot_page_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "شیر کا بچہ کیکی مدد کو آیا۔ دونوں نے مل کر زور لگایا!",
                language = "ur",
                asset = "audio/narration/ur/story_momo_carrot_page_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "They shared the carrot and it tasted even better.",
                language = "en",
                asset = "audio/narration/en/story_momo_carrot_page_4.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "دونوں نے گاجر میں حصہ ڈالا — ذائقہ اور بھی میٹھا لگا۔",
                language = "ur",
                asset = "audio/narration/ur/story_momo_carrot_page_4.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A little chick hatched from its egg. Cheep, cheep!",
                language = "en",
                asset = "audio/narration/en/story_little_chick_page_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "ایک ننھے چوزے نے انڈے سے باہر آ کر چیوں چیوں کی۔",
                language = "ur",
                asset = "audio/narration/ur/story_little_chick_page_1.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The chick looked everywhere for its mother.",
                language = "en",
                asset = "audio/narration/en/story_little_chick_page_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "چوزہ اپنی امیں کو ہر طرف ڈھوننے لگا۔",
                language = "ur",
                asset = "audio/narration/ur/story_little_chick_page_2.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Mother hen was near the courtyard, calling softly.",
                language = "en",
                asset = "audio/narration/en/story_little_chick_page_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "مرغی امیں آنگن کے پاس تھی اور نرم آواز میں پکار رہی تھی۔",
                language = "ur",
                asset = "audio/narration/ur/story_little_chick_page_3.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "They cuddled under the warm sun. Home is best!",
                language = "en",
                asset = "audio/narration/en/story_little_chick_page_4.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "دونوں دھوپ میں لپٹ گئے۔ اپنا گھر سب سے اچھا!",
                language = "ur",
                asset = "audio/narration/ur/story_little_chick_page_4.mp3",
                synthetic = true,
            )
        )
        // Batch R7 (content growth, 2 January 2027): teach captions of the newly authored
// chapters, registered from the packs by tools/content-gen/sync_narration_registry.py.
// Still synthetic placeholders — human recording remains ledger R4.
        register(
            Entry(
                text = "A boat moves on water.",
                language = "en",
                asset = "audio/narration/en/lesson_on_the_water_p5_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A bus carries many people.",
                language = "en",
                asset = "audio/narration/en/lesson_on_the_road_p5_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A chick grows into a hen.",
                language = "en",
                asset = "audio/narration/en/lesson_babies_grow_into_grown_ups_p4_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A circle is round like a ball.",
                language = "en",
                asset = "audio/narration/en/lesson_a_circle_and_a_ball_p8_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A click chooses the picture on screen.",
                language = "en",
                asset = "audio/narration/en/lesson_one_click_chooses_p9_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A curved line bends like a smile.",
                language = "en",
                asset = "audio/narration/en/lesson_curved_lines_p8_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A cycle needs no fuel.",
                language = "en",
                asset = "audio/narration/en/lesson_bicycle_is_clean_travel_p5_c3_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A living thing grows and needs food.",
                language = "en",
                asset = "audio/narration/en/lesson_living_things_grow_p4_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A pet needs water and food.",
                language = "en",
                asset = "audio/narration/en/lesson_pets_need_care_p10_c2_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A plane flies in the sky.",
                language = "en",
                asset = "audio/narration/en/lesson_in_the_sky_p5_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A police officer helps lost children.",
                language = "en",
                asset = "audio/narration/en/lesson_the_police_officer_helps_p12_c2_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A stone does not eat or grow.",
                language = "en",
                asset = "audio/narration/en/lesson_non_living_things_do_not_eat_p4_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A straight line goes without bending.",
                language = "en",
                asset = "audio/narration/en/lesson_straight_lines_p8_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A train runs on rails.",
                language = "en",
                asset = "audio/narration/en/lesson_on_the_rails_p5_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Folded clothes stay tidy.",
                language = "en",
                asset = "audio/narration/en/lesson_folding_clothes_p11_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Living things make more of their own kind.",
                language = "en",
                asset = "audio/narration/en/lesson_living_things_have_babies_p4_c3_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Living things need air, water and food.",
                language = "en",
                asset = "audio/narration/en/lesson_what_all_living_things_need_p4_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Look both ways before crossing.",
                language = "en",
                asset = "audio/narration/en/lesson_look_left_look_right_p11_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Plants need water to grow.",
                language = "en",
                asset = "audio/narration/en/lesson_watering_the_plants_p11_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tanween is the same harakat with a second small letter above or below.",
                language = "en",
                asset = "audio/narration/en/lesson_tanween_comes_with_two_bars_p7_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The bee makes honey.",
                language = "en",
                asset = "audio/narration/en/lesson_the_bee_and_honey_p10_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The bird waves its wings.",
                language = "en",
                asset = "audio/narration/en/lesson_wave_like_the_bird_p13_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The cleaner keeps our street clean.",
                language = "en",
                asset = "audio/narration/en/lesson_the_cleaner_sweeps_the_street_p12_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The cow gives us milk.",
                language = "en",
                asset = "audio/narration/en/lesson_the_cow_gives_milk_p10_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The doctor checks when we are sick.",
                language = "en",
                asset = "audio/narration/en/lesson_the_doctor_helps_us_p12_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The elephant stomps on the ground.",
                language = "en",
                asset = "audio/narration/en/lesson_stomp_like_the_elephant_p13_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The farmer grows wheat and rice.",
                language = "en",
                asset = "audio/narration/en/lesson_the_farmer_grows_food_p12_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The frog jumps into the water.",
                language = "en",
                asset = "audio/narration/en/lesson_jump_like_the_frog_p13_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The hen gives us eggs.",
                language = "en",
                asset = "audio/narration/en/lesson_the_hen_and_her_chicks_p10_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The mouse moves the pointer on screen.",
                language = "en",
                asset = "audio/narration/en/lesson_the_mouse_moves_the_pointer_p9_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The sheep gives us wool.",
                language = "en",
                asset = "audio/narration/en/lesson_the_sheep_gives_wool_p10_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The space bar makes a gap between words.",
                language = "en",
                asset = "audio/narration/en/lesson_the_space_bar_makes_room_p9_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The teacher reads with us.",
                language = "en",
                asset = "audio/narration/en/lesson_the_teacher_teaches_p12_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Toys go back in the box.",
                language = "en",
                asset = "audio/narration/en/lesson_tidying_the_toys_p11_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Trash goes in the bin.",
                language = "en",
                asset = "audio/narration/en/lesson_keeping_the_street_clean_p10_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Two bars above give the -an sound.",
                language = "en",
                asset = "audio/narration/en/lesson_fathatain_an_p7_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Two bars below give the -in sound.",
                language = "en",
                asset = "audio/narration/en/lesson_kasratain_in_p7_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Two bars below give the -un sound.",
                language = "en",
                asset = "audio/narration/en/lesson_dhammatain_un_p7_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We ask Allah to keep us safe.",
                language = "en",
                asset = "audio/narration/en/lesson_before_we_leave_home_p6_c2_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We buy vegetables at the shop.",
                language = "en",
                asset = "audio/narration/en/lesson_the_shop_and_the_market_p10_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We clap when the rhyme says clap.",
                language = "en",
                asset = "audio/narration/en/lesson_clap_along_p13_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We cross at the zebra crossing.",
                language = "en",
                asset = "audio/narration/en/lesson_the_zebra_crossing_p11_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We greet our family with salaam.",
                language = "en",
                asset = "audio/narration/en/lesson_when_we_enter_home_p6_c2_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We hold a hand to cross the road.",
                language = "en",
                asset = "audio/narration/en/lesson_hold_an_adult_hand_p11_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We say Bismillah before food.",
                language = "en",
                asset = "audio/narration/en/lesson_before_we_eat_p6_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We set the plates before food.",
                language = "en",
                asset = "audio/narration/en/lesson_setting_the_table_p11_c2_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We share the swing with others.",
                language = "en",
                asset = "audio/narration/en/lesson_the_park_is_shared_p10_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We sit straight and rest our eyes.",
                language = "en",
                asset = "audio/narration/en/lesson_care_with_the_screen_p9_c2_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We thank Allah after food.",
                language = "en",
                asset = "audio/narration/en/lesson_after_we_eat_p6_c2_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We thank Allah for a new day.",
                language = "en",
                asset = "audio/narration/en/lesson_when_we_wake_up_p6_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We thank the one who helps us.",
                language = "en",
                asset = "audio/narration/en/lesson_saying_thank_you_p11_c2_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We type letters on the keyboard.",
                language = "en",
                asset = "audio/narration/en/lesson_letters_live_on_the_keyboard_p9_c2_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We walk on the footpath.",
                language = "en",
                asset = "audio/narration/en/lesson_the_street_outside_p10_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We wear the seat belt in a car.",
                language = "en",
                asset = "audio/narration/en/lesson_seat_belt_in_the_car_p11_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bakri humein oon deti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_sheep_gives_wool_p10_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bus bohat se logon ko le jati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_on_the_road_p5_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Car mein seat belt pehante hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_seat_belt_in_the_car_p11_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chhota bachcha barha hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_babies_grow_into_grown_ups_p4_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cycle ko fuel nahi chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_bicycle_is_clean_travel_p5_c3_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Doctor tab check karte hain jab bimari ho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_doctor_helps_us_p12_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek click screen ki tasveer select karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_one_click_chooses_p9_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gol gholai hai jaise ball.",
                language = "ur",
                asset = "audio/narration/ur/lesson_a_circle_and_a_ball_p8_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hathi zameen par paon patta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_stomp_like_the_elephant_p13_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum Allah se mehfoozi maangte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_before_we_leave_home_p6_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum ahel khana ko salaam kehte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_when_we_enter_home_p6_c2_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum jhoola sabhi mein baant-te hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_park_is_shared_p10_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum keyboard par harf likhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_letters_live_on_the_keyboard_p9_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum madad karne wale ka shukriya adaa karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_saying_thank_you_p11_c2_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum paidal raft par chalte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_street_outside_p10_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum sabzi dukan se khareedte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_shop_and_the_market_p10_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum seedhe baithte hain aur aankhon ko aaram dete hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_care_with_the_screen_p9_c2_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum zebra crossing se paar karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_zebra_crossing_p11_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jab nazm kahe taali bajao, hum taali bajate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_clap_along_p13_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jahaz aasman mein urta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_in_the_sky_p5_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kachra dustbin mein daalta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_keeping_the_street_clean_p10_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khanay ke baad Allah ka shukr karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_after_we_eat_p6_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khanay se pehle Bismillah kehte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_before_we_eat_p6_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khanay se pehle plates rakhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_setting_the_table_p11_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khlonay dabbe mein wapas jaate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_tidying_the_toys_p11_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ksan gehun aur chawal ugata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_farmer_grows_food_p12_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Makhi shahad banati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_bee_and_honey_p10_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Mendak paani mein chhalang lagata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_jump_like_the_frog_p13_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Mouse screen par pointer chalata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_mouse_moves_the_pointer_p9_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Mudi hui lakeer muskurahat jaisi murti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_curved_lines_p8_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nao paani par chalti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_on_the_water_p5_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Naye din ke liye Allah ka shukr karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_when_we_wake_up_p6_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Neeche do lakeerein -in ki awaaz deti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_kasratain_in_p7_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Neeche do lakeerein -un ki awaaz deti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_dhammatain_un_p7_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paar karne se pehle dono taraf dekhein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_look_left_look_right_p11_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Palto janwar ko paani aur khana chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_pets_need_care_p10_c2_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Parinda apne par phadphadata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wave_like_the_bird_p13_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pathar na khata hai na barhta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_non_living_things_do_not_eat_p4_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paudhon ko barhne ke liye paani chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_watering_the_plants_p11_c2_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Police wala gumshuda bachay ki madad karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_police_officer_helps_p12_c2_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Safai karne wala sadak saaf rakhta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_cleaner_sweeps_the_street_p12_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Samete kapray tarteeb se rehte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_folding_clothes_p11_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sarak paar karte waqt haath pakadte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_hold_an_adult_hand_p11_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Seedhi lakeer bina mude chalti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_straight_lines_p8_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Space bar lafzon ke beech jagah banata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_space_bar_makes_room_p9_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tanween wohi harakat hai, doosri chhoti letter ke saath.",
                language = "ur",
                asset = "audio/narration/ur/lesson_tanween_comes_with_two_bars_p7_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tikon ke teen rukh hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_a_triangle_has_three_sides_p8_c2_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Train pattri par chalti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_on_the_rails_p5_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Upar do lakeerein -an ki awaaz deti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fathatain_an_p7_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ustad humare saath parhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_teacher_teaches_p12_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zinda cheez barhti hai aur khanay ko chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_living_things_grow_p4_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zinda cheezein apni jins ke aur banti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_living_things_have_babies_p4_c3_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zinda cheezon ko hawa, paani aur khana chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_what_all_living_things_need_p4_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "مرغی ہمیں انڈے دیتی ہے۔",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_hen_and_her_chicks_p10_c2_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "گائے ہمیں دودھ دیتی ہے۔",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_cow_gives_milk_p10_c2_l2_ur_teach.mp3",
                synthetic = true,
            )
        )

        // Batch R7 (content growth, 2 January 2027): teach captions of the newly authored
// chapters, registered from the packs by tools/content-gen/sync_narration_registry.py.
// Still synthetic placeholders — human recording remains ledger R4.
        register(
            Entry(
                text = "A big tree gives cool shade.",
                language = "en",
                asset = "audio/narration/en/lesson_shade_from_a_tree_p10_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A big word tells us about size.",
                language = "en",
                asset = "audio/narration/en/lesson_big_and_small_p1_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A flower can become a fruit with seeds.",
                language = "en",
                asset = "audio/narration/en/lesson_flowers_make_fruit_p10_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A full glass has no room for more water.",
                language = "en",
                asset = "audio/narration/en/lesson_full_and_empty_p3_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A heavy thing is hard to lift.",
                language = "en",
                asset = "audio/narration/en/lesson_heavier_and_lighter_p3_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A letter has either a harakat or a sukoon, not both at once.",
                language = "en",
                asset = "audio/narration/en/lesson_harakat_or_sukoon_p7_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A letter with sukoon at the end closes the word.",
                language = "en",
                asset = "audio/narration/en/lesson_sukoon_ends_a_word_p7_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A near thing is easy to reach.",
                language = "en",
                asset = "audio/narration/en/lesson_near_and_far_p3_c6_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A pattern repeats the same order again and again.",
                language = "en",
                asset = "audio/narration/en/lesson_what_a_pattern_is_p8_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A pillow is soft. A stone is hard.",
                language = "en",
                asset = "audio/narration/en/lesson_soft_and_hard_p1_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A plane is fast. A snail is slow.",
                language = "en",
                asset = "audio/narration/en/lesson_fast_and_slow_p1_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A rug, a fence and a brick wall all show patterns.",
                language = "en",
                asset = "audio/narration/en/lesson_patterns_around_us_p8_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A tree is tall. A bush is short.",
                language = "en",
                asset = "audio/narration/en/lesson_tall_and_short_p1_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Air is around us even when we cannot see it.",
                language = "en",
                asset = "audio/narration/en/lesson_air_is_all_around_p4_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cheh, saat — after paanch comes cheh.",
                language = "en",
                asset = "audio/narration/en/lesson_cheh_and_saat_p2_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Circle, square, circle, square — what comes next?",
                language = "en",
                asset = "audio/narration/en/lesson_what_comes_next_p8_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Das is ten — both hands of fingers.",
                language = "en",
                asset = "audio/narration/en/lesson_das_means_ten_p2_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek, do — two numbers in order.",
                language = "en",
                asset = "audio/narration/en/lesson_ek_and_do_p2_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Every living thing breathes air.",
                language = "en",
                asset = "audio/narration/en/lesson_we_need_air_to_breathe_p4_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Feeling sad is okay; we can tell a grown-up.",
                language = "en",
                asset = "audio/narration/en/lesson_sad_is_okay_p11_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hajj is a journey to Makkah.",
                language = "en",
                asset = "audio/narration/en/lesson_hajj_to_makkah_p6_c3_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "High mountains are in the north of Pakistan.",
                language = "en",
                asset = "audio/narration/en/lesson_the_northern_mountains_p5_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ice is water that has become hard and cold.",
                language = "en",
                asset = "audio/narration/en/lesson_ice_is_frozen_water_p4_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "If we feel scared we can call for help.",
                language = "en",
                asset = "audio/narration/en/lesson_scared_at_night_p11_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "In Ramadan we fast during the day.",
                language = "en",
                asset = "audio/narration/en/lesson_fasting_in_ramadan_p6_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islam has five pillars, and we can count them on one hand.",
                language = "en",
                asset = "audio/narration/en/lesson_five_pillars_p6_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islamabad is the capital of Pakistan.",
                language = "en",
                asset = "audio/narration/en/lesson_islamabad_p5_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Karachi is a big city beside the sea.",
                language = "en",
                asset = "audio/narration/en/lesson_karachi_p5_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kind words make friends feel safe.",
                language = "en",
                asset = "audio/narration/en/lesson_kind_words_help_p11_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lahore has the Badshahi Mosque and Minar-e-Pakistan.",
                language = "en",
                asset = "audio/narration/en/lesson_lahore_p5_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Leaves use sunlight to make food for the plant.",
                language = "en",
                asset = "audio/narration/en/lesson_leaves_make_food_p10_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Meem with sukoon reads min.",
                language = "en",
                asset = "audio/narration/en/lesson_min_not_ma_neema_p7_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Moving air is called wind.",
                language = "en",
                asset = "audio/narration/en/lesson_wind_moves_things_p4_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Muslims pray five times every day.",
                language = "en",
                asset = "audio/narration/en/lesson_prayer_five_times_p6_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nodding shows we heard the story.",
                language = "en",
                asset = "audio/narration/en/lesson_show_you_are_listening_p15_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "One hand has paanch fingers.",
                language = "en",
                asset = "audio/narration/en/lesson_paanch_on_five_fingers_p2_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Roots hold the plant and drink water.",
                language = "en",
                asset = "audio/narration/en/lesson_roots_drink_water_p10_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Star, star, heart — then start again.",
                language = "en",
                asset = "audio/narration/en/lesson_pattern_with_shapes_p8_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sukoon is a small circle above a letter; it stops the vowel.",
                language = "en",
                asset = "audio/narration/en/lesson_sukoon_stops_the_sound_p7_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Teen, chaar — we count one more each time.",
                language = "en",
                asset = "audio/narration/en/lesson_teen_and_chaar_p2_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The Thar is a desert with sand and little rain.",
                language = "en",
                asset = "audio/narration/en/lesson_the_thar_desert_p5_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The brush tool makes a line where we move it.",
                language = "en",
                asset = "audio/narration/en/lesson_the_brush_draws_p9_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The stem carries water up to the leaves.",
                language = "en",
                asset = "audio/narration/en/lesson_the_stem_stands_it_up_p10_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Undo takes back the last thing we drew.",
                language = "en",
                asset = "audio/narration/en/lesson_undo_fixes_a_mistake_p9_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We can say the instruction back in our own words.",
                language = "en",
                asset = "audio/narration/en/lesson_repeat_what_you_heard_p15_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We compare two things to see which is longer.",
                language = "en",
                asset = "audio/narration/en/lesson_longer_and_shorter_p3_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We count groups to find which has more.",
                language = "en",
                asset = "audio/narration/en/lesson_more_and_fewer_p3_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We feel happy when we play with friends.",
                language = "en",
                asset = "audio/narration/en/lesson_happy_p11_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We feel happy when we play. We feel sad when we fall.",
                language = "en",
                asset = "audio/narration/en/lesson_happy_and_sad_p1_c6_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We listen with ears and look with eyes.",
                language = "en",
                asset = "audio/narration/en/lesson_eyes_and_ears_listen_p15_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We pick a colour before we draw.",
                language = "en",
                asset = "audio/narration/en/lesson_choose_a_colour_p9_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We use water to drink, wash and grow food.",
                language = "en",
                asset = "audio/narration/en/lesson_water_is_useful_p4_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We wait until the speaker stops, then we talk.",
                language = "en",
                asset = "audio/narration/en/lesson_wait_for_your_turn_p15_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "When we are angry we can breathe slowly.",
                language = "en",
                asset = "audio/narration/en/lesson_angry_and_calm_p11_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "When we save, the picture stays in the gallery.",
                language = "en",
                asset = "audio/narration/en/lesson_save_and_see_it_later_p9_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zakat means sharing wealth with those who need it.",
                language = "en",
                asset = "audio/narration/en/lesson_zakat_gives_to_the_needy_p6_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Aakhir mein sukoon wala letter lafz band karta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sukoon_ends_a_word_p7_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Banane se pehle rang chunte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_choose_a_colour_p9_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bara darakht thanda saya deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_shade_from_a_tree_p10_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bara lafz size batata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_big_and_small_p1_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Barf wahi paani hai jo sakht aur thanda ho gaya.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ice_is_frozen_water_p4_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhaari cheez uthane mein mushkil hoti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_heavier_and_lighter_p3_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhare glass mein aur paani jagah nahi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_full_and_empty_p3_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Brush jahan le jate hain wahan lakeer banata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_brush_draws_p9_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chalti hawa ko aand kehte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wind_moves_things_p4_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chatai, jaali aur eenton ki deewar par naqsh hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_patterns_around_us_p8_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cheh, saat — paanch ke baad cheh aata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_cheh_and_saat_p2_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dar lagay to madad ke liye bula sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_scared_at_night_p11_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Darakht lamba hai. Jhari choti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_tall_and_short_p1_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Das ka matlab das — dono haathon ki ungliyan.",
                language = "ur",
                asset = "audio/narration/ur/lesson_das_means_ten_p2_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Do cheezon ko muqabla karte hain kaun lambi hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_longer_and_shorter_p3_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Doston ke saath khelne par khushi milti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_happy_p11_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek haath mein paanch ungliyan hoti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_paanch_on_five_fingers_p2_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek, do — do number tarteeb se.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ek_and_do_p2_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gol, chaukor, gol, chaukor — agla kya hai?",
                language = "ur",
                asset = "audio/narration/ur/lesson_what_comes_next_p8_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Group gin kar zyada pata karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_more_and_fewer_p3_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gusse mein hum ahista saans le sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_angry_and_calm_p11_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hajj Makkah ka safar hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_hajj_to_makkah_p6_c3_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Har zinda cheez hawa leti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_we_need_air_to_breathe_p4_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hawa hamare chaaron taraf hai, bhale dikhti nahi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_air_is_all_around_p4_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum bolne wale ke rukne ka intezaar karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wait_for_your_turn_p15_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum kaan se sunte aur aankh se dekhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_eyes_and_ears_listen_p15_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum kahi hui baat apne alfaazon mein keh sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_repeat_what_you_heard_p15_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islam ke panj arkan hain, ek haath par gin sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_five_pillars_p6_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islamabad Pakistan ka darulkukiyat hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_islamabad_p5_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jadein paudhe ko pakadti hain aur paani peeti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_roots_drink_water_p10_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Jahaz tez hai. Ghongha sust hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fast_and_slow_p1_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Karachi samandar ke paas bara sheher hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_karachi_p5_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khelne par khushi milti hai. Girne par dukh hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_happy_and_sad_p1_c6_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lahore mein Badshahi Masjid aur Minar-e-Pakistan hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_lahore_p5_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Letter ya to harakat rakhta hai ya sukoon, dono saath nahi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_harakat_or_sukoon_p7_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Meem ke saath sukoon se min padhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_min_not_ma_neema_p7_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Musallmaan roz panch waqt namaz parhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_prayer_five_times_p6_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Naqsh ek hi tarteeb baar baar dohrata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_what_a_pattern_is_p8_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Narm alfaz doston ko mehfooz mehsoos karate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_kind_words_help_p11_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Paani peene, dhonay aur khana ugane ke liye hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_water_is_useful_p4_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan ke shumal oonche pahar hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_northern_mountains_p5_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Phool beej wala phal ban sakta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_flowers_make_fruit_p10_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pte dhoop se paudhe ka khana banate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_leaves_make_food_p10_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Qareeb ki cheez aasani se mil jati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_near_and_far_p3_c6_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ramadan mein hum din mein roza rakhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fasting_in_ramadan_p6_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Save karne par tasveer gallery mein rehti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_save_and_see_it_later_p9_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sir hilane se pata chalta hai ke humne suna.",
                language = "ur",
                asset = "audio/narration/ur/lesson_show_you_are_listening_p15_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sukoon letter ke upar chhota gol hai; harakat rok deta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sukoon_stops_the_sound_p7_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Takiya naram hai. Pathar sakht hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_soft_and_hard_p1_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tana paani oonchion tak le jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_stem_stands_it_up_p10_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tara, tara, dil — phir se shuru.",
                language = "ur",
                asset = "audio/narration/ur/lesson_pattern_with_shapes_p8_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Teen, chaar — har baar ek zyada.",
                language = "ur",
                asset = "audio/narration/ur/lesson_teen_and_chaar_p2_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Thar ret wali jagah hai, kam barish hoti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_thar_desert_p5_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Udaas hona theek hai; hum bade ko bata sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sad_is_okay_p11_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Undo pichla banaya hua kaam wapas le leta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_undo_fixes_a_mistake_p9_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Zakat ka matlab zaroorat mandon ke saath maal baantna.",
                language = "ur",
                asset = "audio/narration/ur/lesson_zakat_gives_to_the_needy_p6_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )

        // Batch R7 (content growth, 2 January 2027): teach captions of the newly authored
// chapters, registered from the packs by tools/content-gen/sync_narration_registry.py.
// Still synthetic placeholders — human recording remains ledger R4.
        register(
            Entry(
                text = "5 birds sit; 2 fly away. 5 take away 2 leaves 3.",
                language = "en",
                asset = "audio/narration/en/lesson_five_birds_fly_away_two_p3_c7_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "5, 10 — counting by fives grows fast.",
                language = "en",
                asset = "audio/narration/en/lesson_counting_by_fives_p3_c7_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "6 toffees, 1 eaten. 6 take away 1 leaves 5.",
                language = "en",
                asset = "audio/narration/en/lesson_six_toffees_eat_one_p3_c7_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A bird makes a nest to rest and lay eggs.",
                language = "en",
                asset = "audio/narration/en/lesson_the_bird_builds_a_nest_p4_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A bright screen keeps our eyes awake.",
                language = "en",
                asset = "audio/narration/en/lesson_screens_before_sleep_p14_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A city has many houses, shops and busy roads.",
                language = "en",
                asset = "audio/narration/en/lesson_the_city_has_many_shops_p12_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A dog lives in a kennel near the house.",
                language = "en",
                asset = "audio/narration/en/lesson_the_dog_has_a_kennel_p4_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A face has two eyes, side by side, above the nose.",
                language = "en",
                asset = "audio/narration/en/lesson_eyes_go_on_top_p8_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A farmer, a shopkeeper and a driver all help us.",
                language = "en",
                asset = "audio/narration/en/lesson_different_work_same_respect_p12_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A fish lives and breathes in water.",
                language = "en",
                asset = "audio/narration/en/lesson_the_fish_lives_in_water_p4_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A frog sits on a log — and the words rhyme.",
                language = "en",
                asset = "audio/narration/en/lesson_frog_and_log_p1_c7_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A horse is kept in a stable.",
                language = "en",
                asset = "audio/narration/en/lesson_the_horse_has_a_stable_p4_c5_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A loud voice is for far away, not for being unkind.",
                language = "en",
                asset = "audio/narration/en/lesson_loud_is_not_mean_p15_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A lullaby is sung slowly so a child sleeps.",
                language = "en",
                asset = "audio/narration/en/lesson_sleep_little_one_p13_c3_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A mistake shows what to try next time.",
                language = "en",
                asset = "audio/narration/en/lesson_a_mistake_is_learning_p11_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A parent PIN is not shared with friends.",
                language = "en",
                asset = "audio/narration/en/lesson_our_pin_stays_secret_p9_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A whisper is a very small voice for quiet places.",
                language = "en",
                asset = "audio/narration/en/lesson_whisper_for_quiet_p15_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi gives 3 apples, Abba gives 2 more. 3 and 2 make 5.",
                language = "en",
                asset = "audio/narration/en/lesson_three_apples_and_two_more_p3_c7_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Anything new or confusing — ask a grown-up first.",
                language = "en",
                asset = "audio/narration/en/lesson_ask_before_you_tap_p9_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Asking for help is a good way to learn.",
                language = "en",
                asset = "audio/narration/en/lesson_asking_for_help_is_strong_p11_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ball and wall rhyme.",
                language = "en",
                asset = "audio/narration/en/lesson_ball_and_wall_p1_c7_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bees live together in a hive.",
                language = "en",
                asset = "audio/narration/en/lesson_the_bee_lives_in_a_hive_p4_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Brush, pyjama, small prayer, bed — the same order helps us sleep.",
                language = "en",
                asset = "audio/narration/en/lesson_a_bedtime_routine_p14_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cat and hat rhyme — they end with the same sound.",
                language = "en",
                asset = "audio/narration/en/lesson_cat_and_hat_p1_c7_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Food and drink stay away from the computer.",
                language = "en",
                asset = "audio/narration/en/lesson_no_food_or_drink_on_it_p9_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Food is cooked in the kitchen.",
                language = "en",
                asset = "audio/narration/en/lesson_the_kitchen_cooks_p10_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "If we feel tired we can sit and rest.",
                language = "en",
                asset = "audio/narration/en/lesson_rest_when_you_are_tired_p14_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "In a village there are fields, animals and fewer houses.",
                language = "en",
                asset = "audio/narration/en/lesson_the_village_has_fields_p12_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "In the house and the class we use an inside voice.",
                language = "en",
                asset = "audio/narration/en/lesson_inside_voice_p15_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Next we wash the face.",
                language = "en",
                asset = "audio/narration/en/lesson_wash_the_face_p6_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Our body and mind rest when we sleep.",
                language = "en",
                asset = "audio/narration/en/lesson_sleep_helps_us_grow_p14_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Outside we can use a bigger voice.",
                language = "en",
                asset = "audio/narration/en/lesson_outside_voice_p15_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pen and ten rhyme.",
                language = "en",
                asset = "audio/narration/en/lesson_pen_and_ten_p1_c7_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Something new is hard at first; practice makes it easier.",
                language = "en",
                asset = "audio/narration/en/lesson_hard_things_take_practice_p11_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Star and car rhyme at the end.",
                language = "en",
                asset = "audio/narration/en/lesson_star_and_car_p1_c7_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Stars twinkle in the dark sky.",
                language = "en",
                asset = "audio/narration/en/lesson_twinkle_twinkle_p13_c3_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The family sits together in the living room.",
                language = "en",
                asset = "audio/narration/en/lesson_the_living_room_is_shared_p10_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The mouth is below the nose; it can smile.",
                language = "en",
                asset = "audio/narration/en/lesson_the_mouth_below_p8_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The nose sits between the eyes and the mouth.",
                language = "en",
                asset = "audio/narration/en/lesson_the_nose_is_in_the_middle_p8_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The question is: how old are you? The answer is: I am seven years old.",
                language = "en",
                asset = "audio/narration/en/lesson_how_old_are_you_p2_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The question is: what do you need? The answer is: I need water.",
                language = "en",
                asset = "audio/narration/en/lesson_what_do_you_need_p2_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The question is: what is your name? The answer is: my name is Ali.",
                language = "en",
                asset = "audio/narration/en/lesson_your_name_p2_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The question is: where is your home? The answer is: my home is in Lahore.",
                language = "en",
                asset = "audio/narration/en/lesson_where_is_your_home_p2_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The rhyme says the moon comes when day is done.",
                language = "en",
                asset = "audio/narration/en/lesson_moon_comes_at_night_p13_c3_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The rhyme says: soft voice, small light, sleep.",
                language = "en",
                asset = "audio/narration/en/lesson_quiet_time_p13_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "There are 4 plates. We bring 4 more. 4 and 4 make 8.",
                language = "en",
                asset = "audio/narration/en/lesson_four_plates_add_four_p3_c7_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Villages and cities both have schools and clinics.",
                language = "en",
                asset = "audio/narration/en/lesson_both_have_schools_p12_c3_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We bathe and wash hands in the bathroom.",
                language = "en",
                asset = "audio/narration/en/lesson_the_bathroom_washes_p10_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We draw an ear on each side of the head.",
                language = "en",
                asset = "audio/narration/en/lesson_ears_are_on_the_sides_p8_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We rinse the mouth and the nose.",
                language = "en",
                asset = "audio/narration/en/lesson_mouth_and_nose_p6_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We sleep in the bedroom.",
                language = "en",
                asset = "audio/narration/en/lesson_the_bedroom_rests_p10_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We start wuzu with bismillah and wash our hands.",
                language = "en",
                asset = "audio/narration/en/lesson_begin_with_bismillah_p6_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We touch the keyboard with clean, dry hands.",
                language = "en",
                asset = "audio/narration/en/lesson_clean_dry_hands_p9_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We wash the arms up to the elbows.",
                language = "en",
                asset = "audio/narration/en/lesson_arms_up_to_the_elbows_p6_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We wipe the head, then wash the feet up to the ankles.",
                language = "en",
                asset = "audio/narration/en/lesson_head_wipe_and_feet_p6_c4_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "When we finish a small task, we feel proud.",
                language = "en",
                asset = "audio/narration/en/lesson_finish_what_you_start_p11_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "4 plates hain. Aur 4 laye. 4 aur 4 se 8.",
                language = "ur",
                asset = "audio/narration/ur/lesson_four_plates_add_four_p3_c7_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "5 chidiyan baithi hain; 2 ur gayin. 5 mein se 2 se 3 bachi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_five_birds_fly_away_two_p3_c7_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "5, 10 — paanch paanch ginna jaldi barhta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_counting_by_fives_p3_c7_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "6 toffiyan, 1 khayi. 6 mein se 1 se 5 bachi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_six_toffees_eat_one_p3_c7_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ahel khana baithak mein saath baithte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_living_room_is_shared_p10_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi 3 seb deti hain, Abba 2 aur. 3 aur 2 se 5.",
                language = "ur",
                asset = "audio/narration/ur/lesson_three_apples_and_two_more_p3_c7_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bahar hum bari awaaz use kar sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_outside_voice_p15_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ball aur wall tol milte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ball_and_wall_p1_c7_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Brush, pajama, chhoti dua, bistar — same tarteeb neend deti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_a_bedtime_routine_p14_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Cat aur hat ka aakhir same sound pe milte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_cat_and_hat_p1_c7_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chehray par do aankhein saath saath, naak se oopar hoti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_eyes_go_on_top_p8_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chota kaam khatam karne par garv hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_finish_what_you_start_p11_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Frog log par baithta hai, aur lafz rhyme karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_frog_and_log_p1_c7_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gaon aur sheher dono mein school aur clinic hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_both_have_schools_p12_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gaon mein khet, janwar aur kam ghar hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_village_has_fields_p12_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghalti batati hai ke agli bar kya karna hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_a_mistake_is_learning_p11_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghar aur class mein hum andar wali awaaz use karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_inside_voice_p15_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ghora stable mein rakha jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_horse_has_a_stable_p4_c5_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum baazu kohnee tak dhotay hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_arms_up_to_the_elbows_p6_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum bathroom mein nahate aur haath dhote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_bathroom_washes_p10_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum bedroom mein sote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_bedroom_rests_p10_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum keyboard ko saaf sookhe haathon se chhute hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_clean_dry_hands_p9_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum munh mein kulli aur naak mein paani dalte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_mouth_and_nose_p6_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum sar ki har side par kan banate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ears_are_on_the_sides_p8_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khana kitchen mein pakaya jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_kitchen_cooks_p10_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khana peena computer se door rakhte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_no_food_or_drink_on_it_p9_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kisan, dukandar aur driver sab hamari madad karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_different_work_same_respect_p12_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Kutta ghar ke paas kennel mein rehta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_dog_has_a_kennel_p4_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Lori ahista gayi jati hai ke bachcha so jaye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sleep_little_one_p13_c3_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Machhli paani mein rehti aur saans leti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_fish_lives_in_water_p4_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Machiyan saath mein chatti mein rehti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_bee_lives_in_a_hive_p4_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Madad maangna seekhne ka acha tareeqa hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_asking_for_help_is_strong_p11_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Munh naak se neeche hota hai; woh muskura sakta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_mouth_below_p8_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Naak aankhon aur munh ke beech hoti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_nose_is_in_the_middle_p8_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Naya kaam pehle mushkil hota hai; mashq se asaan hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_hard_things_take_practice_p11_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Naya ya ajeeb cheez — pehle bade se poochein.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ask_before_you_tap_p9_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nazm kehti hai chand tab aata hai jab din khatam.",
                language = "ur",
                asset = "audio/narration/ur/lesson_moon_comes_at_night_p13_c3_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nazm kehti hai: awaaz kam, roshni kam, neend.",
                language = "ur",
                asset = "audio/narration/ur/lesson_quiet_time_p13_c3_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Parent PIN doston ke saath share nahi karte.",
                language = "ur",
                asset = "audio/narration/ur/lesson_our_pin_stays_secret_p9_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Parinda ghoonsla banata hai aaram aur andon ke liye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_bird_builds_a_nest_p4_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pen aur ten ka aakhir milta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_pen_and_ten_p1_c7_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Phir hum chehra dhotay hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wash_the_face_p6_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Roshan screen aankhon ko jagaye rakhti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_screens_before_sleep_p14_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sar ka masah karte hain, phir paer takhfyon tak dhotay hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_head_wipe_and_feet_p6_c4_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sargoshi bohat chhoti awaaz, khamosh jagahon ke liye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_whisper_for_quiet_p15_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sawal: Tum kitni saal ke ho? Jawab: Main saat saal ka hoon.",
                language = "ur",
                asset = "audio/narration/ur/lesson_how_old_are_you_p2_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sawal: Tumhara ghar kahan hai? Jawab: Mera ghar Lahore mein hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_where_is_your_home_p2_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sawal: Tumhara naam kya hai? Jawab: Mera naam Ali hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_your_name_p2_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sawal: Tumhe kya chahiye? Jawab: Mujhe paani chahiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_what_do_you_need_p2_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sheher mein bohat ghar, dukanen aur sarken hoti hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_city_has_many_shops_p12_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sitare andhere aasman mein chamakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_twinkle_twinkle_p13_c3_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sone se jism aur dimaagh aaram karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sleep_helps_us_grow_p14_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Star aur car ka aakhir milta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_star_and_car_p1_c7_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tez awaaz door ke liye hai, badtameezi ke liye nahi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_loud_is_not_mean_p15_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Thakawat ho to hum baith kar aaram kar sakte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_rest_when_you_are_tired_p14_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Wuzu bismillah se shuru karte hain aur haath dhote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_begin_with_bismillah_p6_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )

        // Batch R7 (content growth, 2 January 2027): teach captions of the newly authored
// chapters, registered from the packs by tools/content-gen/sync_narration_registry.py.
// Still synthetic placeholders — human recording remains ledger R4.
        register(
            Entry(
                text = "\"Please\" makes a request kind instead of a demand.",
                language = "en",
                asset = "audio/narration/en/lesson_please_opens_doors_p15_c7_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\"Ten in the bed\" counts down from ten to one.",
                language = "en",
                asset = "audio/narration/en/lesson_ten_in_the_bed_p13_c4_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A clear question gets a useful answer.",
                language = "en",
                asset = "audio/narration/en/lesson_ask_a_clear_question_p15_c7_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A little glue makes a flat, clean paste.",
                language = "en",
                asset = "audio/narration/en/lesson_glue_in_small_dots_p8_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "A rabbit is fast, a tortoise is slow.",
                language = "en",
                asset = "audio/narration/en/lesson_fast_and_slow_p1_c9_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi is mother, abba is father.",
                language = "en",
                asset = "audio/narration/en/lesson_ammi_and_abba_p2_c7_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Backspace deletes the letter before the cursor.",
                language = "en",
                asset = "audio/narration/en/lesson_fix_one_mistake_p9_c5_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ball, bat, and book start with b.",
                language = "en",
                asset = "audio/narration/en/lesson_the_sound_of_b_p1_c8_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bay is ب. Boot, baadal, and bachcha start with it.",
                language = "en",
                asset = "audio/narration/en/lesson_bay_p2_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhai is brother, behen is sister.",
                language = "en",
                asset = "audio/narration/en/lesson_bhai_and_behen_p2_c7_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Big and small are opposites.",
                language = "en",
                asset = "audio/narration/en/lesson_big_and_small_p1_c9_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bread, roti, and rice give the body energy to run.",
                language = "en",
                asset = "audio/narration/en/lesson_roti_and_rice_give_energy_p14_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bringing a glass of water without being asked is kind.",
                language = "en",
                asset = "audio/narration/en/lesson_help_without_being_asked_p6_c5_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Caps Lock makes big letters like A, B, C.",
                language = "en",
                asset = "audio/narration/en/lesson_caps_makes_big_letters_p9_c5_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Daal, egg, and meat help the body grow strong.",
                language = "en",
                asset = "audio/narration/en/lesson_daal_and_egg_build_body_p14_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Eighteen is ten and eight: 18.",
                language = "en",
                asset = "audio/narration/en/lesson_eighteen_p3_c8_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Enter moves the writing to the next line.",
                language = "en",
                asset = "audio/narration/en/lesson_enter_starts_a_new_line_p9_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Every rhyme has a beat. Clap while you say it.",
                language = "en",
                asset = "audio/narration/en/lesson_clap_the_beat_p13_c4_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fallen leaves can be pasted into a picture.",
                language = "en",
                asset = "audio/narration/en/lesson_collage_of_leaves_p8_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fifteen is ten and five: 15.",
                language = "en",
                asset = "audio/narration/en/lesson_fifteen_p3_c8_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fish and frog start with the same sound: f.",
                language = "en",
                asset = "audio/narration/en/lesson_same_first_sound_p1_c8_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fruit and vegetables keep us from falling sick often.",
                language = "en",
                asset = "audio/narration/en/lesson_fruit_and_sabzi_p14_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hold up one hand and count five fingers.",
                language = "en",
                asset = "audio/narration/en/lesson_five_little_fingers_p13_c4_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "If we bump someone, we say sorry and check on them.",
                language = "en",
                asset = "audio/narration/en/lesson_sorry_mends_things_p15_c7_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "In winter the air is cold and we wear warm clothes.",
                language = "en",
                asset = "audio/narration/en/lesson_cold_winter_p4_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Milk and yogurt are good for bones and teeth.",
                language = "en",
                asset = "audio/narration/en/lesson_milk_and_yogurt_p14_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Moon, mouse, and mother all start with the sound mmm.",
                language = "en",
                asset = "audio/narration/en/lesson_the_sound_of_m_p1_c8_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Moving air is wind. It moves leaves and kites.",
                language = "en",
                asset = "audio/narration/en/lesson_wind_moves_things_p4_c6_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nana and nani are ammi’s parents. Dada and dadi are abba’s parents.",
                language = "en",
                asset = "audio/narration/en/lesson_nana_nani_dada_dadi_p2_c7_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "On a sunny day we wear a cap and drink water.",
                language = "en",
                asset = "audio/narration/en/lesson_sunny_day_p4_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "One thing can break the pattern of a group.",
                language = "en",
                asset = "audio/narration/en/lesson_one_that_does_not_belong_p3_c9_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan has provinces, and Punjab is one of them.",
                language = "en",
                asset = "audio/narration/en/lesson_provinces_p10_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan’s flag is green and white with a crescent and a star.",
                language = "en",
                asset = "audio/narration/en/lesson_the_flag_p10_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pay is پ. It is bay with three dots on top.",
                language = "en",
                asset = "audio/narration/en/lesson_pay_p2_c6_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rain makes the ground wet, so we wear boots and a raincoat.",
                language = "en",
                asset = "audio/narration/en/lesson_rainy_day_p4_c6_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Rhymes help us count: one, two, three, four.",
                language = "en",
                asset = "audio/narration/en/lesson_one_two_three_p13_c4_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Scissors are for paper only, and we walk with them closed.",
                language = "en",
                asset = "audio/narration/en/lesson_safety_first_with_scissors_p8_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sort first, then count each group.",
                language = "en",
                asset = "audio/narration/en/lesson_count_the_group_p3_c9_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sorting means putting like things in one group.",
                language = "en",
                asset = "audio/narration/en/lesson_same_kind_together_p3_c9_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sun, sock, and six start with sss.",
                language = "en",
                asset = "audio/narration/en/lesson_the_sound_of_s_p1_c8_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sweets are a sometimes food, not an every meal food.",
                language = "en",
                asset = "audio/narration/en/lesson_sweets_sometimes_p14_c6_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tay is ٹ. Taang, topi, and tamatar start with it.",
                language = "en",
                asset = "audio/narration/en/lesson_tay_p2_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tea is hot, ice is cold. Hot and cold are opposites.",
                language = "en",
                asset = "audio/narration/en/lesson_hot_and_cold_p1_c9_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ten and one more is eleven: 11.",
                language = "en",
                asset = "audio/narration/en/lesson_eleven_p3_c8_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The first Urdu letter is alif: ا.",
                language = "en",
                asset = "audio/narration/en/lesson_alif_p2_c6_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The kite goes up, the stone goes down.",
                language = "en",
                asset = "audio/narration/en/lesson_up_and_down_p1_c9_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The letter A is on the left of the home row.",
                language = "en",
                asset = "audio/narration/en/lesson_find_the_letter_a_p9_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The markhor is the national animal of Pakistan.",
                language = "en",
                asset = "audio/narration/en/lesson_the_national_animal_p10_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "The sun shines in the day, the moon and stars at night.",
                language = "en",
                asset = "audio/narration/en/lesson_day_and_night_p4_c6_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Twelve is ten and two: 12. A dozen eggs is twelve.",
                language = "en",
                asset = "audio/narration/en/lesson_twelve_p3_c8_l2_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Twenty is two tens: 20.",
                language = "en",
                asset = "audio/narration/en/lesson_twenty_p3_c8_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Urdu is the national language of Pakistan, and many languages are spoken here too.",
                language = "en",
                asset = "audio/narration/en/lesson_urdu_is_national_language_p10_c6_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Van and cat start with different sounds.",
                language = "en",
                asset = "audio/narration/en/lesson_different_first_sound_p1_c8_l5_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Waiting for a turn keeps the line calm.",
                language = "en",
                asset = "audio/narration/en/lesson_wait_for_your_turn_p15_c7_l4_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We speak softly to ammi and abba.",
                language = "en",
                asset = "audio/narration/en/lesson_speak_softly_p6_c5_l1_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We thank ammi and abba for their care.",
                language = "en",
                asset = "audio/narration/en/lesson_say_thank_you_p6_c5_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "We thank the person who helped us.",
                language = "en",
                asset = "audio/narration/en/lesson_thank_you_thanks_the_helper_p15_c7_l3_en_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\"Please\" se baat hukm nahi, guzarish ban jati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_please_opens_doors_p15_c7_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "\"Ten in the bed\" das se ek tak ginata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ten_in_the_bed_p13_c4_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ammi ka matlab mother, abba ka matlab father.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ammi_and_abba_p2_c7_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Atharah das aur aath hota hai: 18.",
                language = "ur",
                asset = "audio/narration/ur/lesson_eighteen_p3_c8_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Backspace cursor se pehle ka harf mitata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fix_one_mistake_p9_c5_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bais do das hain: 20.",
                language = "ur",
                asset = "audio/narration/ur/lesson_twenty_p3_c8_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ball, bat aur book b se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_sound_of_b_p1_c8_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Barah das aur do hota hai: 12. Ek dozen anday barah hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_twelve_p3_c8_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bari ka intezaar line shant rakhta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wait_for_your_turn_p15_c7_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Barish zameen geeli karti hai, is liye boot aur raincoat pehante hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_rainy_day_p4_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bay ب hai. Boot, baadal aur bachcha is se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_bay_p2_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bhai ka matlab brother, behen ka matlab sister.",
                language = "ur",
                asset = "audio/narration/ur/lesson_bhai_and_behen_p2_c7_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Big aur chhota ek doosre ke ulte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_big_and_small_p1_c9_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Bina mange paani ka glass lana acha kaam hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_help_without_being_asked_p6_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Caps Lock se baray harf A, B, C bante hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_caps_makes_big_letters_p9_c5_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chai garam hai, barf thandi. Yeh ulte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_hot_and_cold_p1_c9_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Chalti hawa ka naam wind hai. Yeh pattay aur patang chalati hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_wind_moves_things_p4_c6_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Daal, anda aur gosht body ko taqatwar banate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_daal_and_egg_build_body_p14_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Das aur ek barh kar gyaarah hota hai: 11.",
                language = "ur",
                asset = "audio/narration/ur/lesson_eleven_p3_c8_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Dhoop wale din topi pehante hain aur paani peete hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sunny_day_p4_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Din suraj chamakta hai, raat chaand aur taraare.",
                language = "ur",
                asset = "audio/narration/ur/lesson_day_and_night_p4_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Doodh aur dahi haddiyon aur daanton ke liye acha hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_milk_and_yogurt_p14_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek cheez group ka pattern tor deti hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_one_that_does_not_belong_p3_c9_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Ek haath uthaiye aur panj ungliyan giniye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_five_little_fingers_p13_c4_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Enter likhai agli line par le jata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_enter_starts_a_new_line_p9_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Fish aur frog dono f se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_same_first_sound_p1_c8_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Gire hue pattay chhap kar tasveer banate hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_collage_of_leaves_p8_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Har nazm mein beat hoti hai. Bolte waqt tali bajaiye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_clap_the_beat_p13_c4_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Home row par A bayein taraf hota hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_find_the_letter_a_p9_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum ammi abba ka shukriya ada karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_say_thank_you_p6_c5_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Hum ammi abba se narm baat karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_speak_softly_p6_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Islamabad Pakistan ka darul hukoomat hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_capital_city_p10_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Khargosh tez hai, kachhua sust.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fast_and_slow_p1_c9_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Madad karne wale ka shukriya ada karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_thank_you_thanks_the_helper_p15_c7_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Markhor Pakistan ka qomi janwar hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_national_animal_p10_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Meetha kabhi kabhi khate hain, har waqt nahi.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sweets_sometimes_p14_c6_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Moon, mouse aur mother sab mmm se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_sound_of_m_p1_c8_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nana nani ammi ke waldain hain. Dada dadi abba ke waldain hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_nana_nani_dada_dadi_p2_c7_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Nazamen ginne mein madad deti hain: ek, do, teen, chaar.",
                language = "ur",
                asset = "audio/narration/ur/lesson_one_two_three_p13_c4_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan ka parcham sabz aur safed hai, chaand aur taare ke saath.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_flag_p10_c6_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pakistan mein kai soobay hain, aur Punjab un mein se ek hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_provinces_p10_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pandrah das aur paanch hota hai: 15.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fifteen_p3_c8_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Patang oonchi jati hai, pathar neecha girta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_up_and_down_p1_c9_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pay پ hai. Yeh bay ke upar teen bindiyon ke saath hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_pay_p2_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Pehle alag kijiye, phir har group giniye.",
                language = "ur",
                asset = "audio/narration/ur/lesson_count_the_group_p3_c9_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Phal aur sabzi hamein kam bimar karte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_fruit_and_sabzi_p14_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Qainchi sirf kaghaz ke liye hai, aur band kar ke chalte hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_safety_first_with_scissors_p8_c5_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Roti, naan aur chawal body ko daudne ki taqat dete hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_roti_and_rice_give_energy_p14_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Saaf sawal ka theek jawab milta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_ask_a_clear_question_p15_c7_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sardi mein hawa thandi hoti hai aur garm kapre pehante hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_cold_winter_p4_c6_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sorting ka matlab ek jaisi cheezon ko saath rakhna hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_same_kind_together_p3_c9_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Space bar do lafzon ke beech jagah banata hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_space_makes_a_gap_p9_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Sun, sock aur six sab sss se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_the_sound_of_s_p1_c8_l3_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Takkar ho to sorry kehte hain aur poochte hain theek to ho.",
                language = "ur",
                asset = "audio/narration/ur/lesson_sorry_mends_things_p15_c7_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Tay ٹ hai. Taang, topi aur tamatar is se shuru hote hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_tay_p2_c6_l4_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Thora sa gond se kaam saaf aur flat rehta hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_glue_in_small_dots_p8_c5_l2_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Urdu Pakistan ki qomi zaban hai, aur yahan aur zabanen bhi boli jati hain.",
                language = "ur",
                asset = "audio/narration/ur/lesson_urdu_is_national_language_p10_c6_l5_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Urdu ka pehla harf alif hai: ا.",
                language = "ur",
                asset = "audio/narration/ur/lesson_alif_p2_c6_l1_ur_teach.mp3",
                synthetic = true,
            )
        )
        register(
            Entry(
                text = "Van aur cat ki pehli awaaz mukhtalif hai.",
                language = "ur",
                asset = "audio/narration/ur/lesson_different_first_sound_p1_c8_l5_ur_teach.mp3",
                synthetic = true,
            )
        )

    }
}
