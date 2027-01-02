package com.digitalschool.app.ui.screens

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * S2 regression: StoryReaderScreen emitted the audio-status banner as a sibling BEFORE its
 * Column, so inside the landscape frame's Box it sat outside the scrolling, padded page
 * column (overlaid at the deck edge instead of flowing with the content). The banner must be
 * composed inside the Column. This is a layout-structure guard (the same style as
 * LandscapeManifestTest's source assertions): the banner block must appear after the
 * reader Column opens and before its page content.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class StoryReaderLayoutTest {

    private val readerSource: String by lazy {
        val whole = RepoFiles.find(
            "app/src/main/kotlin/com/digitalschool/app/ui/screens/StoriesScreens.kt",
        ).readText()
        val start = whole.indexOf("fun StoryReaderScreen")
        val end = whole.indexOf("fun StoryArtFigure")
        assertTrue("StoryReaderScreen not found", start >= 0)
        assertTrue("StoryArtFigure not found after reader", end > start)
        whole.substring(start, end)
    }

    @Test
    fun audioBannerIsInsideTheColumn() {
        val columnAt = readerSource.indexOf("Column(")
        val bannerAt = readerSource.indexOf("R.string.audio_note")
        val contentAt = readerSource.indexOf("ProgressDots(")
        assertTrue("reader Column not found", columnAt >= 0)
        assertTrue("audio banner not found in reader", bannerAt >= 0)
        assertTrue(
            "banner must be composed inside the Column (after it opens, before page content)",
            bannerAt > columnAt && bannerAt < contentAt,
        )
    }

    @Test
    fun bannerIsComposedExactlyOnceInTheReader() {
        val occurrences = Regex("R\\.string\\.audio_note").findAll(readerSource).count()
        assertTrue("expected exactly one audio_note banner in the reader, found $occurrences", occurrences == 1)
    }
}
