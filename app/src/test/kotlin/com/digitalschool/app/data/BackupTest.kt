package com.digitalschool.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {

    private fun payload(
        schemaVersion: Int = BackupCodec.SCHEMA_VERSION,
        app: String = BackupCodec.APP_ID,
        children: List<ChildDto> = listOf(ChildDto("c1", "Haroon", "NURSERY", 2, "en", 1000)),
        events: List<EventDto> = listOf(EventDto("c1", "LESSON_COMPLETED", 2000)),
        bookmarks: List<BookmarkDto> = listOf(BookmarkDto("c1", "story-1", 3)),
        attempts: List<AttemptDto> = listOf(AttemptDto("c1", "en-counting-1", "step-1", "CORRECT", 3000)),
        progress: List<ProgressDto> = listOf(ProgressDto("c1", "en-counting-1", 3000, 1, 0)),
        completions: List<CompletionDto> = listOf(CompletionDto("c1", "en-counting-1", 3000, 3, 0, 3)),
    ) = BackupPayload(schemaVersion, app, 5000, children, events, bookmarks, attempts, progress, completions)

    // ---- codec ----

    @Test
    fun `round trip keeps every field`() {
        val decoded = BackupCodec.decode(BackupCodec.encode(payload()))
        assertTrue(decoded is BackupCodec.DecodeResult.Success)
        val restored = (decoded as BackupCodec.DecodeResult.Success).payload
        assertEquals(payload(), restored)
    }

    @Test
    fun `malformed json is rejected without throwing`() {
        assertTrue(BackupCodec.decode("this is not json") is BackupCodec.DecodeResult.Malformed)
        assertTrue(BackupCodec.decode("{\"app\":123}") is BackupCodec.DecodeResult.Malformed)
        assertTrue(BackupCodec.decode("") is BackupCodec.DecodeResult.Malformed)
    }

    // ---- validator ----

    @Test
    fun `valid payload passes with no problems`() {
        assertTrue(BackupValidator.validate(payload()).isEmpty())
    }

    @Test
    fun `wrong schema version or app id is rejected`() {
        assertTrue(BackupValidator.validate(payload(schemaVersion = 2)).isNotEmpty())
        assertTrue(BackupValidator.validate(payload(app = "other-app")).isNotEmpty())
    }

    @Test
    fun `records without any children are rejected`() {
        val problems = BackupValidator.validate(payload(children = emptyList()))
        assertTrue(problems.any { it.contains("children") })
    }

    @Test
    fun `rows referencing an unknown child are rejected`() {
        val problems = BackupValidator.validate(payload(events = listOf(EventDto("ghost", "LESSON_COMPLETED", 1))))
        assertTrue(problems.any { it.contains("ghost") })
    }

    @Test
    fun `invalid child fields are rejected`() {
        val bad = listOf(
            ChildDto("c1", "", "NURSERY", 2, "en", 1000),
            ChildDto("c1", "x", "COLLEGE", 2, "en", 1000),
            ChildDto("c1", "x", "NURSERY", 2, "fr", 1000),
            ChildDto("c1", "x", "NURSERY", 99, "en", 1000),
            ChildDto("c1", "x", "NURSERY", 2, "en", -1),
        )
        bad.forEach { child ->
            val problems = BackupValidator.validate(payload(children = listOf(child)))
            assertTrue("expected problems for $child", problems.isNotEmpty())
        }
    }

    // ---- restore plan ----

    @Test
    fun `restore plan remaps every row to fresh child ids`() {
        val plan = requireNotNull(RestorePlan.build(payload()))
        assertEquals(1, plan.children.size)
        val newId = plan.children.single().id
        assertTrue(newId != "c1")
        assertEquals(newId, plan.events.single().childId)
        assertEquals(newId, plan.bookmarks.single().childId)
        assertEquals(newId, plan.attempts.single().childId)
        assertEquals(newId, plan.progress.single().childId)
        assertEquals(newId, plan.completions.single().childId)
        assertEquals(0L, plan.attempts.single().id) // Room regenerates auto ids
        assertEquals(5, plan.rowCount)
    }

    @Test
    fun `restore plan keeps original payload untouched`() {
        val original = payload()
        RestorePlan.build(original)
        assertEquals("c1", original.children.single().id)
        assertEquals("c1", original.events.single().childId)
    }

    @Test
    fun `restore plan refuses an invalid payload`() {
        assertNull(RestorePlan.build(payload(schemaVersion = 99)))
        assertNull(RestorePlan.build(payload(events = listOf(EventDto("ghost", "LESSON_COMPLETED", 1)))))
    }

    // ---- S1 strictness: enum names and timestamps (regression) ----

    @Test
    fun `unknown event type is rejected`() {
        val problems = BackupValidator.validate(payload(events = listOf(EventDto("c1", "NOT_A_REAL_EVENT", 2000))))
        assertTrue(problems.any { it.contains("unknown type") && it.contains("NOT_A_REAL_EVENT") })
    }

    @Test
    fun `every real event type is accepted`() {
        val events = AppStore.SessionEventType.entries.map { EventDto("c1", it.name, 2000) }
        assertTrue(BackupValidator.validate(payload(events = events)).isEmpty())
    }

    @Test
    fun `unknown attempt kind is rejected`() {
        val problems = BackupValidator.validate(
            payload(attempts = listOf(AttemptDto("c1", "en-counting-1", "step-1", "MAYBE", 3000))),
        )
        assertTrue(problems.any { it.contains("unknown kind") && it.contains("MAYBE") })
    }

    @Test
    fun `non-positive timestamps are rejected everywhere`() {
        assertTrue(BackupValidator.validate(payload(events = listOf(EventDto("c1", "LESSON_COMPLETED", 0)))).any { it.contains("invalid atMillis") })
        assertTrue(BackupValidator.validate(payload(events = listOf(EventDto("c1", "LESSON_COMPLETED", -5)))).any { it.contains("invalid atMillis") })
        assertTrue(
            BackupValidator.validate(payload(attempts = listOf(AttemptDto("c1", "en-counting-1", "step-1", "CORRECT", 0))))
                .any { it.contains("invalid atMillis") },
        )
        assertTrue(
            BackupValidator.validate(payload(progress = listOf(ProgressDto("c1", "en-counting-1", 0, 1, 0))))
                .any { it.contains("invalid completedAtMillis") },
        )
        assertTrue(
            BackupValidator.validate(payload(completions = listOf(CompletionDto("c1", "en-counting-1", -1, 3, 0, 3))))
                .any { it.contains("invalid completedAtMillis") },
        )
    }

    @Test
    fun `invalid exportedAtMillis is rejected`() {
        val bad = payload().copy(exportedAtMillis = 0)
        assertTrue(BackupValidator.validate(bad).any { it.contains("exportedAtMillis") })
        val badNegative = payload().copy(exportedAtMillis = -100)
        assertTrue(BackupValidator.validate(badNegative).any { it.contains("exportedAtMillis") })
    }

    @Test
    fun `restore plan refuses unknown event types and bad timestamps`() {
        assertNull(RestorePlan.build(payload(events = listOf(EventDto("c1", "BOGUS", 2000)))))
        assertNull(RestorePlan.build(payload(attempts = listOf(AttemptDto("c1", "l", "s", "BOGUS", 3000)))))
        assertNull(RestorePlan.build(payload().copy(exportedAtMillis = 0)))
    }
}
