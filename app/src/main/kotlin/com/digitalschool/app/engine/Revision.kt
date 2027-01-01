package com.digitalschool.app.engine

import java.time.LocalDate

/**
 * One real lesson completion, with the recorded evidence needed to schedule revision.
 * Dates are plain [LocalDate]s so every rule below is deterministic and fixed-clock testable.
 */
data class CompletionRecord(
    val lessonId: String,
    val completedOn: LocalDate,
    val attemptsCount: Int,
    val skipCount: Int,
    val stepCount: Int,
)

/**
 * Mastery is a CHANGING learning signal (0–100) computed from the most recent completions —
 * never a permanent label on a child. More recent completions weigh fully; older ones fade out.
 */
object Mastery {
    const val STRONG_THRESHOLD = 80
    const val PRACTICE_THRESHOLD = 50

    /** 0..1 correctness proxy: extra retries and skips reduce it from a perfect 1.0. */
    fun qualityOf(completion: CompletionRecord): Double {
        val steps = completion.stepCount.coerceAtLeast(1)
        val extraTries = (completion.attemptsCount - steps).coerceAtLeast(0)
        val penalty = extraTries * 0.15 + completion.skipCount * 0.25
        return (1.0 - penalty).coerceIn(0.0, 1.0)
    }

    fun score(completions: List<CompletionRecord>): Int {
        if (completions.isEmpty()) return 0
        val recent = completions.sortedByDescending { it.completedOn }.take(3)
        return ((recent.map { qualityOf(it) }.average() * 100).toInt()).coerceIn(0, 100)
    }
}

/** Spaced revision: intervals grow with performance and repetition, capped at one week. */
object RevisionScheduler {

    /** Interval in days after the latest completion of a lesson. */
    fun intervalDays(history: List<CompletionRecord>): Int {
        if (history.isEmpty()) return 0
        val last = history.maxBy { it.completedOn }
        val base = when {
            Mastery.qualityOf(last) >= 0.99 -> 4
            Mastery.qualityOf(last) >= 0.7 -> 2
            else -> 1
        }
        return (base + history.size - 1).coerceIn(1, 7)
    }

    /** The date a lesson becomes due for revision again. */
    fun dueOnFor(history: List<CompletionRecord>): LocalDate =
        history.maxOf { it.completedOn }.plusDays(intervalDays(history).toLong())

    /**
     * Lesson IDs due on `today` (due when today >= dueOn), oldest last-completion first so the
     * most-forgotten material comes first. Duplicates in history never double-count: the latest
     * completion always defines the due date.
     */
    fun dueLessons(completionsByLesson: Map<String, List<CompletionRecord>>, today: LocalDate): List<String> =
        completionsByLesson
            .mapNotNull { (lessonId, history) ->
                if (history.isEmpty()) return@mapNotNull null
                if (!today.isBefore(dueOnFor(history))) lessonId else null
            }
            .sortedBy { lessonId -> completionsByLesson[lessonId]!!.maxOf { it.completedOn } }
}

enum class PlanActivityKind { REVISION, NEW }

data class PlanActivity(val lessonId: String, val kind: PlanActivityKind, val estimatedMinutes: Int)

object DailyBudgets {
    /** Per-class session time budget in minutes — small and bounded by design. */
    fun forClass(level: com.digitalschool.app.model.ClassLevel): Int = when (level) {
        com.digitalschool.app.model.ClassLevel.PLAYGROUP -> 8
        com.digitalschool.app.model.ClassLevel.NURSERY -> 10
        com.digitalschool.app.model.ClassLevel.KINDERGARTEN -> 12
        com.digitalschool.app.model.ClassLevel.ADVANCED -> 14
        com.digitalschool.app.model.ClassLevel.GRADE1 -> 15
    }
}

/** Rough per-lesson estimate used only for planning; never shown as a promise. */
fun estimateMinutes(steps: Int): Int = 2 + steps / 2

/**
 * Bounded daily plan: due revisions first (most overdue first), then unseen lessons,
 * until the class time budget is spent. A lesson that does not fit is skipped, never squeezed.
 */
object DailyPlanner {

    fun build(
        today: LocalDate,
        budgetMinutes: Int,
        candidateLessons: List<Pair<String, Int>>, // lessonId → estimatedMinutes, navigation order
        completionsByLesson: Map<String, List<CompletionRecord>>,
    ): List<PlanActivity> {
        var remaining = budgetMinutes.coerceAtLeast(0)
        val plan = mutableListOf<PlanActivity>()
        val candidates = candidateLessons.toMap()

        RevisionScheduler.dueLessons(completionsByLesson, today).forEach { lessonId ->
            val estimate = candidates[lessonId] ?: return@forEach
            if (estimate <= remaining) {
                plan += PlanActivity(lessonId, PlanActivityKind.REVISION, estimate)
                remaining -= estimate
            }
        }
        candidateLessons.forEach { (lessonId, estimate) ->
            if (lessonId !in completionsByLesson.keys && estimate <= remaining) {
                plan += PlanActivity(lessonId, PlanActivityKind.NEW, estimate)
                remaining -= estimate
            }
        }
        return plan
    }
}

object LearningStats {
    /** Real completions recorded within the last `days` days including today. */
    fun completionsWithin(history: List<CompletionRecord>, today: LocalDate, days: Long): Int =
        history.count { !it.completedOn.isBefore(today.minusDays(days)) && !it.completedOn.isAfter(today) }
}
