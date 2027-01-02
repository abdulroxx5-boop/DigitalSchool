package com.digitalschool.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.digitalschool.app.ui.theme.DsColor

/** Momo's animation states. More states (think/point/write) arrive with the character pipeline. */
enum class MomoPose { IDLE, WAVE, TALK, LISTEN, CELEBRATE }

/**
 * Original 2D Compose-drawn mascot (honest 2D — not a 3D model, no lip-sync claim).
 * Vector-drawn from the approved Momo concept: white bunny, folded left ear, teal scarf.
 */
@Composable
fun MomoFigure(
    pose: MomoPose,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    description: String? = null,
) {
    val base = if (description != null) modifier.semantics { this.contentDescription = description } else modifier
    val fur = DsColor.Fur
    val outline = DsColor.Ink
    val innerEar = DsColor.InnerEar
    val scarf = DsColor.Primary
    val nose = DsColor.Rose
    val mouth = Color(0xFF7A3B38)

    Canvas(modifier = base.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.025f, cap = StrokeCap.Round)

        fun capsule(topLeft: Offset, box: Size, radius: CornerRadius, fill: Color) {
            drawRoundRect(color = fill, topLeft = topLeft, size = box, cornerRadius = radius)
            drawRoundRect(color = outline, topLeft = topLeft, size = box, cornerRadius = radius, style = stroke)
        }

        // Left ear (folded): rotated around its base.
        rotate(degrees = 28f, pivot = Offset(w * 0.30f, h * 0.16f)) {
            capsule(
                topLeft = Offset(w * 0.215f, h * 0.02f),
                box = Size(w * 0.17f, h * 0.32f),
                radius = CornerRadius(w * 0.085f, w * 0.085f),
                fill = fur,
            )
            drawOval(innerEar, topLeft = Offset(w * 0.26f, h * 0.08f), size = Size(w * 0.06f, h * 0.20f))
        }
        // Right ear (upright)
        capsule(
            topLeft = Offset(w * 0.535f, h * 0.02f),
            box = Size(w * 0.17f, h * 0.34f),
            radius = CornerRadius(w * 0.085f, w * 0.085f),
            fill = fur,
        )
        drawOval(innerEar, topLeft = Offset(w * 0.585f, h * 0.08f), size = Size(w * 0.06f, h * 0.21f))

        // Head: outline ring + fill slightly inside to keep a clean edge
        drawCircle(color = fur, radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.42f))
        drawCircle(color = outline, radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.42f), style = stroke)

        // Body
        capsule(
            topLeft = Offset(w * 0.24f, h * 0.56f),
            box = Size(w * 0.52f, h * 0.40f),
            radius = CornerRadius(w * 0.24f, w * 0.24f),
            fill = fur,
        )

        // Scarf band + tail
        drawRoundRect(
            color = scarf,
            topLeft = Offset(w * 0.30f, h * 0.555f),
            size = Size(w * 0.40f, h * 0.055f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
        drawRoundRect(
            color = scarf,
            topLeft = Offset(w * 0.40f, h * 0.60f),
            size = Size(w * 0.09f, h * 0.14f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )

        // Eyes: open dots, or closed happy arcs when celebrating
        if (pose == MomoPose.CELEBRATE) {
            drawArc(
                color = outline, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                style = Stroke(width = stroke.width, cap = StrokeCap.Round),
                topLeft = Offset(w * 0.36f, h * 0.36f), size = Size(w * 0.10f, h * 0.08f),
            )
            drawArc(
                color = outline, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                style = Stroke(width = stroke.width, cap = StrokeCap.Round),
                topLeft = Offset(w * 0.54f, h * 0.36f), size = Size(w * 0.10f, h * 0.08f),
            )
        } else {
            drawCircle(color = outline, radius = w * 0.035f, center = Offset(w * 0.42f, h * 0.40f))
            drawCircle(color = outline, radius = w * 0.035f, center = Offset(w * 0.58f, h * 0.40f))
        }

        // Nose
        drawCircle(color = nose, radius = w * 0.022f, center = Offset(w * 0.5f, h * 0.46f))

        // Mouth by pose
        when (pose) {
            MomoPose.TALK -> drawOval(
                mouth,
                topLeft = Offset(w * 0.475f, h * 0.475f),
                size = Size(w * 0.05f, h * 0.035f),
            )
            MomoPose.LISTEN -> drawOval(
                mouth,
                topLeft = Offset(w * 0.482f, h * 0.482f),
                size = Size(w * 0.036f, h * 0.028f),
            )
            MomoPose.CELEBRATE -> drawArc(
                color = outline, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                style = Stroke(width = stroke.width, cap = StrokeCap.Round),
                topLeft = Offset(w * 0.44f, h * 0.44f), size = Size(w * 0.12f, h * 0.09f),
            )
            else -> drawArc(
                color = outline, startAngle = 20f, sweepAngle = 120f, useCenter = false,
                style = Stroke(width = stroke.width, cap = StrokeCap.Round),
                topLeft = Offset(w * 0.455f, h * 0.45f), size = Size(w * 0.09f, h * 0.06f),
            )
        }

        // Paws
        val pawY = h * 0.72f
        drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.22f, pawY), style = stroke)
        drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.78f, pawY), style = stroke)
        when (pose) {
            MomoPose.WAVE -> drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.86f, h * 0.46f), style = stroke)
            MomoPose.LISTEN -> drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.74f, h * 0.24f), style = stroke)
            MomoPose.CELEBRATE -> {
                drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.14f, h * 0.50f), style = stroke)
                drawCircle(color = fur, radius = w * 0.06f, center = Offset(w * 0.86f, h * 0.50f), style = stroke)
            }
            else -> {}
        }
    }
}
