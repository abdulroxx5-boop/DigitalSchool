package com.digitalschool.app.model

import com.digitalschool.app.R

/**
 * The four letter buddies — the locked cast of `docs/design/universe/05_CHARACTER_SYSTEM.md` §1/§7.
 *
 * Their appearance is locked by the approved clay art (`res/drawable-nodpi/char_*.png`, asset
 * ledger DS-C002–005): a round clay body, big dark eyes, blush cheeks and one signature topper
 * each. This file is the *identity*, not the pixels: which buddy belongs to which world, what
 * its job is, and which palette it must always be drawn with.
 *
 * Hard rules, restated here so the tests can enforce them:
 *  - **Instruments, not residents.** Abc lives in the English chamber; Alif, Bey and Jeem live in
 *    the Qaida hall. No buddy ever appears in another world.
 *  - **Clothing and colours never change** — no colour swaps, no new outfits.
 *  - **Buddies never speak.** They pose; the teacher narration carries every sound.
 *  - The child's own avatar stays a letter buddy ([com.digitalschool.app.ui.components.characterArtRes]),
 *    so a buddy is never presented as a guide.
 */
enum class LetterBuddy(
    /** Stable id, also used in test tags and asset names. */
    val id: String,
    /** Localized name (`char_name_*`, EN + UR). */
    val nameRes: Int,
    /** Localized one-line job description (`buddy_role_*`, EN + UR). */
    val roleRes: Int,
    /** ARGB palette — plain Ints so this layer stays free of Compose types. */
    val bodyTopArgb: Int,
    val bodyBottomArgb: Int,
    val accentArgb: Int,
    /** The glyph the buddy holds at its plate: a Latin letter or the Qaida letter it names. */
    val glyph: String,
) {
    ABC(
        id = "abc",
        nameRes = R.string.char_name_abc,
        roleRes = R.string.buddy_role_abc,
        bodyTopArgb = 0xFF5A9BEE.toInt(),
        bodyBottomArgb = 0xFF3B7ED8.toInt(),
        accentArgb = 0xFF3B7ED8.toInt(),
        glyph = "A",
    ),
    ALIF(
        id = "alif",
        nameRes = R.string.char_name_alif,
        roleRes = R.string.buddy_role_alif,
        bodyTopArgb = 0xFFFFC93C.toInt(),
        bodyBottomArgb = 0xFFF0A824.toInt(),
        accentArgb = 0xFFE14B3B.toInt(),
        glyph = "\u0627",
    ),
    BEY(
        id = "bey",
        nameRes = R.string.char_name_bey,
        roleRes = R.string.buddy_role_bey,
        bodyTopArgb = 0xFFF2766A.toInt(),
        bodyBottomArgb = 0xFFDD5347.toInt(),
        accentArgb = 0xFFDD5347.toInt(),
        glyph = "\u0628",
    ),
    JEEM(
        id = "jeem",
        nameRes = R.string.char_name_jeem,
        roleRes = R.string.buddy_role_jeem,
        bodyTopArgb = 0xFF57DAA8.toInt(),
        bodyBottomArgb = 0xFF2FB183.toInt(),
        accentArgb = 0xFF4E9E63.toInt(),
        glyph = "\u062c",
    ),
}

/**
 * The five poses a letter buddy may show (`05_CHARACTER_SYSTEM.md` §7). Deliberately *not* the
 * guides' twelve-clip library: a buddy has no talk/listen cycle because a buddy never speaks.
 */
enum class BuddyPose { IDLE, WAVE, POINT, CHEER, THINK }

/** Which buddy stands in which world, and at which letter plate. */
object LetterBuddies {

    /** World tokens (`subjectToken` of the pack id) that a buddy may appear in. */
    const val ENGLISH_WORLD: String = "english"
    val QAIDA_WORLDS: Set<String> = setOf("qaida", "qada")

    /** The Qaida hall's three buddies, in plate order. */
    val qaidaBuddies: List<LetterBuddy> = listOf(LetterBuddy.ALIF, LetterBuddy.BEY, LetterBuddy.JEEM)

    /** English chamber's single buddy. */
    val englishBuddy: LetterBuddy = LetterBuddy.ABC

    /** World token of a pack subject id (`subject-english-p1` → `english`). */
    fun worldToken(subjectId: String): String =
        subjectId.removePrefix("subject-").replace(Regex("-p\\d+$"), "")

    /**
     * Every buddy that belongs on this subject's screens — empty for all other worlds, because a
     * buddy is an instrument of the English and Qaida chambers only.
     */
    fun buddiesForSubject(subjectId: String): List<LetterBuddy> = when (worldToken(subjectId)) {
        ENGLISH_WORLD -> listOf(englishBuddy)
        in QAIDA_WORLDS -> qaidaBuddies
        else -> emptyList()
    }

    /** True when this world may show a buddy at all. */
    fun hasBuddy(subjectId: String): Boolean = buddiesForSubject(subjectId).isNotEmpty()

    /**
     * The one buddy standing at this lesson's plate.
     *
     * English always gets Abc. In the Qaida hall the buddy follows the letter the lesson title
     * names (Alif, Ba → Bey, Jeem); any other letter is shared out deterministically across the
     * three buddies by lesson id, so the same lesson always shows the same buddy and no buddy is
     * ever invented.
     */
    fun buddyForLesson(subjectId: String, lessonId: String, lessonTitleEn: String = ""): LetterBuddy? {
        val plates = buddiesForSubject(subjectId)
        if (plates.isEmpty()) return null
        if (worldToken(subjectId) != ENGLISH_WORLD) {
            plateForTitle(lessonTitleEn)?.let { return it }
            val turn = (lessonId.hashCode() and Int.MAX_VALUE) % plates.size
            return plates[turn]
        }
        return plates.first()
    }

    /**
     * The buddy whose own letter the lesson names, or null when it names none of them.
     *
     * Word boundaries matter: the Qaida hall has a *Ba* plate, and a caption about "abba"
     * (father) must not claim it. Only the three buddy-named letters resolve a plate.
     */
    fun plateForTitle(lessonTitleEn: String): LetterBuddy? {
        val lowered = lessonTitleEn.lowercase()
        Regex("""\balif\b""").find(lowered)?.let { return LetterBuddy.ALIF }
        Regex("""\bba\b""").find(lowered)?.let { return LetterBuddy.BEY }
        Regex("""\bjeem\b""").find(lowered)?.let { return LetterBuddy.JEEM }
        return null
    }
}
