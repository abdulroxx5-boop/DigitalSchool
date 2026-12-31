package com.digitalschool.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.digitalschool.app.ui.theme.DsColor

/** Four original avatar faces for child profiles (color + symbol, never color alone: faces differ). */
@Composable
fun AvatarGlyph(variant: Int, size: Dp = 56.dp, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val bg = when (variant % 4) {
        0 -> DsColor.Mango
        1 -> DsColor.Sky
        2 -> DsColor.ErrorContainer
        else -> DsColor.PrimaryContainer
    }
    val ink = MaterialTheme.colorScheme.onSurface
    val selection = if (selected) DsColor.Primary else Color.Transparent
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) DsColor.Primary else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            )
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            val faceStyle = when (variant % 4) {
                0 -> { // open smile
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.32f, h * 0.38f))
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.68f, h * 0.38f))
                    drawArc(
                        color = ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.26f, h * 0.42f), size = Size(w * 0.48f, h * 0.42f),
                    )
                }
                1 -> { // calm line smile + straight brows
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.32f, h * 0.36f))
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.68f, h * 0.36f))
                    drawArc(
                        color = ink, startAngle = 30f, sweepAngle = 120f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.30f, h * 0.44f), size = Size(w * 0.40f, h * 0.36f),
                    )
                }
                2 -> { // curious one-brow
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.32f, h * 0.38f))
                    drawCircle(color = ink, radius = w * 0.07f, center = Offset(w * 0.68f, h * 0.38f))
                    drawArc(
                        color = ink, startAngle = 25f, sweepAngle = 110f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.28f, h * 0.44f), size = Size(w * 0.44f, h * 0.30f),
                    )
                }
                else -> { // sleepy content
                    drawArc(
                        color = ink, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.22f, h * 0.20f),
                    )
                    drawArc(
                        color = ink, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.56f, h * 0.28f), size = Size(w * 0.22f, h * 0.20f),
                    )
                    drawArc(
                        color = ink, startAngle = 30f, sweepAngle = 120f, useCenter = false,
                        style = stroke, topLeft = Offset(w * 0.30f, h * 0.46f), size = Size(w * 0.40f, h * 0.34f),
                    )
                }
            }
        }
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
