package com.digitalschool.app.model

import com.digitalschool.app.engine.CompletionRecord
import com.digitalschool.app.engine.DailyBudgets
import com.digitalschool.app.engine.DailyPlanner
import java.time.LocalDate

/** Builds the class-filtered, revision-aware, time-bounded plan for one child. */
object TodayPlan {

    fun activitiesFor(
        classLevel: ClassLevel,
        completionsByLesson: Map<String, List<CompletionRecord>>,
        today: LocalDate,
    ): List<com.digitalschool.app.engine.PlanActivity> {
        val candidates = LessonCatalog.lessonsFor(classLevel).map { (_, lesson) ->
            lesson.id to com.digitalschool.app.engine.estimateMinutes(lesson.steps.size)
        }
        return DailyPlanner.build(
            today = today,
            budgetMinutes = DailyBudgets.forClass(classLevel),
            candidateLessons = candidates,
            completionsByLesson = completionsByLesson,
        )
    }
}
