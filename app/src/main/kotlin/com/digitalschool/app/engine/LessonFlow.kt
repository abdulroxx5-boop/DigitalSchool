package com.digitalschool.app.engine

import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.Step

/** Typed lesson state machine: distinguishes shown, attempted, retried, skipped and completed. */
enum class FlowPhase { TEACHING, WELCOME, LISTEN, MATCH, AWAITING_ANSWER, FEEDBACK_CORRECT, FEEDBACK_WRONG, SUMMARY }

enum class AttemptKind { CORRECT, RETRY, SKIP }

data class AttemptRecord(val stepId: String, val kind: AttemptKind)

sealed interface FlowEvent {
    data object Next : FlowEvent
    data class Answer(val index: Int) : FlowEvent

    /**
     * One match tap outcome in a MATCH step: the UI reports each wrong pairing as a retry and
     * the completed board (every pair matched) as a single correct attempt. Ignored outside
     * the MATCH phase, so duplicate taps can never double-record.
     */
    data class MatchAttempt(val correct: Boolean) : FlowEvent

    data object Retry : FlowEvent
    data object Skip : FlowEvent
}

data class FlowState(
    val lesson: Lesson,
    val stepIndex: Int,
    val phase: FlowPhase,
    val hintVisible: Boolean,
    val attempts: List<AttemptRecord>,
) {
    val currentStep: Step get() = lesson.steps[stepIndex]
    val correctCount: Int get() = attempts.count { it.kind == AttemptKind.CORRECT }
    val retryCount: Int get() = attempts.count { it.kind == AttemptKind.RETRY }
    val skipCount: Int get() = attempts.count { it.kind == AttemptKind.SKIP }
}

/**
 * Pure reducer — no Android or Compose dependencies, so it is unit-testable on the JVM.
 * Invalid events are ignored (state is returned unchanged), which keeps duplicate taps idempotent.
 */
private fun phaseFor(step: Step) = when (step) {
    is Step.Welcome -> FlowPhase.WELCOME
    is Step.Listen -> FlowPhase.LISTEN
    is Step.Teach -> FlowPhase.TEACHING
    is Step.Match -> FlowPhase.MATCH
    is Step.Pick -> FlowPhase.AWAITING_ANSWER
}

fun reduceLessonFlow(state: FlowState, event: FlowEvent): FlowState {
    val steps = state.lesson.steps

    fun advance(s: FlowState): FlowState {
        val next = s.stepIndex + 1
        return if (next >= steps.size) {
            s.copy(phase = FlowPhase.SUMMARY, hintVisible = false)
        } else {
            s.copy(stepIndex = next, phase = phaseFor(steps[next]), hintVisible = false)
        }
    }

    return when (event) {
        is FlowEvent.Next -> when (state.phase) {
            FlowPhase.TEACHING, FlowPhase.WELCOME, FlowPhase.LISTEN, FlowPhase.MATCH,
            FlowPhase.FEEDBACK_CORRECT -> advance(state)
            else -> state
        }
        is FlowEvent.Answer -> {
            val step = steps[state.stepIndex]
            if (state.phase != FlowPhase.AWAITING_ANSWER || step !is Step.Pick) return state
            if (event.index !in step.options.indices) return state
            if (event.index == step.correctIndex) {
                state.copy(
                    phase = FlowPhase.FEEDBACK_CORRECT,
                    attempts = state.attempts + AttemptRecord(step.id, AttemptKind.CORRECT),
                )
            } else {
                state.copy(
                    phase = FlowPhase.FEEDBACK_WRONG,
                    hintVisible = true,
                    attempts = state.attempts + AttemptRecord(step.id, AttemptKind.RETRY),
                )
            }
        }
        is FlowEvent.MatchAttempt -> {
            val step = steps[state.stepIndex]
            if (state.phase != FlowPhase.MATCH || step !is Step.Match) return state
            val kind = if (event.correct) AttemptKind.CORRECT else AttemptKind.RETRY
            state.copy(attempts = state.attempts + AttemptRecord(step.id, kind))
        }
        is FlowEvent.Retry -> if (state.phase == FlowPhase.FEEDBACK_WRONG) {
            state.copy(phase = FlowPhase.AWAITING_ANSWER)
        } else {
            state
        }
        is FlowEvent.Skip -> when (state.phase) {
            FlowPhase.TEACHING, FlowPhase.WELCOME, FlowPhase.LISTEN, FlowPhase.MATCH,
            FlowPhase.AWAITING_ANSWER, FlowPhase.FEEDBACK_WRONG ->
                advance(state.copy(attempts = state.attempts + AttemptRecord(steps[state.stepIndex].id, AttemptKind.SKIP)))
            else -> state
        }
    }
}

/**
 * Display order for the right-hand items of a MATCH step: a deterministic shuffle of the pair
 * indices for [seed] (use the step id's hash), deranged whenever more than one pair exists —
 * the right column never simply mirrors the left column's order, so a child cannot win by
 * tapping straight across. Same seed always yields the same board.
 */
fun shuffledMatchOrder(pairCount: Int, seed: Int): List<Int> {
    require(pairCount >= 0) { "pairCount must not be negative" }
    if (pairCount == 0) return emptyList()
    if (pairCount == 1) return listOf(0)
    val rnd = kotlin.random.Random(seed)
    repeat(100) {
        val order = (0 until pairCount).shuffled(rnd)
        if (order.indices.all { order[it] != it }) return order
    }
    // Deterministic fallback (vanishingly unlikely): rotate every item one place along.
    return (0 until pairCount).map { (it + 1) % pairCount }
}

fun initialFlowState(lesson: Lesson): FlowState {
    val first = lesson.steps.firstOrNull() ?: return FlowState(lesson = lesson, stepIndex = 0, phase = FlowPhase.SUMMARY, hintVisible = false, attempts = emptyList())
    return FlowState(lesson = lesson, stepIndex = 0, phase = phaseFor(first), hintVisible = false, attempts = emptyList())
}
