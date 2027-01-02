package com.digitalschool.app.engine

import java.time.LocalDate

/**
 * Milestone certificates derived ONLY from real completion history — earned states carry the
 * date of the qualifying record, locked states are shown with their requirement. No counters
 * are invented; an empty history earns nothing.
 */
object Certificates {
    const val FIRST_STEPS = "first-steps"
    const val TEN_LESSONS = "ten-lessons"
    const val WEEK_OF_LEARNING = "week-of-learning"
    const val SUBJECT_STAR = "subject-star"

    const val TEN_LESSONS_TARGET = 10
    const val WEEK_TARGET = 5
    const val WEEK_WINDOW_DAYS = 7L

    /** A certificate with its qualifying date, or null when not yet earned. */
    data class Result(val certificateId: String, val earnedOn: LocalDate?)

    /**
     * @param history all completion records of the child (any order)
     * @param completedPerSubject / totalPerSubject subject id → completed/total lesson counts
     *        from the loaded pack (totals of 0 never earn)
     * @param lessonIdsPerSubject subject id → the lesson ids that belong to it, used to date
     *        the subject-star certificate honestly (last completion inside that subject)
     */
    fun evaluate(
        history: List<CompletionRecord>,
        today: LocalDate,
        completedPerSubject: Map<String, Int>,
        totalPerSubject: Map<String, Int>,
        lessonIdsPerSubject: Map<String, Set<String>> = emptyMap(),
    ): List<Result> {
        val ordered = history.sortedBy { it.completedOn }
        val firstSteps = ordered.firstOrNull()?.completedOn
        val ten = ordered.getOrNull(TEN_LESSONS_TARGET - 1)?.completedOn
        val week = if (LearningStats.completionsWithin(history, today, WEEK_WINDOW_DAYS) >= WEEK_TARGET) today else null
        val subjectStar = totalPerSubject.entries
            .firstOrNull { (id, total) -> total > 0 && completedPerSubject[id] == total }
            ?.let { (id, _) ->
                val lessons = lessonIdsPerSubject[id] ?: emptySet()
                ordered.lastOrNull { it.lessonId in lessons }?.completedOn
            }
        return listOf(
            Result(FIRST_STEPS, firstSteps),
            Result(TEN_LESSONS, ten),
            Result(WEEK_OF_LEARNING, week),
            Result(SUBJECT_STAR, subjectStar),
        )
    }
}
