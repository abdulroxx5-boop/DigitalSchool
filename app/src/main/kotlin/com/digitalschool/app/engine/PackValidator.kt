package com.digitalschool.app.engine

import com.digitalschool.app.data.PackDto
import com.digitalschool.app.model.ClassLevel

/**
 * Build-time and runtime conformance rules for curriculum packs. The shipped pack must pass the
 * same validation a reviewer-run pack would; the CI unit test proves the shipped file is valid.
 */
object PackValidator {

    const val SUPPORTED_SCHEMA_VERSION = 1

    data class Problem(val location: String, val message: String)

    fun validate(pack: PackDto): List<Problem> {
        val problems = mutableListOf<Problem>()

        if (pack.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            problems += Problem("pack", "Unsupported schemaVersion: ${pack.schemaVersion}")
        }
        if (pack.packId.isBlank()) problems += Problem("pack", "packId is blank")
        if (pack.subjects.isEmpty()) problems += Problem("pack", "Pack has no subjects")

        val validClasses = ClassLevel.entries.map { it.name }.toSet()
        val subjectIds = mutableListOf<String>()
        val chapterIds = mutableListOf<String>()
        val lessonIds = mutableListOf<String>()

        pack.subjects.forEach { subject ->
            subjectIds += subject.id
            if (subject.chapters.isEmpty()) problems += Problem("subject/${subject.id}", "No chapters")
            subject.chapters.forEach { chapter ->
                chapterIds += chapter.id
                problems += textProblems(chapter.title, "chapter/${chapter.id} title")
                if (chapter.lessons.isEmpty()) problems += Problem("chapter/${chapter.id}", "No lessons")
                chapter.lessons.forEach { lesson ->
                    lessonIds += lesson.id
                    problems += textProblems(lesson.title, "lesson/${lesson.id} title")
                    if (lesson.classes.isEmpty()) {
                        problems += Problem("lesson/${lesson.id}", "No class levels assigned")
                    }
                    lesson.classes.filter { it !in validClasses }.forEach {
                        problems += Problem("lesson/${lesson.id}", "Unknown class level: $it")
                    }
                    if (lesson.steps.isEmpty()) problems += Problem("lesson/${lesson.id}", "Lesson has no steps")
                    lesson.steps.forEach { step ->
                        when (step.type) {
                            "teach" -> {
                                if (step.caption == null) problems += Problem("step/${step.id}", "teach step missing caption")
                                else problems += textProblems(step.caption, "step/${step.id} caption")
                            }
                            "pick" -> {
                                if (step.prompt == null) problems += Problem("step/${step.id}", "pick step missing prompt")
                                else problems += textProblems(step.prompt, "step/${step.id} prompt")
                                if (step.hint == null) problems += Problem("step/${step.id}", "pick step missing hint")
                                else problems += textProblems(step.hint, "step/${step.id} hint")
                                if (step.options.size < 2) {
                                    problems += Problem("step/${step.id}", "fewer than 2 options")
                                }
                                val optionIds = step.options.map { it.id }
                                if (optionIds.size != optionIds.distinct().size) {
                                    problems += Problem("step/${step.id}", "duplicate option ids")
                                }
                                if (step.correctIndex !in step.options.indices) {
                                    problems += Problem("step/${step.id}", "correctIndex out of range")
                                }
                                step.options.forEach { option ->
                                    problems += textProblems(option.label, "step/${step.id} option ${option.id}")
                                }
                            }
                            "welcome" -> {
                                if (step.message == null) problems += Problem("step/${step.id}", "welcome step missing message")
                                else problems += textProblems(step.message, "step/${step.id} message")
                            }
                            "listen" -> {
                                if (step.line == null) problems += Problem("step/${step.id}", "listen step missing line")
                                else problems += textProblems(step.line, "step/${step.id} line")
                                if (step.prompt == null) problems += Problem("step/${step.id}", "listen step missing prompt")
                                else problems += textProblems(step.prompt, "step/${step.id} prompt")
                            }
                            "match" -> {
                                if (step.instruction == null) problems += Problem("step/${step.id}", "match step missing instruction")
                                else problems += textProblems(step.instruction, "step/${step.id} instruction")
                                if (step.pairs.size < 2) problems += Problem("step/${step.id}", "match step needs at least 2 pairs")
                                step.pairs.forEachIndexed { idx, pair ->
                                    problems += textProblems(pair.left, "step/${step.id} pair $idx left")
                                    problems += textProblems(pair.right, "step/${step.id} pair $idx right")
                                }
                            }
                            else -> problems += Problem("step/${step.id}", "Unknown step type: ${step.type}")
                        }
                    }
                }
            }
        }

        listOf(
            "subject" to subjectIds,
            "chapter" to chapterIds,
            "lesson" to lessonIds,
        ).forEach { (kind, ids) ->
            ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach { duplicate ->
                problems += Problem(kind, "Duplicate $kind id: $duplicate")
            }
        }
        return problems
    }

    private fun textProblems(text: com.digitalschool.app.data.PackTextDto, where: String): List<Problem> = buildList {
        if (text.en.isBlank()) add(Problem(where, "missing English text"))
        if (text.ur.isBlank()) add(Problem(where, "missing Urdu text"))
    }
}
