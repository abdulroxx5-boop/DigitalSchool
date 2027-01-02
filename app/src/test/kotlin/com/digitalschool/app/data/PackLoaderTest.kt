package com.digitalschool.app.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.model.ClassLevel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The SHIPPED pack must always load and validate — this is the build gate for content. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class PackLoaderTest {

    @Test
    fun `shipped pack loads and validates`() = runBlocking {
        val result = PackLoader.loadFromAssets(ApplicationProvider.getApplicationContext())
        assertTrue("Shipped pack failed to load: $result", result is PackLoader.LoadResult.Success)
        result as PackLoader.LoadResult.Success
        assertEquals(15, result.packIds.size)
        assertEquals(15, result.subjects.size)
        // The pack is content that grows — assert a floor instead of an exact count. Since the
        // R7 batch this floor is all-authored: the generated "Review:" padding is gone (see
        // ContentGrowthTest), so a drop here means real lessons were removed.
        val totalLessons = LessonCatalogFacade.totalLessons(result.subjects)
        assertTrue(
            "Pack should carry at least 425 authored lessons (found $totalLessons)",
            totalLessons >= 425,
        )
    }

    @Test
    fun `shipped pack lessons all carry valid class levels`() = runBlocking {
        val result = PackLoader.loadFromAssets(ApplicationProvider.getApplicationContext()) as PackLoader.LoadResult.Success
        val lessons = result.subjects.flatMap { it.chapters }.flatMap { it.lessons }
        assertTrue(lessons.isNotEmpty())
        lessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} has no classes", lesson.classes.isNotEmpty())
            lesson.classes.forEach { level ->
                assertTrue("Lesson ${lesson.id} has invalid class $level", level in ClassLevel.entries)
            }
        }
    }

    @Test
    fun `unparseable json reports honest failure`() {
        val result = PackLoader.parse("this is not json")
        assertTrue(result is PackLoader.LoadResult.Invalid)
    }

    /** Small helper so tests avoid depending on the UI-facing facade. */
    private object LessonCatalogFacade {
        fun totalLessons(subjects: List<com.digitalschool.app.model.Subject>): Int =
            subjects.sumOf { s -> s.chapters.sumOf { c -> c.lessons.size } }
    }
}
