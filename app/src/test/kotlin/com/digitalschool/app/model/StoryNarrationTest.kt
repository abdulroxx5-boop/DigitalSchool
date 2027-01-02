package com.digitalschool.app.model

import com.digitalschool.app.audio.NarrationRegistry
import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * Story narration contract (docs/REMAINING_WORK.md R3).
 *
 * The story reader speaks one page per screen, so *every* page of every bundled story needs
 * its own exact-text clip in both languages. A page without a clip is a visible defect: the
 * reader swaps its banner to "no bundled narration clip for this line yet" instead of reading
 * the page, which is exactly what this test stops from coming back.
 *
 * Plain JVM test — [NarrationRegistry] and [StoryCatalog] are pure Kotlin, and the clip files
 * are checked on disk through [RepoFiles]. CI's `verify_narration.py` ST-1 check enforces the
 * same contract from the other side (Kotlin source ↔ assets on disk).
 */
class StoryNarrationTest {

    private val languages = listOf("en", "ur")

    @Before
    fun seed() {
        NarrationRegistry.seedRegistry()
    }

    /** (story, page index, page) for every page of every bundled story. */
    private fun pages(): List<Triple<Story, Int, StoryPage>> =
        StoryCatalog.stories.flatMap { story ->
            story.pages.mapIndexed { index, page -> Triple(story, index, page) }
        }

    @Test
    fun `the shipped story catalogue is two four-page stories`() {
        assertEquals(2, StoryCatalog.stories.size)
        assertEquals(8, pages().size)
        assertTrue(StoryCatalog.stories.all { it.pages.size == 4 })
    }

    @Test
    fun `every story page line is registered in both languages`() {
        val unregistered = pages()
            .flatMap { (story, index, page) ->
                languages.filterNot { NarrationRegistry.hasClip(page.text.forLanguage(it), it) }
                    .map { language -> "${story.id} page ${index + 1} ($language)" }
            }
        assertEquals(
            "story pages without a narration entry: $unregistered",
            emptyList<String>(),
            unregistered,
        )
    }

    @Test
    fun `each story page has its own clip in its own language folder`() {
        val assets = mutableSetOf<String>()
        pages().forEach { (story, index, page) ->
            languages.forEach { language ->
                val entry = NarrationRegistry.entryFor(page.text.forLanguage(language), language)
                assertNotNull("${story.id} page ${index + 1} has no $language entry", entry)
                val asset = entry!!.asset
                assertTrue("$asset must live under /$language/", asset.contains("/$language/"))
                assertTrue("$asset must be a story clip", asset.startsWith("audio/narration/$language/story_"))
                assertTrue("$asset must name the story", asset.contains(story.id.replace('-', '_')))
                assertTrue(
                    "$asset must name page ${index + 1}",
                    asset.contains("page_${index + 1}.mp3"),
                )
                assets += asset
            }
        }
        // one clip per page per language — no page may borrow another page's audio
        assertEquals(pages().size * languages.size, assets.size)
    }

    @Test
    fun `story clips are bundled as real MP3 containers`() {
        val storyAssets = NarrationRegistry.allEntries()
            .filter { it.asset.contains("/story_") }
            .map { it.asset }
        assertEquals("16 story clips expected (8 pages x 2 languages)", 16, storyAssets.size)
        storyAssets.forEach { asset ->
            val file: File = RepoFiles.find("app/src/main/assets/$asset")
            assertTrue("$file is empty", file.length() > 0)
            val head = file.readBytes().take(3).toByteArray()
            val isId3 = head.size == 3 &&
                head[0] == 'I'.code.toByte() && head[1] == 'D'.code.toByte() && head[2] == '3'.code.toByte()
            val isMpegSync = head.size >= 2 && head[0] == 0xFF.toByte() && (head[1].toInt() and 0xE0) == 0xE0
            assertTrue("$file is not an MP3 container", isId3 || isMpegSync)
        }
    }

    @Test
    fun `story lines are registered exactly once per language`() {
        val storyKeys = pages()
            .flatMap { (_, _, page) -> languages.map { language -> page.text.forLanguage(language).trim() to language } }
            .toSet()
        val matches = NarrationRegistry.allEntries()
            .filter { storyKeys.contains(it.text.trim() to it.language) }
        assertEquals(
            "story lines registered more than once per language: ${matches.map { it.asset }}",
            pages().size * languages.size,
            matches.size,
        )
    }
}
