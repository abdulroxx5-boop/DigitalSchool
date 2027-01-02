package com.digitalschool.app.engine

import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.Option
import com.digitalschool.app.model.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonFlowTest {

    private val teach1 = Step.Teach("t1", LessonText("Listen!", "سنیں!"))
    private val pick1 = Step.Pick(
        "p1",
        prompt = LessonText("Tap 3.", "۳ چھوئیے۔"),
        options = listOf(
            Option("a", LessonText("1", "۱")),
            Option("b", LessonText("2", "۲")),
            Option("c", LessonText("3", "۳")),
        ),
        correctIndex = 2,
        hint = LessonText("Count up.", "گنیں۔"),
    )
    private val teach2 = Step.Teach("t2", LessonText("Great.", "زبردست۔"))
    private val pick2 = Step.Pick(
        "p2",
        prompt = LessonText("Tap 2.", "۲ چھوئیے۔"),
        options = listOf(
            Option("x", LessonText("1", "۱")),
            Option("y", LessonText("2", "۲")),
        ),
        correctIndex = 1,
        hint = LessonText("Count again.", "دوبارہ گنیں۔"),
    )
    private val lesson = Lesson("l", LessonText("Demo", "ڈیمو"), listOf(teach1, pick1, teach2, pick2))

    @Test
    fun `initial state is teaching at first step`() {
        val state = initialFlowState(lesson)
        assertEquals(FlowPhase.TEACHING, state.phase)
        assertEquals(0, state.stepIndex)
        assertFalse(state.hintVisible)
    }

    @Test
    fun `next from teaching advances to awaiting answer`() {
        val state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Next)
        assertEquals(FlowPhase.AWAITING_ANSWER, state.phase)
        assertEquals(1, state.stepIndex)
    }

    @Test
    fun `correct answer records attempt and shows feedback`() {
        var state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Answer(2))
        assertEquals(FlowPhase.FEEDBACK_CORRECT, state.phase)
        assertEquals(1, state.correctCount)
    }

    @Test
    fun `wrong answer shows hint and retry returns to answering`() {
        var state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Answer(0))
        assertEquals(FlowPhase.FEEDBACK_WRONG, state.phase)
        assertTrue(state.hintVisible)
        assertEquals(1, state.retryCount)
        state = reduceLessonFlow(state, FlowEvent.Retry)
        assertEquals(FlowPhase.AWAITING_ANSWER, state.phase)
    }

    @Test
    fun `skip records skipped step and advances`() {
        var state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Skip)
        assertEquals(FlowPhase.AWAITING_ANSWER, state.phase)
        assertEquals(1, state.skipCount)
        assertEquals(1, state.stepIndex)
    }

    @Test
    fun `duplicate taps are idempotent`() {
        var state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Next) // ignored while awaiting an answer
        assertEquals(FlowPhase.AWAITING_ANSWER, state.phase)
        state = reduceLessonFlow(state, FlowEvent.Answer(2))
        state = reduceLessonFlow(state, FlowEvent.Answer(2)) // ignored while in feedback
        assertEquals(1, state.attempts.size)
    }

    @Test
    fun `full journey ends in summary with accurate counts`() {
        var state = initialFlowState(lesson)
        state = reduceLessonFlow(state, FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Answer(0)) // wrong
        state = reduceLessonFlow(state, FlowEvent.Retry)
        state = reduceLessonFlow(state, FlowEvent.Answer(2)) // correct
        state = reduceLessonFlow(state, FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Next) // teach2
        state = reduceLessonFlow(state, FlowEvent.Answer(1)) // correct
        state = reduceLessonFlow(state, FlowEvent.Next) // summary
        assertEquals(FlowPhase.SUMMARY, state.phase)
        assertEquals(2, state.correctCount)
        assertEquals(1, state.retryCount)
        assertEquals(0, state.skipCount)
        assertEquals(3, state.attempts.size)
    }

    @Test
    fun `skip at last step completes the lesson`() {
        var state = initialFlowState(lesson)
        repeat(lesson.steps.size) { state = reduceLessonFlow(state, FlowEvent.Skip) }
        assertEquals(FlowPhase.SUMMARY, state.phase)
        assertEquals(lesson.steps.size, state.skipCount)
    }

    // ---- S2: real MATCH step ----

    private val matchStep = Step.Match(
        "m1",
        instruction = LessonText("Match each word.", "ہر لفظ ملائیے۔"),
        pairs = listOf(
            LessonText("Cat", "بلی") to LessonText("Meow", "میاؤں"),
            LessonText("Dog", "کتا") to LessonText("Woof", "بھونک"),
            LessonText("Cow", "گائے") to LessonText("Moo", "موں"),
        ),
    )
    private val matchLesson = Lesson("lm", LessonText("Match demo", "ڈیمو"), listOf(teach1, matchStep, teach2))

    @Test
    fun `match attempt wrong records a retry and stays on the match step`() {
        var state = reduceLessonFlow(initialFlowState(matchLesson), FlowEvent.Next)
        assertEquals(FlowPhase.MATCH, state.phase)
        state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = false))
        assertEquals(FlowPhase.MATCH, state.phase)
        assertEquals(1, state.retryCount)
        assertEquals(0, state.correctCount)
    }

    @Test
    fun `match attempt correct records one correct and stays until next`() {
        var state = reduceLessonFlow(initialFlowState(matchLesson), FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = true))
        assertEquals(FlowPhase.MATCH, state.phase)
        assertEquals(1, state.correctCount)
        state = reduceLessonFlow(state, FlowEvent.Next)
        assertEquals(FlowPhase.TEACHING, state.phase)
    }

    @Test
    fun `match attempts outside the match phase are ignored`() {
        var state = initialFlowState(matchLesson) // TEACHING at t1
        val before = state
        state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = true))
        assertEquals(before, state)
        state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = false))
        assertEquals(before, state)
    }

    @Test
    fun `skip from match records the skip and advances`() {
        var state = reduceLessonFlow(initialFlowState(matchLesson), FlowEvent.Next)
        state = reduceLessonFlow(state, FlowEvent.Skip)
        assertEquals(1, state.skipCount)
        assertEquals(FlowPhase.TEACHING, state.phase)
    }

    @Test
    fun `shuffled match order is a deranged permutation and deterministic`() {
        for (n in 2..8) {
            for (seed in 0..25) {
                val order = shuffledMatchOrder(n, seed)
                assertEquals((0 until n).toList(), order.sorted())
                assertTrue("n=$n seed=$seed must be deranged, was $order", order.indices.all { order[it] != it })
                assertEquals(order, shuffledMatchOrder(n, seed))
            }
        }
        assertEquals(emptyList<Int>(), shuffledMatchOrder(0, 7))
        assertEquals(listOf(0), shuffledMatchOrder(1, 7))
    }

    @Test
    fun `answer outside option range is ignored`() {
        var state = reduceLessonFlow(initialFlowState(lesson), FlowEvent.Next)
        val before = state
        state = reduceLessonFlow(state, FlowEvent.Answer(9))
        assertEquals(before, state)
    }
}
