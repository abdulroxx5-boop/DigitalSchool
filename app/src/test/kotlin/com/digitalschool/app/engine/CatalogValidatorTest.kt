package com.digitalschool.app.engine

import com.digitalschool.app.model.Chapter
import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.Option
import com.digitalschool.app.model.Step
import com.digitalschool.app.model.Subject
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogValidatorTest {

    // The shipped catalog is validated by PackLoaderTest (pack gate). Here we test the
    // domain-model rules themselves with hand-built subjects.

    @Test
    fun `valid subject list passes`() {
        val subjects = listOf(
            Subject(
                id = "s",
                chapters = listOf(
                    Chapter(
                        id = "c",
                        title = LessonText("Chapter", "باب"),
                        lessons = listOf(
                            Lesson(
                                id = "l",
                                title = LessonText("Lesson", "سبق"),
                                steps = listOf(Step.Teach("t", LessonText("Hi", "سلام"))),
                            ),
                        ),
                    ),
                ),
            ),
        )
        assertTrue(CatalogValidator.validate(subjects).isEmpty())
    }

    @Test
    fun `invalid pick step is reported`() {
        val bad = Subject(
            id = "bad",
            chapters = listOf(
                Chapter(
                    id = "c1",
                    title = LessonText("Chapter", "باب"),
                    lessons = listOf(
                        Lesson(
                            id = "l1",
                            title = LessonText("Lesson", "سبق"),
                            steps = listOf(
                                Step.Pick(
                                    "p1",
                                    prompt = LessonText("Prompt", "سوال"),
                                    options = listOf(Option("only", LessonText("a", "a"))),
                                    correctIndex = 5,
                                    hint = LessonText("Hint", "اشارہ"),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )
        val problems = CatalogValidator.validate(listOf(bad))
        assertTrue(problems.any { it.message.contains("correctIndex") })
        assertTrue(problems.any { it.message.contains("fewer than 2") })
    }

    @Test
    fun `duplicate lesson ids are reported`() {
        fun subjectWith(id: String) = Subject(
            id = id,
            chapters = listOf(
                Chapter(
                    id = "c-$id",
                    title = LessonText("Chapter", "باب"),
                    lessons = listOf(
                        Lesson(
                            id = "shared-lesson",
                            title = LessonText("Lesson", "سبق"),
                            steps = listOf(Step.Teach("t", LessonText("Hi", "سلام"))),
                        ),
                    ),
                ),
            ),
        )
        val problems = CatalogValidator.validate(listOf(subjectWith("s1"), subjectWith("s2")))
        assertTrue(problems.any { it.message.contains("Duplicate lesson id") })
    }

    @Test
    fun `missing urdu text is reported`() {
        val bad = Subject(
            id = "s",
            chapters = listOf(
                Chapter(
                    id = "c",
                    title = LessonText("Chapter", "باب"),
                    lessons = listOf(
                        Lesson(
                            id = "l",
                            title = LessonText("Lesson", "سبق"),
                            steps = listOf(Step.Teach("t", LessonText(en = "English only", ur = " "))),
                        ),
                    ),
                ),
            ),
        )
        val problems = CatalogValidator.validate(listOf(bad))
        assertTrue(problems.any { it.message.contains("missing Urdu text") })
    }
}
