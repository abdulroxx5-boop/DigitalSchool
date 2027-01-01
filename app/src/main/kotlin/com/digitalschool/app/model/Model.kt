package com.digitalschool.app.model

import com.digitalschool.app.R

/** Bilingual lesson text. Interface language and lesson language are separate; this carries lesson content. */
data class LessonText(val en: String, val ur: String) {
    fun forLanguage(languageCode: String): String = if (languageCode == "ur") ur else en
}

data class Option(val id: String, val label: LessonText)

sealed interface Step {
    val id: String

    /** Introductory screen shown before a lesson's teach/practice steps. */
    data class Welcome(override val id: String, val message: LessonText) : Step

    /** Listen step: the child hears a line (bundled narration via NarrationPlayer) and taps "got it". */
    data class Listen(
        override val id: String,
        val instruction: LessonText,
        val line: LessonText,
    ) : Step

    data class Teach(override val id: String, val caption: LessonText) : Step

    data class Pick(
        override val id: String,
        val prompt: LessonText,
        val options: List<Option>,
        val correctIndex: Int,
        val hint: LessonText,
    ) : Step

    /** Match step: connect each left item to its right partner. */
    data class Match(
        override val id: String,
        val instruction: LessonText,
        val pairs: List<Pair<LessonText, LessonText>>,
    ) : Step
}

data class Lesson(
    val id: String,
    val title: LessonText,
    val steps: List<Step>,
    /** Class levels this lesson is offered to; navigation filters by the active child's class. */
    val classes: List<ClassLevel> = ClassLevel.entries.toList(),
)

data class Chapter(val id: String, val title: LessonText, val lessons: List<Lesson>)

data class Subject(val id: String, val chapters: List<Chapter>)

enum class ClassLevel(val labelRes: Int) {
    PLAYGROUP(R.string.class_playgroup),
    NURSERY(R.string.class_nursery),
    KINDERGARTEN(R.string.class_kindergarten),
    ADVANCED(R.string.class_advanced),
    GRADE1(R.string.class_grade1),
}

data class Child(
    val id: String,
    val nickname: String,
    val classLevel: ClassLevel,
    val avatarIndex: Int,
    val lessonLanguage: String,
)
