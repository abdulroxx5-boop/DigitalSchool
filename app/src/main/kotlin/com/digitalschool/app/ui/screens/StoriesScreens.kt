package com.digitalschool.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.audio.NarrationPlayer
import com.digitalschool.app.audio.NarrationRegistry
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.Story
import com.digitalschool.app.model.StoryArt
import com.digitalschool.app.model.StoryCatalog
import com.digitalschool.app.ui.components.CaptionBubble
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.components.ProgressDots
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber
import androidx.compose.ui.platform.LocalContext

@Composable
fun StoriesShelfScreen(onOpenStory: (String) -> Unit, onBack: () -> Unit) {
    DsLandscapeFrame {
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.stories_title))
            }
            StoryCatalog.stories.forEach { story ->
                ClayListCard(onClick = { onOpenStory(story.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        StoryArtFigure(art = story.pages.first().art, modifier = Modifier.size(64.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = story.title.forLanguage(lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.story_page_of, localizeNumber(story.pages.size, lang), localizeNumber(story.pages.size, lang)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.story_resume_note))
        }
    }
}

@Composable
fun StoryReaderScreen(storyId: String, onBack: () -> Unit) {
    DsLandscapeFrame {
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val story: Story? = StoryCatalog.byId(storyId)

        var recorded by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            if (!recorded) {
                AppStore.recordEvent(AppStore.SessionEventType.STORY_OPENED)
                recorded = true
            }
        }

        if (story == null) {
            LessonMissingContent(onBack = onBack)
            return@DsLandscapeFrame
        }

        var page by rememberSaveable(storyId) { mutableIntStateOf(AppStore.bookmarkFor(AppStore.currentChild?.id, storyId)) }
        val totalPages = story.pages.size
        val safePage = page.coerceIn(0, totalPages - 1)
        if (page != safePage) page = safePage

        LaunchedEffect(safePage) { AppStore.setBookmark(AppStore.currentChild?.id, storyId, safePage) }

        // Bundled-clip narration: the storyteller reads the page; captions always remain.
        // Focus releases on pause or exit so nothing plays over other apps or in background.
        val context = LocalContext.current
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        val narrationKey = "story-$storyId"
        var narrationMissing by rememberSaveable { mutableStateOf(false) }
        var narrationPlaying by rememberSaveable { mutableStateOf(false) }

        DisposableEffect(lifecycleOwner, narrationKey) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                    NarrationPlayer.stop(narrationKey)
                    narrationPlaying = false
                }
            }
            lifecycleOwner?.lifecycle?.addObserver(observer)
            onDispose {
                lifecycleOwner?.lifecycle?.removeObserver(observer)
                NarrationPlayer.stop(narrationKey)
            }
        }

        val pageText = story.pages[safePage].text.forLanguage(lang)
        LaunchedEffect(safePage, lang) {
            narrationPlaying = false
            narrationMissing = false
            val result = NarrationPlayer.play(
                context = context,
                key = narrationKey,
                text = pageText,
                language = lang,
                onLineStart = { narrationPlaying = true },
                onComplete = { narrationPlaying = false },
                onError = { narrationMissing = true; narrationPlaying = false },
            )
            narrationMissing = narrationMissing || result.missing
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                Text(
                    text = story.title.forLanguage(lang),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
            }
            // Inside the Column: the banner scrolls and pads with the page like every other
            // element, instead of sitting as a sibling the deck overlays at the top.
            if (narrationMissing) {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_missing_note))
            } else {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_note))
            }
            ProgressDots(
                total = totalPages,
                current = safePage + 1,
                progressDescription = stringResource(R.string.story_page_of, localizeNumber(safePage + 1, lang), localizeNumber(totalPages, lang)),
            )
            StoryArtFigure(art = story.pages[safePage].art, modifier = Modifier.fillMaxWidth().height(160.dp))
            CaptionBubble(
                speaker = stringResource(R.string.caption_speaker),
                text = story.pages[safePage].text.forLanguage(lang),
            )
            if (safePage == totalPages - 1) {
                MomoFigure(pose = MomoPose.CELEBRATE, size = 96.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(
                    text = stringResource(R.string.story_the_end),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                )
                ChildActionButton(
                    text = stringResource(R.string.story_read_again),
                    onClick = { page = 0 },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                    QuietButton(
                        text = stringResource(R.string.story_prev),
                        onClick = { if (safePage > 0) page = safePage - 1 },
                        enabled = safePage > 0,
                        modifier = Modifier.weight(1f),
                    )
                    ChildActionButton(
                        text = stringResource(R.string.story_next),
                        onClick = { page = (safePage + 1).coerceAtMost(totalPages - 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Original geometric page art (no bitmap assets; decorative for screen readers). */
@Composable
fun StoryArtFigure(art: StoryArt, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(color = DsColor.PrimaryContainer, size = Size(w, h), cornerRadius = CornerRadius(w * 0.06f, w * 0.06f))
        fun circle(cx: Float, cy: Float, r: Float, color: Color) = drawCircle(color, r, Offset(cx * w, cy * h))
        when (art) {
            StoryArt.CARROT -> {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.36f, h * 0.3f); lineTo(w * 0.64f, h * 0.3f); lineTo(w * 0.5f, h * 0.82f); close()
                }
                drawPath(path, DsColor.MangoDeep)
                drawLine(DsColor.Leaf, Offset(w * 0.46f, h * 0.3f), Offset(w * 0.42f, h * 0.12f), h * 0.03f)
                drawLine(DsColor.Leaf, Offset(w * 0.54f, h * 0.3f), Offset(w * 0.58f, h * 0.12f), h * 0.03f)
            }
            StoryArt.HEAVY -> {
                circle(0.5f, 0.55f, 0.2f, DsColor.MangoDeep)
                circle(0.24f, 0.62f, 0.1f, DsColor.Fur)
                drawLine(DsColor.Ink, Offset(w * 0.26f, h * 0.42f), Offset(w * 0.36f, h * 0.5f), h * 0.02f)
            }
            StoryArt.FRIENDS -> {
                circle(0.36f, 0.5f, 0.16f, DsColor.Fur)
                circle(0.64f, 0.5f, 0.16f, DsColor.Mango)
                circle(0.36f, 0.46f, 0.02f, DsColor.Ink)
                circle(0.64f, 0.46f, 0.02f, DsColor.Ink)
            }
            StoryArt.SHARE -> {
                circle(0.5f, 0.5f, 0.22f, DsColor.MangoDeep)
                drawCircle(DsColor.PrimaryContainer, 0.22f * w, Offset(w * 0.5f, h * 0.5f))
                circle(0.42f, 0.5f, 0.15f, DsColor.MangoDeep)
                circle(0.6f, 0.5f, 0.14f, DsColor.MangoDeep)
            }
            StoryArt.CHICK -> {
                circle(0.5f, 0.52f, 0.16f, DsColor.Mango)
                circle(0.44f, 0.47f, 0.02f, DsColor.Ink)
                circle(0.56f, 0.47f, 0.02f, DsColor.Ink)
                circle(0.5f, 0.32f, 0.14f, Color(0xFFFFFDF7))
            }
            StoryArt.SEARCH -> {
                circle(0.3f, 0.55f, 0.12f, DsColor.Mango)
                circle(0.58f, 0.42f, 0.03f, DsColor.Ink)
                circle(0.72f, 0.34f, 0.03f, DsColor.Ink)
                circle(0.84f, 0.28f, 0.03f, DsColor.Ink)
            }
            StoryArt.HOME -> {
                val roof = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.32f, h * 0.45f); lineTo(w * 0.5f, h * 0.22f); lineTo(w * 0.68f, h * 0.45f); close()
                }
                drawPath(roof, DsColor.Secondary)
                drawRect(Color(0xFFFFF3DC), Offset(w * 0.36f, h * 0.45f), Size(w * 0.28f, h * 0.34f))
            }
            StoryArt.HUG -> {
                circle(0.42f, 0.5f, 0.15f, DsColor.Mango)
                circle(0.6f, 0.5f, 0.12f, DsColor.MangoDeep)
                circle(0.42f, 0.46f, 0.02f, DsColor.Ink)
                circle(0.6f, 0.46f, 0.02f, DsColor.Ink)
            }
        }
    }
}

@Preview(showBackground = true, name = "Stories shelf", widthDp = 412)
@Composable
private fun ShelfPreview() {
    DsTheme { StoriesShelfScreen(onOpenStory = {}, onBack = {}) }
}

@Preview(showBackground = true, name = "Story reader", widthDp = 412, heightDp = 780)
@Composable
private fun ReaderPreview() {
    DsTheme { StoryReaderScreen(storyId = StoryCatalog.stories.first().id, onBack = {}) }
}
