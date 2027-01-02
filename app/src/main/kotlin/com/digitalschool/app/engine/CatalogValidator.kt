package com.digitalschool.app.engine

import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.Option
import com.digitalschool.app.model.Step
import com.digitalschool.app.model.Subject

/** Content conformance checks — the same rules the Stage 3 pack validator will enforce on JSON packs. */
object CatalogValidator {

    data class Problem(val lessonId: String, val message: String)

    fun validate(subjects: List<Subject>): List<Problem> {
        val problems = mutableListOf<Problem>()
        val subjectIds = mutableListOf<String>()
        val chapterIds = mutableListOf<String>()
        val lessonIds = mutableListOf<String>()

        subjects.forEach { subject ->
            subjectIds += subject.id
            subject.chapters.forEach { chapter ->
                chapterIds += chapter.id
                chapter.lessons.forEach { lesson ->
                    lessonIds += lesson.id
                    if (lesson.steps.isEmpty()) {
                        problems += Problem(lesson.id, "Lesson has no steps")
                    }
                    lesson.steps.forEach { step ->
                        when (step) {
                            is Step.Teach -> {
                                problems += textProblems(lesson.id, step.caption, "${step.id} caption")
                            }
                            is Step.Pick -> {
                                problems += textProblems(lesson.id, step.prompt, "${step.id} prompt")
                                problems += textProblems(lesson.id, step.hint, "${step.id} hint")
                                if (step.options.size < 2) {
                                    problems += Problem(lesson.id, "${step.id}: fewer than 2 options")
                                }
                                val optionIds = step.options.map { it.id }
                                if (optionIds.size != optionIds.distinct().size) {
                                    problems += Problem(lesson.id, "${step.id}: duplicate option ids")
                                }
                                if (step.correctIndex !in step.options.indices) {
                                    problems += Problem(lesson.id, "${step.id}: correctIndex out of range")
                                }
                                step.options.forEach { option ->
                                    problems += textProblems(lesson.id, option.label, "${step.id} option ${option.id}")
                                }
                            }
                            is Step.Welcome -> {
                                problems += textProblems(lesson.id, step.message, "${step.id} message")
                            }
                            is Step.Listen -> {
                                problems += textProblems(lesson.id, step.instruction, "${step.id} instruction")
                                problems += textProblems(lesson.id, step.line, "${step.id} line")
                            }
                            is Step.Match -> {
                                problems += textProblems(lesson.id, step.instruction, "${step.id} instruction")
                                step.pairs.forEachIndexed { idx, (left, right) ->
                                    problems += textProblems(lesson.id, left, "${step.id} pair ${idx} left")
                                    problems += textProblems(lesson.id, right, "${step.id} pair ${idx} right")
                                }
                            }
                        }
                    }
                }
            }
        }

        listOf(
            subjectIds to "subject", chapterIds to "chapter", lessonIds to "lesson",
        ).forEach { (ids, kind) ->
            val duplicates = ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            duplicates.forEach { problems += Problem(it, "Duplicate $kind id: $it") }
        }
        return problems
    }

    private fun textProblems(lessonId: String, text: LessonText, what: String): List<Problem> = buildList {
        if (text.en.isBlank()) add(Problem(lessonId, "$what: missing English text"))
        if (text.ur.isBlank()) add(Problem(lessonId, "$what: missing Urdu text"))
    }
}
