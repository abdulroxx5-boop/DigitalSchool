package com.digitalschool.app.data

import com.digitalschool.app.audio.NarrationRegistry
import com.digitalschool.app.util.RepoFiles
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The content-growth batch of ledger R7, guarded on the JVM.
 *
 * It exists because of what the packs used to be: 45 of the shipped 303 lessons were generated
 * "Review: …" padding that reused another lesson's text under a new id, invented only so the
 * generator could hit its own lesson-count target. That is a number, not content, so this test
 * keeps it from coming back and pins what replaced it — 55 authored lessons across 12 new
 * chapters, each of them narrated in both languages.
 *
 * The packs are read as shipped assets (the same files the app loads), not as a fixture copy.
 */
class ContentGrowthTest {

    private val json = Json { ignoreUnknownKeys = true }

    /** Every lesson of the growth batch, by chapter title, so a dropped chapter fails loudly. */
    private val growthChapters = listOf(
        "Animals Around Us",
        "Our Neighbourhood",
        "Helping at Home",
        "Road Safety",
        "Community Helpers",
        "Action Rhymes",
        "Living and Non-Living",
        "Everyday Duas",
        "Tanween Sounds",
        "Mouse and Keyboard",
        "Lines and Shapes",
        "Transport Around Us",
        // batch 2
        "Describing Words",
        "Ginti: Ek se Das",
        "Compare and Measure",
        "Water and Air",
        "Cities and Places",
        "The Five Pillars",
        "Sukoon",
        "Patterns",
        "Drawing on the Computer",
        "Plants Around Us",
        "Feeling Words",
        "Listening Well",
        // batch 3
        "Rhyming Words",
        "Sawal Jawab",
        "Little Story Sums",
        "Animal Homes",
        "Rooms in My Home",
        "Trying Again",
        "Town and Village",
        "Rest and Sleep",
        "Bedtime Rhymes",
        "Drawing a Face",
        "Computer Care and Safety",
        "Voice and Volume",
        "Wuzu Step by Step",
        // batch 4
        "Sound Starters",
        "Opposite Words",
        "Urdu Letter Names",
        "Ghar Ke Lafz",
        "Numbers 11 to 20",
        "Sorting and Groups",
        "Weather and Seasons",
        "Kindness to Parents",
        "Cut and Paste Craft",
        "First Words on the Keyboard",
        "My Country Pakistan",
        "Counting Rhymes",
        "Food Groups",
        "Please, Sorry, Thank You",
    )

    private fun packs(): List<JsonObject> =
        packFiles().map { json.parseToJsonElement(it.readText()).jsonObject }

    private fun packFiles(): List<File> = (1..15).map { index ->
        RepoFiles.find("app/src/main/assets/packs/core-en-ur-v$index.json")
    }

    private fun lessons(pack: JsonObject): List<JsonObject> =
        pack["subjects"]!!.jsonArray.flatMap { subject ->
            subject.jsonObject["chapters"]!!.jsonArray.flatMap { chapter ->
                chapter.jsonObject["lessons"]!!.jsonArray.map { it.jsonObject }
            }
        }

    @Test
    fun `no shipped lesson is generated padding`() {
        val padded = mutableListOf<String>()
        for (pack in packs()) {
            for (lesson in lessons(pack)) {
                val id = lesson["id"]!!.jsonPrimitive.content
                val title = lesson["title"]!!.jsonObject["en"]!!.jsonPrimitive.content
                if (id.contains("-review-") || title.startsWith("Review:")) padded += id
            }
        }
        assertTrue(
            "generated review padding is back in the packs ($padded). Content grows by writing " +
                "lessons in tools/content-gen/extra-content.mjs, never by renaming existing ones.",
            padded.isEmpty(),
        )
    }

    @Test
    fun `the shipped floor of authored lessons holds`() {
        val total = packs().sumOf { lessons(it).size }
        assertTrue("expected at least 484 authored lessons, found $total", total >= 484)
    }

    @Test
    fun `every chapter of the growth batch ships`() {
        val titles = packs().flatMap { pack ->
            pack["subjects"]!!.jsonArray.flatMap { subject ->
                subject.jsonObject["chapters"]!!.jsonArray.map {
                    it.jsonObject["title"]!!.jsonObject["en"]!!.jsonPrimitive.content
                }
            }
        }.toSet()
        val missing = growthChapters.filterNot { it in titles }
        assertTrue("chapters missing from the shipped packs: $missing", missing.isEmpty())
    }

    @Test
    fun `every lesson teaches something and then asks something`() {
        val broken = mutableListOf<String>()
        for (pack in packs()) {
            for (lesson in lessons(pack)) {
                val types = lesson["steps"]!!.jsonArray.map { it.jsonObject["type"]!!.jsonPrimitive.content }
                if (!types.contains("teach") || !types.contains("pick")) {
                    broken += "${lesson["id"]!!.jsonPrimitive.content} -> $types"
                }
            }
        }
        assertTrue("lessons without a teach + pick pair: $broken", broken.isEmpty())
    }

    @Test
    fun `the growth batch is narrated in both languages`() {
        NarrationRegistry.seedRegistry()
        val chapters = packs().flatMap { pack ->
            pack["subjects"]!!.jsonArray.flatMap { subject ->
                subject.jsonObject["chapters"]!!.jsonArray.map { it.jsonObject to pack }
            }
        }.filter { (chapter, _) ->
            chapter["title"]!!.jsonObject["en"]!!.jsonPrimitive.content in growthChapters
        }
        assertTrue("the growth chapters were not found at all", chapters.isNotEmpty())

        val unrated = mutableListOf<String>()
        for ((chapter, _) in chapters) {
            for (lesson in chapter["lessons"]!!.jsonArray.map { it.jsonObject }) {
                val teach = lesson["steps"]!!.jsonArray
                    .map { it.jsonObject }
                    .first { it["type"]!!.jsonPrimitive.content == "teach" }
                val caption = teach["caption"]!!.jsonObject
                for (language in listOf("en", "ur")) {
                    val text = caption[language]!!.jsonPrimitive.content
                    val entry = NarrationRegistry.entryFor(text, language)
                    if (entry == null) {
                        unrated += "${language}: $text"
                    } else {
                        val clip = RepoFiles.find("app/src/main/assets/${entry.asset}")
                        if (!clip.exists() || clip.length() == 0L) unrated += "missing clip ${entry.asset}"
                    }
                }
            }
        }
        assertTrue("growth lessons without a registered, present clip: $unrated", unrated.isEmpty())
    }
}
