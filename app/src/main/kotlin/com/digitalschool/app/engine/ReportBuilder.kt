package com.digitalschool.app.engine

import com.digitalschool.app.model.Child

/**
 * Builds the printable learning report from REAL records only. Labels are passed in by the UI
 * (already localized) so this stays a pure, testable builder; the PDF writer renders whatever
 * this produces. An empty history yields the honest empty-report flag — never fake numbers.
 */
object ReportBuilder {

    data class Labels(
        val generated: String,
        val week: String,
        val total: String,
        val lessonsPlayed: String,
        val gamesPlayed: String,
        val storiesOpened: String,
        val drawingsSaved: String,
        val needsPractice: String,
        val goingStrong: String,
        val emptyNote: String,
    )

    data class Line(val label: String, val value: String)

    data class Content(
        val childName: String,
        val generatedLabel: String,
        val isEmpty: Boolean,
        val statLines: List<Line>,
        val needsPracticeLabel: String,
        val needsPracticeTitles: List<String>,
        val goingStrongLabel: String,
        val goingStrongTitles: List<String>,
        val emptyNote: String,
    )

    /**
     * @param historyByLesson lessonId → all completion records of the child
     * @param eventCounts event type name → real count from the session log
     * @param today fixed clock for the weekly window
     */
    fun build(
        child: Child?,
        today: java.time.LocalDate,
        historyByLesson: Map<String, List<CompletionRecord>>,
        eventCounts: Map<String, Int>,
        titlesFor: (String) -> String,
        labels: Labels,
    ): Content {
        val flat = historyByLesson.values.flatten()
        val week = LearningStats.completionsWithin(flat, today, 7)
        val needsPractice = historyByLesson.entries
            .filter { Mastery.score(it.value) < Mastery.PRACTICE_THRESHOLD }
            .map { titlesFor(it.key) }
            .sorted()
        val strong = historyByLesson.entries
            .filter { Mastery.score(it.value) >= Mastery.STRONG_THRESHOLD }
            .map { titlesFor(it.key) }
            .sorted()
        val isEmpty = flat.isEmpty() && eventCounts.values.all { it == 0 }
        val stats = buildList {
            add(Line(labels.week, week.toString()))
            add(Line(labels.total, flat.size.toString()))
            add(Line(labels.lessonsPlayed, (eventCounts["LESSON_COMPLETED"] ?: 0).toString()))
            add(Line(labels.gamesPlayed, (eventCounts["GAME_PLAYED"] ?: 0).toString()))
            add(Line(labels.storiesOpened, (eventCounts["STORY_OPENED"] ?: 0).toString()))
            add(Line(labels.drawingsSaved, (eventCounts["DRAWING_SAVED"] ?: 0).toString()))
        }
        return Content(
            childName = child?.nickname ?: "",
            generatedLabel = labels.generated,
            isEmpty = isEmpty,
            statLines = stats,
            needsPracticeLabel = labels.needsPractice,
            needsPracticeTitles = needsPractice,
            goingStrongLabel = labels.goingStrong,
            goingStrongTitles = strong,
            emptyNote = labels.emptyNote,
        )
    }
}
