package com.digitalschool.app.util

private val URDU_DIGITS = mapOf(
    '0' to '۰', '1' to '۱', '2' to '۲', '3' to '۳', '4' to '۴',
    '5' to '۵', '6' to '۶', '7' to '۷', '8' to '۸', '9' to '۹',
)

/**
 * Interface numerals follow the interface language: Urdu UI shows Urdu-Indic digits.
 * Deterministic and pure so the JVM tests cover it.
 */
fun localizeNumber(value: Int, languageCode: String): String {
    val plain = value.toString()
    if (languageCode != "ur") return plain
    return plain.map { URDU_DIGITS[it] ?: it }.joinToString(separator = "")
}
