package com.digitalschool.app.model

/** Reading practice words: simple, reviewed, bilingual. The word-match engine consumes these. */
object WordCatalog {
    data class WordItem(val id: String, val en: String, val ur: String)

    val words: List<WordItem> = listOf(
        WordItem("fish", "fish", "مچھلی"),
        WordItem("moon", "moon", "چاند"),
        WordItem("book", "book", "کتاب"),
        WordItem("apple", "apple", "سیب"),
        WordItem("sun", "sun", "سورج"),
        WordItem("star", "star", "تارا"),
        WordItem("duck", "duck", "بطخ"),
        WordItem("milk", "milk", "دودھ"),
    )

    fun display(word: WordItem, languageCode: String): String = if (languageCode == "ur") word.ur else word.en
}

/**
 * Trace guides as normalized polylines (0..1). Original approximations drawn for Digital
 * School; the scorer treats them as the dotted path the child follows.
 */
object TraceGlyphs {
    data class TraceGlyph(
        val id: String,
        val label: LessonText,
        val strokes: List<List<Pair<Float, Float>>>,
    )

    private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float, samples: Int = 12): List<Pair<Float, Float>> =
        (0 until samples).map { i ->
            val angle = Math.PI * 2 * i / samples
            Pair(cx + (rx * Math.cos(angle)).toFloat(), cy + (ry * Math.sin(angle)).toFloat())
        }

    val latin: List<TraceGlyph> = listOf(
        TraceGlyph(
            "A",
            LessonText(en = "The letter A", ur = "حرف A"),
            listOf(
                listOf(Pair(0.5f, 0.12f), Pair(0.16f, 0.9f)),
                listOf(Pair(0.5f, 0.12f), Pair(0.84f, 0.9f)),
                listOf(Pair(0.28f, 0.58f), Pair(0.72f, 0.58f)),
            ),
        ),
        TraceGlyph(
            "O",
            LessonText(en = "The letter O", ur = "حرف O"),
            listOf(ellipse(0.5f, 0.5f, 0.3f, 0.38f)),
        ),
    )

    val urdu: List<TraceGlyph> = listOf(
        TraceGlyph(
            "meem",
            LessonText(en = "The letter Meem", ur = "حرف ”م“"),
            listOf(
                ellipse(0.42f, 0.35f, 0.14f, 0.14f, samples = 10),
                listOf(Pair(0.56f, 0.35f), Pair(0.72f, 0.6f), Pair(0.62f, 0.9f)),
            ),
        ),
        TraceGlyph(
            "alif",
            LessonText(en = "The letter Alif", ur = "حرف ”ا“"),
            listOf(listOf(Pair(0.5f, 0.15f), Pair(0.5f, 0.88f))),
        ),
    )

    fun forLanguage(languageCode: String): List<TraceGlyph> = if (languageCode == "ur") urdu else latin
}
