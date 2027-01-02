package com.digitalschool.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import com.digitalschool.app.ui.theme.DsColor

/**
 * Four original clay avatar characters for child profiles. Each variant is a fully
 * distinct bundled character (never color alone: different shapes/characters).
 */
@Composable
fun AvatarGlyph(variant: Int, size: Dp = 56.dp, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val bg = when (((variant % 4) + 4) % 4) {
        0 -> DsColor.ClayBlueTop
        1 -> DsColor.ClayYellowTop
        2 -> DsColor.ClayCoralTop
        else -> DsColor.ClayMintTop
    }
    val selection = DsColor.HeaderBlue
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) DsColor.HeaderBlue else Color.Transparent,
                shape = CircleShape,
            )
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(characterArtRes(variant)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size * 0.92f),
        )
        Canvas(modifier = Modifier.size(size)) {
            if (selected) {
                drawCircle(
                    color = selection,
                    radius = this.size.width / 2 - 2.dp.toPx(),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }
    }
}
