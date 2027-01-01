package com.digitalschool.app.engine

import com.digitalschool.app.data.PackChapterDto
import com.digitalschool.app.data.PackDto
import com.digitalschool.app.data.PackLessonDto
import com.digitalschool.app.data.PackOptionDto
import com.digitalschool.app.data.PackStepDto
import com.digitalschool.app.data.PackSubjectDto
import com.digitalschool.app.data.PackTextDto
import org.junit.Assert.assertTrue
import org.junit.Test

class PackValidatorTest {

    private val text = PackTextDto(en = "Hello", ur = "سلام")

    private fun validPick(id: String) = PackStepDto(
        type = "pick", id = id, prompt = text,
        options = listOf(PackOptionDto("a", text), PackOptionDto("b", text)),
        correctIndex = 0, hint = text,
    )

    private fun validPack(): PackDto = PackDto(
        schemaVersion = 1,
        packId = "test-pack",
        subjects = listOf(
            PackSubjectDto(
                id = "s1",
                chapters = listOf(
                    PackChapterDto(
                        id = "c1",
                        title = text,
                        lessons = listOf(
                            PackLessonDto(
                                id = "l1", title = text, classes = listOf("NURSERY"),
                                steps = listOf(PackStepDto(type = "teach", id = "t1", caption = text), validPick("p1")),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )

    private fun assertHas(problems: List<PackValidator.Problem>, needle: String) {
        assertTrue(
            "Expected a problem containing '$needle' but got: $problems",
            problems.any { it.message.contains(needle) },
        )
    }

    @Test
    fun `valid pack has no problems`() {
        assertTrue(PackValidator.validate(validPack()).isEmpty())
    }

    @Test
    fun `unsupported schema version is rejected`() {
        assertHas(PackValidator.validate(validPack().copy(schemaVersion = 99)), "schemaVersion")
    }

    @Test
    fun `unknown class level is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { subject ->
                subject.copy(chapters = subject.chapters.map { chapter ->
                    chapter.copy(lessons = chapter.lessons.map { it.copy(classes = listOf("UNIVERSITY")) })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "Unknown class level")
    }

    @Test
    fun `missing urdu text is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { s ->
                s.copy(chapters = s.chapters.map { c ->
                    c.copy(lessons = c.lessons.map { l ->
                        l.copy(title = PackTextDto(en = "Only English", ur = " "))
                    })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "missing Urdu text")
    }

    @Test
    fun `out of range correct index is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { s ->
                s.copy(chapters = s.chapters.map { c ->
                    c.copy(lessons = c.lessons.map { l ->
                        l.copy(steps = listOf(validPick("p1").copy(correctIndex = 5)))
                    })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "correctIndex")
    }

    @Test
    fun `single option pick is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { s ->
                s.copy(chapters = s.chapters.map { c ->
                    c.copy(lessons = c.lessons.map { l ->
                        l.copy(steps = listOf(validPick("p1").copy(options = listOf(PackOptionDto("a", text)))))
                    })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "fewer than 2")
    }

    @Test
    fun `duplicate lesson ids across subjects are rejected`() {
        val base = validPack()
        val duplicated = base.copy(subjects = base.subjects + base.subjects)
        assertHas(PackValidator.validate(duplicated), "Duplicate subject id")
    }

    @Test
    fun `unknown step type is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { s ->
                s.copy(chapters = s.chapters.map { c ->
                    c.copy(lessons = c.lessons.map { l ->
                        l.copy(steps = listOf(PackStepDto(type = "hypnosis", id = "s1")))
                    })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "Unknown step type")
    }

    @Test
    fun `lesson without class levels is rejected`() {
        val pack = validPack().copy(
            subjects = validPack().subjects.map { s ->
                s.copy(chapters = s.chapters.map { c ->
                    c.copy(lessons = c.lessons.map { it.copy(classes = emptyList()) })
                })
            },
        )
        assertHas(PackValidator.validate(pack), "No class levels")
    }
}
