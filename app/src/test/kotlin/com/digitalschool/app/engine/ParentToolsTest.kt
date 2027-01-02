package com.digitalschool.app.engine

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CertificatesTest {

    private val today: LocalDate = LocalDate.of(2027, 1, 1)

    private fun record(lessonId: String, on: LocalDate, attempts: Int = 3, steps: Int = 3) =
        CompletionRecord(lessonId, on, attempts, 0, steps)

    @Test
    fun `empty history earns nothing`() {
        val results = Certificates.evaluate(emptyList(), today, emptyMap(), emptyMap(), emptyMap())
        assertEquals(4, results.size)
        results.forEach { assertNull(it.earnedOn) }
    }

    @Test
    fun `first steps is dated by the earliest completion`() {
        val history = listOf(
            record("l1", today.minusDays(9)),
            record("l2", today.minusDays(2)),
        )
        val result = Certificates.evaluate(history, today, emptyMap(), emptyMap(), emptyMap()).first { it.certificateId == Certificates.FIRST_STEPS }
        assertEquals(today.minusDays(9), result.earnedOn)
    }

    @Test
    fun `ten lessons needs exactly ten completions`() {
        // nine on today-30..today-22; the tenth chronologically is today-1
        val nine = (0 until 9).map { record("l$it", today.minusDays(30 - it.toLong())) }
        val nineResult = Certificates.evaluate(nine, today, emptyMap(), emptyMap(), emptyMap()).first { it.certificateId == Certificates.TEN_LESSONS }
        assertNull(nineResult.earnedOn)

        val ten = nine + record("l9", today.minusDays(1))
        val tenResult = Certificates.evaluate(ten, today, emptyMap(), emptyMap(), emptyMap()).first { it.certificateId == Certificates.TEN_LESSONS }
        assertEquals(today.minusDays(1), tenResult.earnedOn)
    }

    @Test
    fun `week of learning needs five completions inside the window`() {
        val four = (0 until 4).map { record("l$it", today.minusDays(it.toLong())) }
        val fourResult = Certificates.evaluate(four, today, emptyMap(), emptyMap(), emptyMap()).first { it.certificateId == Certificates.WEEK_OF_LEARNING }
        assertNull(fourResult.earnedOn)

        // day-7 is still inside the inclusive window
        val five = four + record("l4", today.minusDays(7))
        val fiveResult = Certificates.evaluate(five, today, emptyMap(), emptyMap(), emptyMap()).first { it.certificateId == Certificates.WEEK_OF_LEARNING }
        assertEquals(today, fiveResult.earnedOn)
    }

    @Test
    fun `subject star needs every lesson of one subject and is dated by the last subject completion`() {
        val ids = mapOf("math" to setOf("m1", "m2"))
        val history = listOf(record("m1", today.minusDays(5)), record("m2", today.minusDays(1)))

        val partial = Certificates.evaluate(history, today, mapOf("math" to 1), mapOf("math" to 2), ids)
            .first { it.certificateId == Certificates.SUBJECT_STAR }
        assertNull(partial.earnedOn)

        val zeroTotal = Certificates.evaluate(history, today, mapOf("art" to 0), mapOf("art" to 0), emptyMap())
            .first { it.certificateId == Certificates.SUBJECT_STAR }
        assertNull(zeroTotal.earnedOn)

        val complete = Certificates.evaluate(history, today, mapOf("math" to 2), mapOf("math" to 2), ids)
            .first { it.certificateId == Certificates.SUBJECT_STAR }
        assertEquals(today.minusDays(1), complete.earnedOn)
    }
}

class ReportBuilderTest {

    private val today: LocalDate = LocalDate.of(2027, 1, 1)
    private val child = com.digitalschool.app.model.Child("c1", "Haroon", com.digitalschool.app.model.ClassLevel.NURSERY, 2, "en")

    private val labels = ReportBuilder.Labels(
        generated = "Generated",
        week = "Week",
        total = "Total",
        lessonsPlayed = "Lessons",
        gamesPlayed = "Games",
        storiesOpened = "Stories",
        drawingsSaved = "Drawings",
        needsPractice = "Needs practice",
        goingStrong = "Going strong",
        emptyNote = "No records yet",
    )

    private fun record(lessonId: String, on: LocalDate, attempts: Int, steps: Int = 3) =
        CompletionRecord(lessonId, on, attempts, 0, steps)

    @Test
    fun `no data yields the honest empty report`() {
        val content = ReportBuilder.build(null, today, emptyMap(), emptyMap(), { it }, labels)
        assertTrue(content.isEmpty)
        assertEquals("No records yet", content.emptyNote)
        assertEquals(6, content.statLines.size)
        content.statLines.forEach { assertEquals("0", it.value) }
    }

    @Test
    fun `counts come only from real records`() {
        val history = mapOf(
            "l-strong" to listOf(record("l-strong", today, attempts = 3)),
            "l-practice" to listOf(record("l-practice", today, attempts = 7)),
        )
        val events = mapOf("LESSON_COMPLETED" to 2, "GAME_PLAYED" to 1, "STORY_OPENED" to 0, "DRAWING_SAVED" to 4)
        val content = ReportBuilder.build(child, today, history, events, { it }, labels)

        assertFalse(content.isEmpty)
        assertEquals("Haroon", content.childName)
        val byLabel = content.statLines.associate { it.label to it.value }
        assertEquals("2", byLabel[labels.week])
        assertEquals("2", byLabel[labels.total])
        assertEquals("2", byLabel[labels.lessonsPlayed])
        assertEquals("1", byLabel[labels.gamesPlayed])
        assertEquals("4", byLabel[labels.drawingsSaved])
    }

    @Test
    fun `mastery lists partition by the real thresholds`() {
        val history = mapOf(
            "l-strong" to listOf(record("l-strong", today, attempts = 3)), // quality 1.0 → 100
            "l-practice" to listOf(record("l-practice", today, attempts = 7)), // 0.40 → 40
        )
        val content = ReportBuilder.build(child, today, history, emptyMap(), { it }, labels)
        assertEquals(listOf("l-practice"), content.needsPracticeTitles)
        assertEquals(listOf("l-strong"), content.goingStrongTitles)
    }

    @Test
    fun `weekly window matches the shared LearningStats rule`() {
        val history = mapOf(
            "old" to listOf(record("old", today.minusDays(9), attempts = 3)),
            "recent" to listOf(record("recent", today.minusDays(2), attempts = 3)),
        )
        val content = ReportBuilder.build(child, today, history, emptyMap(), { it }, labels)
        val week = content.statLines.first { it.label == labels.week }.value
        assertEquals("1", week)
        assertEquals("2", content.statLines.first { it.label == labels.total }.value)
    }
}
