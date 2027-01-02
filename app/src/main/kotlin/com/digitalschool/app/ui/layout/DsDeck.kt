package com.digitalschool.app.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing

/**
 * The clay deck: the sheet that carries every caption, control and honest state.
 *
 * The deck is a physical board: warm paper, rounded top corners and one soft shadow. It owns the
 * reading order and the scroll; the stage behind it carries atmosphere only.
 *
 * The content lambda deliberately has **no** scope receiver, so a screen's body composes exactly
 * as it did before the landscape shell was introduced.
 *
 * See `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §5.
 */
@Composable
fun DsDeck(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    surface: Color = DsColor.Paper,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
    Box(
        modifier = modifier
            .shadow(elevation = 12.dp, shape = shape)
            .clip(shape)
            .background(surface),
    ) {
        content()
    }
}

/**
 * The deck header: title, optional subtitle and a back affordance on one 56 dp line.
 *
 * Kept separate from [DsDeck] so the deck's reading order stays "header, body, action bar".
 */
@Composable
fun DsDeckHeader(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    subtitle: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = DsSpacing.l, vertical = DsSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
        }
        Box(modifier = Modifier.weight(1f)) {
            title()
        }
        if (subtitle != null) {
            subtitle()
        }
    }
}
