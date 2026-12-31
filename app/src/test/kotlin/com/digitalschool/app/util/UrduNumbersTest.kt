package com.digitalschool.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class UrduNumbersTest {

    @Test
    fun `urdu numerals map correctly`() {
        assertEquals("۵", localizeNumber(5, "ur"))
        assertEquals("۱۲", localizeNumber(12, "ur"))
        assertEquals("۰", localizeNumber(0, "ur"))
    }

    @Test
    fun `english numerals unchanged`() {
        assertEquals("12", localizeNumber(12, "en"))
        assertEquals("0", localizeNumber(0, "en"))
    }

    @Test
    fun `negative keeps sign and maps digits`() {
        assertEquals("-۳", localizeNumber(-3, "ur"))
        assertEquals("-3", localizeNumber(-3, "en"))
    }
}
