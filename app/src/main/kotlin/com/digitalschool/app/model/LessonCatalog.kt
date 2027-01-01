package com.digitalschool.app.model

import com.digitalschool.app.data.CatalogStore

/**
 * Thin facade over the loaded curriculum pack ([CatalogStore]). Counts are computed from the
 * shipped pack data at runtime — totals are never hardcoded in screens. Class-aware helpers
 * filter lessons by the active child's class level.
 */
object LessonCatalog {

    val subjects: List<Subject>
        get() = CatalogStore.subjects ?: emptyList()

    val isLoaded: Boolean get() = CatalogStore.subjects != null
    val loadFailed: Boolean get() = CatalogStore.loadFailed

    fun subjectById(id: String): Subject? = subjects.firstOrNull { it.id == id }

    fun lessonById(subjectId: String, lessonId: String): Lesson? =
        subjectById(subjectId)?.chapters?.flatMap { it.lessons }?.firstOrNull { it.id == lessonId }

    fun subjectOfLesson(lessonId: String): Subject? =
        subjects.firstOrNull { subject -> subject.chapters.any { chapter -> chapter.lessons.any { it.id == lessonId } } }

    fun lessonsIn(subject: Subject, classLevel: ClassLevel? = null): Int =
        subject.chapters.sumOf { chapter ->
            chapter.lessons.count { classLevel == null || classLevel in it.classes }
        }

    fun totalLessons(classLevel: ClassLevel? = null): Int = subjects.sumOf { lessonsIn(it, classLevel) }

    /** Subjects that offer at least one lesson for this class; others are hidden honestly. */
    fun subjectsFor(classLevel: ClassLevel): List<Subject> =
        subjects.filter { lessonsIn(it, classLevel) > 0 }

    /** Flat class-filtered lesson list with their subject, in navigation order. */
    fun lessonsFor(classLevel: ClassLevel): List<Pair<Subject, Lesson>> =
        subjectsFor(classLevel).flatMap { subject ->
            subject.chapters.flatMap { chapter ->
                chapter.lessons.filter { classLevel in it.classes }.map { subject to it }
            }
        }

    /**
     * Daily plan: the first class-filtered lesson this child has not completed, cycling back to
     * the first lesson when everything is done. Real state only — no invented sequence.
     */
    fun nextPlanLesson(classLevel: ClassLevel, completedLessonIds: Set<String>): Pair<Subject, Lesson>? {
        val all = lessonsFor(classLevel)
        if (all.isEmpty()) return null
        return all.firstOrNull { it.second.id !in completedLessonIds } ?: all.first()
    }

    fun progressFor(classLevel: ClassLevel, completedLessonIds: Set<String>): Pair<Int, Int> {
        val all = lessonsFor(classLevel)
        val done = all.count { it.second.id in completedLessonIds }
        return done to all.size
    }
}
