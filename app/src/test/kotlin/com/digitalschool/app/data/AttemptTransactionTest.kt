package com.digitalschool.app.data

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Attempts + derived progress must be written in ONE transaction: counts can never be
 * half-written, progress upserts on re-completion, and everything is child-scoped.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AttemptTransactionTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun child(id: String) = ChildEntity(
        id = id, nickname = id, classLevel = "NURSERY", avatarIndex = 0,
        lessonLanguage = "en", createdAtMillis = System.currentTimeMillis(),
    )

    private fun attempts(childId: String, lessonId: String, vararg kinds: String) =
        kinds.map { AttemptEntity(childId = childId, lessonId = lessonId, stepId = "step", kind = it, atMillis = 42L) }

    @Test
    fun `completion writes attempts and progress together`() = runBlocking {
        db.childDao().insert(child("a"))
        db.attemptDao().recordCompletion(
            attempts = attempts("a", "lesson-1", "RETRY", "CORRECT", "CORRECT"),
            progress = LessonProgressEntity("a", "lesson-1", completedAtMillis = 42L, attemptsCount = 3, skipCount = 0),
        )
        assertEquals(1, db.attemptDao().observeCompletedLessonIds("a").first().size)
        assertEquals(3, db.attemptDao().attemptsForChild("a"))
    }

    @Test
    fun `re-completion appends attempts and upserts progress without duplicates`() = runBlocking {
        db.childDao().insert(child("a"))
        db.attemptDao().recordCompletion(
            attempts("a", "l1", "CORRECT"),
            LessonProgressEntity("a", "l1", 1L, 1, 0),
        )
        db.attemptDao().recordCompletion(
            attempts("a", "l1", "CORRECT", "SKIP", "CORRECT"),
            LessonProgressEntity("a", "l1", 2L, 3, 1),
        )
        val completed = db.attemptDao().observeCompletedLessonIds("a").first()
        assertEquals(1, completed.size)
        assertEquals(4, db.attemptDao().attemptsForChild("a"))
    }

    @Test
    fun `progress and attempts are isolated per child`() = runBlocking {
        db.childDao().insert(child("a"))
        db.childDao().insert(child("b"))
        db.attemptDao().recordCompletion(attempts("a", "l1", "CORRECT"), LessonProgressEntity("a", "l1", 1L, 1, 0))
        assertTrue(db.attemptDao().observeCompletedLessonIds("b").first().isEmpty())
        assertEquals(0, db.attemptDao().attemptsForChild("b"))
        assertEquals(1, db.attemptDao().observeCompletedLessonIds("a").first().size)
    }

    @Test
    fun `deleting the child cascades attempts and progress`() = runBlocking {
        db.childDao().insert(child("a"))
        db.attemptDao().recordCompletion(
            attempts("a", "l1", "CORRECT", "SKIP"),
            LessonProgressEntity("a", "l1", 1L, 2, 1),
        )
        db.childDao().delete("a")
        assertEquals(0, db.attemptDao().attemptsForChild("a"))
        assertTrue(db.attemptDao().observeCompletedLessonIds("a").first().isEmpty())
    }

    @Test
    fun `one transaction writes attempts, progress and completion history together`() = runBlocking {
        db.childDao().insert(child("a"))
        db.withTransaction {
            db.attemptDao().insertAttempts(
                attempts("a", "l1", "RETRY", "CORRECT"),
            )
            db.attemptDao().upsertProgress(LessonProgressEntity("a", "l1", 42L, 2, 0))
            db.completionDao().insert(
                CompletionEntity(childId = "a", lessonId = "l1", completedAtMillis = 42L, attemptsCount = 2, skipCount = 0, stepCount = 2),
            )
        }
        assertEquals(2, db.attemptDao().attemptsForChild("a"))
        assertEquals(1, db.attemptDao().observeCompletedLessonIds("a").first().size)
        val completions = db.completionDao().observeForChild("a").first()
        assertEquals(1, completions.size)
        assertEquals(2, completions.first().stepCount)
    }

    @Test
    fun `completion history cascades on child delete`() = runBlocking {
        db.childDao().insert(child("a"))
        db.completionDao().insert(
            CompletionEntity(childId = "a", lessonId = "l1", completedAtMillis = 1L, attemptsCount = 1, skipCount = 0, stepCount = 1),
        )
        db.childDao().delete("a")
        assertTrue(db.completionDao().observeForChild("a").first().isEmpty())
    }
}
