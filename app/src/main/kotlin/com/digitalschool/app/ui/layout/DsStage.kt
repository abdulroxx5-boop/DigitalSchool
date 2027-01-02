package com.digitalschool.app.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.digitalschool.app.ui.theme.DsColor

/**
 * The stage: the world behind the interface.
 *
 * In Phase P0 the stage paints the campus sky and a soft vignette; the 3D campus arrives in P2.
 * A screen may drop its own illustration into [content] — the band never scrolls and never carries
 * required text.
 *
 * See `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §5.
 */
@Composable
fun DsStage(
    modifier: Modifier = Modifier,
    skyTop: Color = DsColor.ClaySkyTop,
    skyBottom: Color = DsColor.ClaySkyBottom,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(skyTop, skyBottom))),
    ) {
        // Soft vignette: the world is lit from the middle, the edges fall away.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.7f to Color.Transparent,
                        1f to DsColor.Ink.copy(alpha = 0.10f),
                    ),
                ),
        )
        content()
    }
}
