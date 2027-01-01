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
fun reduceLessonFlow(state: FlowState, event: FlowEvent): FlowState {
    val steps = state.lesson.steps

    fun phaseFor(step: Step) = when (step) {
        is Step.Welcome -> FlowPhase.WELCOME
        is Step.Listen -> FlowPhase.LISTEN
        is Step.Teach -> FlowPhase.TEACHING
        is Step.Match -> FlowPhase.MATCH
        is Step.Pick -> FlowPhase.AWAITING_ANSWER
    }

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

fun initialFlowState(lesson: Lesson): FlowState {
    val first = lesson.steps.firstOrNull() ?: return FlowState(lesson = lesson, stepIndex = 0, phase = FlowPhase.SUMMARY, hintVisible = false, attempts = emptyList())
    return FlowState(lesson = lesson, stepIndex = 0, phase = phaseFor(first), hintVisible = false, attempts = emptyList())
}
