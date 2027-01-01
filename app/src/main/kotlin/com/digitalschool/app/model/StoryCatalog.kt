package com.digitalschool.app.model

/** Simple geometric art per story page, drawn originally in Compose (no bitmap assets needed). */
enum class StoryArt { CARROT, HEAVY, FRIENDS, SHARE, CHICK, SEARCH, HOME, HUG }

data class StoryPage(val text: LessonText, val art: StoryArt)

data class Story(val id: String, val title: LessonText, val pages: List<StoryPage>)

/** Original reviewed sample stories. The reviewed story pipeline arrives with content packs in Stage 3. */
object StoryCatalog {

    val stories: List<Story> = listOf(
        Story(
            id = "momo-carrot",
            title = LessonText(en = "Momo and the carrot", ur = "مومو اور گاجر"),
            pages = listOf(
                StoryPage(
                    LessonText(
                        en = "Momo the bunny found a big orange carrot in the garden.",
                        ur = "خرگوش مومو کو باغ میں ایک بڑی نارنجی گاجر ملی۔",
                    ),
                    StoryArt.CARROT,
                ),
                StoryPage(
                    LessonText(
                        en = "The carrot was too heavy to carry alone.",
                        ur = "گاجر اکیلے اٹھانے سے بھاری تھی۔",
                    ),
                    StoryArt.HEAVY,
                ),
                StoryPage(
                    LessonText(
                        en = "Kiki the lion cub came to help. Together they pulled and pulled!",
                        ur = "شیر کا بچہ کیکی مدد کو آیا۔ دونوں نے مل کر زور لگایا!",
                    ),
                    StoryArt.FRIENDS,
                ),
                StoryPage(
                    LessonText(
                        en = "They shared the carrot and it tasted even better.",
                        ur = "دونوں نے گاجر میں حصہ ڈالا — ذائقہ اور بھی میٹھا لگا۔",
                    ),
                    StoryArt.SHARE,
                ),
            ),
        ),
        Story(
            id = "little-chick",
            title = LessonText(en = "The little chick", ur = "ننھا چوزہ"),
            pages = listOf(
                StoryPage(
                    LessonText(
                        en = "A little chick hatched from its egg. Cheep, cheep!",
                        ur = "ایک ننھے چوزے نے انڈے سے باہر آ کر چیوں چیوں کی۔",
                    ),
                    StoryArt.CHICK,
                ),
                StoryPage(
                    LessonText(
                        en = "The chick looked everywhere for its mother.",
                        ur = "چوزہ اپنی امیں کو ہر طرف ڈھوننے لگا۔",
                    ),
                    StoryArt.SEARCH,
                ),
                StoryPage(
                    LessonText(
                        en = "Mother hen was near the courtyard, calling softly.",
                        ur = "مرغی امیں آنگن کے پاس تھی اور نرم آواز میں پکار رہی تھی۔",
                    ),
                    StoryArt.HOME,
                ),
                StoryPage(
                    LessonText(
                        en = "They cuddled under the warm sun. Home is best!",
                        ur = "دونوں دھوپ میں لپٹ گئے۔ اپنا گھر سب سے اچھا!",
                    ),
                    StoryArt.HUG,
                ),
            ),
        ),
    )

    fun byId(id: String): Story? = stories.firstOrNull { it.id == id }
}
