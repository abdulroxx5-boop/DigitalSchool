package com.digitalschool.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.digitalschool.app.ui.theme.DsColor

/**
 * Original in-app hero illustration: a welcoming courtyard with house, tree, chalkboard
 * and bunting — drawn in Compose from the approved Stage 1a motif (project original).
 */
@Composable
fun CourtyardHero(modifier: Modifier = Modifier, description: String? = null) {
    val base = if (description != null) modifier.semantics { this.contentDescription = description } else modifier
    Canvas(modifier = base) {
        val w = this.size.width
        val h = this.size.height

        // Sky
        drawRoundRect(
            color = DsColor.Sky,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        // Sun
        drawCircle(color = DsColor.Mango, radius = w * 0.05f, center = Offset(w * 0.85f, h * 0.2f))
        // Clouds
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.3f, h * 0.16f),
            size = Size(w * 0.22f, h * 0.06f),
            cornerRadius = CornerRadius(h * 0.03f, h * 0.03f),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.05f),
            cornerRadius = CornerRadius(h * 0.025f, h * 0.025f),
        )
        // Bunting line + flags
        drawLine(
            color = DsColor.Outline,
            start = Offset(0f, h * 0.08f),
            end = Offset(w, h * 0.08f),
            strokeWidth = h * 0.006f,
        )
        val flagColors = listOf(DsColor.Primary, DsColor.Secondary, DsColor.MangoDeep, DsColor.Rose)
        for (i in 0 until 8) {
            val x = w * (0.08f + i * 0.11f)
            val y = h * (0.10f + (if (i % 2 == 0) 0.01f else 0.025f))
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(x, y)
                lineTo(x + w * 0.045f, y)
                lineTo(x + w * 0.0225f, y + h * 0.055f)
                close()
            }
            drawPath(path, flagColors[i % flagColors.size])
        }
        // Ground
        drawRoundRect(
            color = DsColor.PrimaryContainer,
            topLeft = Offset(0f, h * 0.72f),
            size = Size(w, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        // House
        val roof = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.22f, h * 0.5f)
            lineTo(w * 0.35f, h * 0.34f)
            lineTo(w * 0.48f, h * 0.5f)
            close()
        }
        drawPath(roof, DsColor.Secondary)
        drawRoundRect(
            color = Color(0xFFFFF3DC),
            topLeft = Offset(w * 0.26f, h * 0.5f),
            size = Size(w * 0.18f, h * 0.24f),
        )
        drawRoundRect(
            color = DsColor.Primary,
            topLeft = Offset(w * 0.315f, h * 0.6f),
            size = Size(w * 0.06f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
        )
        drawRoundRect(
            color = DsColor.Sky,
            topLeft = Offset(w * 0.272f, h * 0.54f),
            size = Size(w * 0.045f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.008f, w * 0.008f),
        )
        drawRoundRect(
            color = DsColor.Sky,
            topLeft = Offset(w * 0.395f, h * 0.54f),
            size = Size(w * 0.045f, h * 0.06f),
            cornerRadius = CornerRadius(w * 0.008f, w * 0.008f),
        )
        // Tree
        drawRoundRect(
            color = DsColor.Trunk,
            topLeft = Offset(w * 0.62f, h * 0.58f),
            size = Size(w * 0.032f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.014f, w * 0.014f),
        )
        drawCircle(color = DsColor.Leaf, radius = w * 0.062f, center = Offset(w * 0.636f, h * 0.52f))
        drawCircle(color = DsColor.Leaf.copy(alpha = 0.85f), radius = w * 0.045f, center = Offset(w * 0.59f, h * 0.565f))
        drawCircle(color = DsColor.Leaf.copy(alpha = 0.85f), radius = w * 0.044f, center = Offset(w * 0.683f, h * 0.565f))
        // Chalkboard
        drawRoundRect(
            color = Color(0xFF33534B),
            topLeft = Offset(w * 0.78f, h * 0.56f),
            size = Size(w * 0.14f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.012f, w * 0.012f),
        )
        drawLine(
            color = Color(0xFFFFF8EA),
            start = Offset(w * 0.80f, h * 0.60f),
            end = Offset(w * 0.90f, h * 0.60f),
            strokeWidth = h * 0.008f,
        )
        // Planter with flowers
        drawRoundRect(
            color = Color(0xFFB8654F),
            topLeft = Offset(w * 0.47f, h * 0.75f),
            size = Size(w * 0.08f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.01f, w * 0.01f),
        )
        drawCircle(color = DsColor.Leaf, radius = w * 0.015f, center = Offset(w * 0.495f, h * 0.72f))
        drawCircle(color = DsColor.Rose, radius = w * 0.015f, center = Offset(w * 0.515f, h * 0.71f))
    }
}

/** Compact square hero variant used on small cards. */
@Composable
fun CourtyardHeroCompact(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(color = DsColor.Sky, size = Size(w, h), cornerRadius = CornerRadius(w * 0.12f, w * 0.12f))
        drawCircle(color = DsColor.Mango, radius = w * 0.12f, center = Offset(w * 0.8f, h * 0.24f))
        val roof = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.24f, h * 0.52f)
            lineTo(w * 0.4f, h * 0.3f)
            lineTo(w * 0.56f, h * 0.52f)
            close()
        }
        drawPath(roof, DsColor.Secondary)
        drawRect(color = Color(0xFFFFF3DC), topLeft = Offset(w * 0.28f, h * 0.52f), size = Size(w * 0.24f, h * 0.3f))
        drawRect(color = DsColor.Primary, topLeft = Offset(w * 0.36f, h * 0.6f), size = Size(w * 0.08f, h * 0.22f))
        drawRoundRect(
            color = DsColor.PrimaryContainer,
            topLeft = Offset(0f, h * 0.82f),
            size = Size(w, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
    }
}
