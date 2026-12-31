package com.digitalschool.app.model

/**
 * Stage 1c in-code content sample. It demonstrates the typed shape that the reviewed,
 * schema-versioned local content packs will follow when the content pipeline lands in Stage 3.
 * Lesson copy lives here as bilingual content data — never hardcoded inside composables.
 */
object LessonCatalog {

    val subjects: List<Subject> = listOf(
        Subject(
            id = "english",
            chapters = listOf(
                Chapter(
                    id = "en-counting",
                    title = LessonText(en = "Counting 1–10", ur = "گنتی ۱ سے ۱۰"),
                    lessons = listOf(
                        Lesson(
                            id = "counting-1-10",
                            title = LessonText(en = "Counting 1–10", ur = "گنتی ۱ سے ۱۰"),
                            steps = listOf(
                                Step.Teach(
                                    id = "counting-1-10-t1",
                                    caption = LessonText(
                                        en = "Let’s count with Momo: one, two, three!",
                                        ur = "آئیے مومو کے ساتھ گنیں: ایک، دو، تین!",
                                    ),
                                ),
                                Step.Pick(
                                    id = "counting-1-10-p1",
                                    prompt = LessonText(en = "Tap the number three.", ur = "تین عدد چھوئیے۔"),
                                    options = listOf(
                                        Option("1", LessonText(en = "1", ur = "۱")),
                                        Option("2", LessonText(en = "2", ur = "۲")),
                                        Option("3", LessonText(en = "3", ur = "۳")),
                                    ),
                                    correctIndex = 2,
                                    hint = LessonText(
                                        en = "Count the dots: ● ● ●",
                                        ur = "نقطے گنیں: ● ● ●",
                                    ),
                                ),
                                Step.Teach(
                                    id = "counting-1-10-t2",
                                    caption = LessonText(
                                        en = "Three dots together make a small group.",
                                        ur = "تین نقطے مل کر ایک چھوٹا گروہ بناتے ہیں۔",
                                    ),
                                ),
                                Step.Pick(
                                    id = "counting-1-10-p2",
                                    prompt = LessonText(
                                        en = "Tap the card with three dots.",
                                        ur = "تین نقطوں والا کارڈ چھوئیے۔",
                                    ),
                                    options = listOf(
                                        Option("d1", LessonText(en = "●", ur = "●")),
                                        Option("d2", LessonText(en = "● ●", ur = "● ●")),
                                        Option("d3", LessonText(en = "● ● ●", ur = "● ● ●")),
                                        Option("d4", LessonText(en = "● ● ● ●", ur = "● ● ● ●")),
                                    ),
                                    correctIndex = 2,
                                    hint = LessonText(
                                        en = "Count them one by one with Momo.",
                                        ur = "مومو کے ساتھ ایک ایک کر کے گنیں۔",
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
                Chapter(
                    id = "en-letters",
                    title = LessonText(en = "Letters A–E", ur = "حروف A–E"),
                    lessons = listOf(
                        Lesson(
                            id = "letter-a",
                            title = LessonText(en = "The letter A", ur = "حرف A"),
                            steps = listOf(
                                Step.Teach(
                                    id = "letter-a-t1",
                                    caption = LessonText(
                                        en = "This is the letter A. A is for apple.",
                                        ur = "یہ حرف اے (A) ہے۔ A سیب (apple) کے لیے۔",
                                    ),
                                ),
                                Step.Pick(
                                    id = "letter-a-p1",
                                    prompt = LessonText(en = "Tap the letter A.", ur = "حرف A چھوئیے۔"),
                                    options = listOf(
                                        Option("a", LessonText(en = "A", ur = "A")),
                                        Option("b", LessonText(en = "B", ur = "B")),
                                        Option("c", LessonText(en = "C", ur = "C")),
                                    ),
                                    correctIndex = 0,
                                    hint = LessonText(
                                        en = "A is the first letter we learn.",
                                        ur = "A سب سے پہلا حرف ہے جو ہم سیکھتے ہیں۔",
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        Subject(
            id = "urdu",
            chapters = listOf(
                Chapter(
                    id = "ur-haruf",
                    title = LessonText(en = "Recognising letters", ur = "حروف کی پہچان"),
                    lessons = listOf(
                        Lesson(
                            id = "harf-meem",
                            title = LessonText(en = "The letter Meem", ur = "حرف ”م“"),
                            steps = listOf(
                                Step.Teach(
                                    id = "harf-meem-t1",
                                    caption = LessonText(
                                        en = "This is Meem. It makes the sound ‘m’, as in fish.",
                                        ur = "یہ حرف ”م“ ہے۔ ”م“ سے مچھلی۔",
                                    ),
                                ),
                                Step.Pick(
                                    id = "harf-meem-p1",
                                    prompt = LessonText(
                                        en = "Tap the word that starts with Meem.",
                                        ur = "”م“ سے شروع ہونے والا لفظ چھوئیے۔",
                                    ),
                                    options = listOf(
                                        Option("fish", LessonText(en = "Fish", ur = "مچھلی")),
                                        Option("moon", LessonText(en = "Moon", ur = "چاند")),
                                        Option("book", LessonText(en = "Book", ur = "کتاب")),
                                    ),
                                    correctIndex = 0,
                                    hint = LessonText(
                                        en = "Fish starts with ‘m’ — look at the first letter.",
                                        ur = "مچھلی کا پہلا حرف ”م“ ہے — پہلا حرف دیکھیں۔",
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        Subject(
            id = "maths",
            chapters = listOf(
                Chapter(
                    id = "math-shapes",
                    title = LessonText(en = "Shapes around us", ur = "ہمارے ارد گرد اشکال"),
                    lessons = listOf(
                        Lesson(
                            id = "shapes-circle",
                            title = LessonText(en = "The circle", ur = "دائرہ"),
                            steps = listOf(
                                Step.Teach(
                                    id = "shapes-circle-t1",
                                    caption = LessonText(
                                        en = "A circle is round like the sun.",
                                        ur = "دائرہ گول ہوتا ہے، سورج کی طرح۔",
                                    ),
                                ),
                                Step.Pick(
                                    id = "shapes-circle-p1",
                                    prompt = LessonText(en = "Tap the circle.", ur = "دائرہ چھوئیے۔"),
                                    options = listOf(
                                        Option("circle", LessonText(en = "●", ur = "●")),
                                        Option("triangle", LessonText(en = "▲", ur = "▲")),
                                        Option("square", LessonText(en = "■", ur = "■")),
                                    ),
                                    correctIndex = 0,
                                    hint = LessonText(
                                        en = "A circle has no corners at all.",
                                        ur = "دائرے کے کوئی کونے نہیں ہوتے۔",
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
        Subject(
            id = "science",
            chapters = listOf(
                Chapter(
                    id = "sci-senses",
                    title = LessonText(en = "My senses", ur = "میرے حواس"),
                    lessons = listOf(
                        Lesson(
                            id = "senses-hearing",
                            title = LessonText(en = "Listening", ur = "سننا"),
                            steps = listOf(
                                Step.Teach(
                                    id = "senses-hearing-t1",
                                    caption = LessonText(
                                        en = "We see with our eyes and hear with our ears.",
                                        ur = "ہم آنکھوں سے دیکھتے ہیں اور کانوں سے سنتے ہیں۔",
                                    ),
                                ),
                                Step.Pick(
                                    id = "senses-hearing-p1",
                                    prompt = LessonText(
                                        en = "Which sense helps us enjoy a song?",
                                        ur = "گانا سننے میں کون سا حواس مدد دیتا ہے؟",
                                    ),
                                    options = listOf(
                                        Option("hearing", LessonText(en = "Listening", ur = "سننا")),
                                        Option("seeing", LessonText(en = "Seeing", ur = "دیکھنا")),
                                        Option("smelling", LessonText(en = "Smelling", ur = "سونگھنا")),
                                    ),
                                    correctIndex = 0,
                                    hint = LessonText(
                                        en = "We listen to songs with our ears.",
                                        ur = "ہم گانے کانوں سے سنتے ہیں۔",
                                    ),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )

    fun subjectById(id: String): Subject? = subjects.firstOrNull { it.id == id }

    fun lessonsIn(subject: Subject): Int = subject.chapters.sumOf { it.lessons.size }

    fun totalLessons(): Int = subjects.sumOf { lessonsIn(it) }

    /** The lesson featured on the child Home daily-plan card. */
    val planLesson: Lesson = subjects.first().chapters.first().lessons.first()

    fun lessonById(subjectId: String, lessonId: String): Lesson? =
        subjectById(subjectId)?.chapters?.flatMap { it.lessons }?.firstOrNull { it.id == lessonId }
}
