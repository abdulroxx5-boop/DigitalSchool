package com.digitalschool.app.engine

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** All scheduling rules are tested against FIXED dates — no "today" ambiguity. */
class RevisionTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 31)

    private fun completion(
        lessonId: String = "l1",
        day: LocalDate,
        attempts: Int,
        skips: Int = 0,
        steps: Int = 4,
    ) = CompletionRecord(lessonId, day, attempts, skips, steps)

    // ---- Mastery: a changing signal ----

    @Test
    fun `perfect completion scores 100 and rough completion scores lower`() {
        assertEquals(100, Mastery.score(listOf(completion(day = today, attempts = 4))))
        val rough = Mastery.score(listOf(completion(day = today, attempts = 7, skips = 1)))
        assertTrue("rough=$rough", rough < 100)
    }

    @Test
    fun `mastery improves after a better redo`() {
        val roughDay = today.minusDays(3)
        val before = Mastery.score(listOf(completion(day = roughDay, attempts = 8, skips = 1)))
        val after = Mastery.score(
            listOf(
                completion(day = roughDay, attempts = 8, skips = 1),
                completion(day = today, attempts = 4),
            ),
        )
        assertTrue("before=$before after=$after", after > before)
    }

    @Test
    fun `mastery drops after a worse redo`() {
        val goodDay = today.minusDays(3)
        val before = Mastery.score(listOf(completion(day = goodDay, attempts = 4)))
        val after = Mastery.score(
            listOf(
                completion(day = goodDay, attempts = 4),
                completion(day = today, attempts = 9, skips = 2),
            ),
        )
        assertTrue("before=$before after=$after", after < before)
    }

    @Test
    fun `empty history scores zero`() {
        assertEquals(0, Mastery.score(emptyList()))
    }

    // ---- Intervals and due dates ----

    @Test
    fun `perfect first completion is due in four days`() {
        val history = listOf(completion(day = today, attempts = 4))
        assertEquals(today.plusDays(4), RevisionScheduler.dueOnFor(history))
    }

    @Test
    fun `rough completion is due next day`() {
        val history = listOf(completion(day = today, attempts = 9, skips = 2))
        assertEquals(today.plusDays(1), RevisionScheduler.dueOnFor(history))
    }

    @Test
    fun `interval grows with repetition and caps at seven`() {
        val history = listOf(
            completion(day = today.minusDays(20), attempts = 4),
            completion(day = today.minusDays(14), attempts = 4),
            completion(day = today.minusDays(9), attempts = 4),
            completion(day = today.minusDays(5), attempts = 4),
            completion(day = today, attempts = 4),
        )
        assertEquals(7, RevisionScheduler.intervalDays(history))
    }

    @Test
    fun `lesson becomes due exactly on its due date`() {
        val history = listOf(completion(day = today.minusDays(4), attempts = 4)) // interval 4 → due today
        assertTrue("must be due today", RevisionScheduler.dueLessons(mapOf("l1" to history), today).contains("l1"))
        assertTrue(
            "must not be due tomorrow",
            RevisionScheduler.dueLessons(mapOf("l1" to history), today.plusDays(1)).isEmpty(),
        )
    }

    @Test
    fun `duplicate same-day completions never double-count`() {
        val single = listOf(completion(day = today.minusDays(2), attempts = 4))
        val duplicated = single + completion(day = today.minusDays(2), attempts = 4)
        assertEquals(
            RevisionScheduler.dueOnFor(duplicated),
            RevisionScheduler.dueOnFor(single),
        )
    }

    @Test
    fun `most overdue lessons come first`() {
        val old = listOf(completion(day = today.minusDays(6), attempts = 9, skips = 2)) // due long ago
        val recent = listOf(completion(day = today.minusDays(1), attempts = 4)) // interval 4 → not due... make due:
        val recentDue = listOf(completion(day = today.minusDays(4), attempts = 4)) // due today
        val due = RevisionScheduler.dueLessons(
            mapOf("recent" to recentDue, "old" to old),
            today,
        )
        assertEquals(listOf("old", "recent"), due)
    }

    // ---- Daily planner bounds ----

    private fun candidates(vararg pairs: Pair<String, Int>) = pairs.toList()

    @Test
    fun `revisions are planned before new lessons`() {
        val history = mapOf("rev" to listOf(completion(lessonId = "rev", day = today.minusDays(4), attempts = 4)))
        val plan = DailyPlanner.build(
            today = today,
            budgetMinutes = 20,
            candidateLessons = candidates("new" to 4, "rev" to 4),
            completionsByLesson = history,
        )
        assertEquals(PlanActivityKind.REVISION, plan.first().kind)
        assertEquals(PlanActivityKind.NEW, plan.last().kind)
    }

    @Test
    fun `zero budget yields an empty plan`() {
        val plan = DailyPlanner.build(today, 0, candidates("a" to 3, "b" to 3), emptyMap())
        assertTrue(plan.isEmpty())
    }

    @Test
    fun `plan never exceeds the time budget`() {
        val history = mapOf("done" to listOf(completion(lessonId = "done", day = today.minusDays(4), attempts = 9)))
        val plan = DailyPlanner.build(
            today,
            10,
            candidates("done" to 4, "a" to 4, "b" to 4, "c" to 4),
            history,
        )
        val total = plan.sumOf { it.estimatedMinutes }
        assertTrue("total=$total", total <= 10)
    }

    @Test
    fun `lesson that does not fit is skipped not squeezed`() {
        val plan = DailyPlanner.build(today, 5, candidates("big" to 8, "small" to 3), emptyMap())
        assertEquals(listOf("small"), plan.map { it.lessonId })
    }

    @Test
    fun `completed lessons outside their revision window are not re-planned`() {
        val history = mapOf(
            "fresh" to listOf(completion(lessonId = "fresh", day = today, attempts = 4)), // due in 4 days
        )
        val plan = DailyPlanner.build(today, 30, candidates("fresh" to 4, "new" to 4), history)
        assertEquals(listOf("new"), plan.map { it.lessonId })
    }

    @Test
    fun `weekly count includes today and excludes older days`() {
        val history = listOf(
            completion(day = today, attempts = 4),
            completion(day = today.minusDays(7), attempts = 4),
            completion(day = today.minusDays(8), attempts = 4),
        )
        assertEquals(2, LearningStats.completionsWithin(history, today, days = 7))
    }
}
