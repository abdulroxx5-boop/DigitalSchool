package com.digitalschool.app.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing

/**
 * The window metrics of the landscape shell, readable by any screen below it.
 *
 * A screen that needs to know its tier (column count, margin) reads this instead of measuring
 * the window again — one measurement, one source of truth.
 */
val LocalDsWindowSize = staticCompositionLocalOf { DsWindowSize(640, 360) }

/**
 * The root of the Phase P0 landscape shell: **Stage & Deck**.
 *
 * The frame is the only place that decides how the window is composed:
 *
 * * In a landscape window it paints the stage (sky, horizon, vignette) and lays the clay deck
 *   over it. The deck owns the reading order, the scroll and every child-facing control.
 * * In a portrait window it shows the honest "turn your device" card — the app has no portrait
 *   layout and does not pretend otherwise.
 *
 * The frame never changes data, narration or curriculum: it only decides where the screen's own
 * content is placed.
 *
 * See `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §1 and §5.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsLandscapeFrame(
    modifier: Modifier = Modifier,
    showStage: Boolean = true,
    stage: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // Safe areas (cutout, gesture bar, status bar) sit *on top of* the grid margin.
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val window = DsWindowSize(maxWidth.value.toInt(), maxHeight.value.toInt())
        CompositionLocalProvider(LocalDsWindowSize provides window) {
            if (!DsFeatureFlags.landscapeDeck) {
                // The phase escape hatch: the screen fills the window exactly as it did before P0.
                Box(modifier = Modifier.fillMaxSize()) { content() }
            } else if (window.showsTurnDevice) {
                DsTurnDeviceState()
            } else {
                DsStageAndDeck(
                    window = window,
                    showStage = showStage,
                    stage = stage,
                    content = content,
                )
            }
        }
    }
}

/**
 * The Stage & Deck composition of a landscape window.
 *
 * The stage band keeps the world visible above the deck; the deck is the sheet that carries the
 * screen's content. Its height, its insets and its mirroring are decided by
 * [DsLayoutPolicy] — this function only places the parts.
 */
@Composable
private fun DsStageAndDeck(
    window: DsWindowSize,
    showStage: Boolean,
    stage: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val stageHeight = if (showStage) DsLayoutPolicy.stageBandDp(window, fontScale) else 0
    val margin = window.marginDp
    val deckHeight = (window.heightDp - stageHeight - margin).coerceAtLeast(0)
    val insets = DsLayoutPolicy.deckInsets(window, fontScale).resolved(isRtl)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1 · The sky: the whole window is the world.
        DsStage(modifier = Modifier.fillMaxSize())

        // 2 · The ground below the horizon, so the deck reads as a board resting on the campus.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height((window.heightDp - stageHeight).dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DsColor.PrimaryContainer.copy(alpha = 0f),
                            DsColor.PrimaryContainer.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        // 3 · The stage band: where the world shows through above the deck.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(stageHeight.dp),
        ) {
            stage()
        }

        // 4 · The deck: the sheet that carries the screen, on the grid margin.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = margin.dp, end = margin.dp, bottom = margin.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            DsDeck(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(deckHeight.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = insets.start.dp,
                            end = insets.end.dp,
                            top = insets.top.dp,
                            bottom = insets.bottom.dp,
                        ),
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * The honest portrait state.
 *
 * Digital School is a landscape experience; in portrait the app says so and asks for the device
 * to be turned. It never shows a squashed layout and never pretends a portrait version exists.
 */
@Composable
private fun DsTurnDeviceState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DsColor.ClaySkyTop, DsColor.ClaySkyBottom)),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(DsSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            Icon(
                imageVector = Icons.Default.ScreenRotation,
                contentDescription = null,
                tint = DsColor.Primary,
                modifier = Modifier.size(72.dp),
            )
            Text(
                text = stringResource(R.string.landscape_turn_title),
                style = MaterialTheme.typography.titleLarge,
                color = DsColor.Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.landscape_turn_body),
                style = MaterialTheme.typography.bodyLarge,
                color = DsColor.InkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
