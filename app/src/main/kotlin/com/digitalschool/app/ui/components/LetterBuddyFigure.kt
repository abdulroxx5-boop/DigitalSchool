package com.digitalschool.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.model.BuddyPose
import com.digitalschool.app.model.LetterBuddy

/**
 * Original in-app letter-buddy art, drawn with Compose Canvas from the locked clay look
 * (`docs/design/universe/05_CHARACTER_SYSTEM.md` §1 and §7; the approved bitmaps are
 * `res/drawable-nodpi/char_*.png`, ledger DS-C002–005).
 *
 * Drawing the buddies in code, instead of shipping another bitmap, means the same character
 * stays crisp from a 44 dp plate to a 160 dp stage, needs no newly licensed asset, and can
 * react to a lesson state by changing pose. The four bodies keep their approved signatures:
 * Abc blue with ball-tipped antennae, Alif yellow with a heart on a curled stalk, Bey coral
 * with a three-point crest, Jeem mint with a leaf.
 *
 * A buddy never speaks and never changes colour or outfit ([LetterBuddy]) — only the pose
 * changes, so nothing here implies a recorded line, lip-sync or a character that talks.
 */
@Composable
fun LetterBuddyFigure(
    buddy: LetterBuddy,
    pose: BuddyPose = BuddyPose.IDLE,
    size: Dp = 96.dp,
    showPlate: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(buddy.nameRes)
    val description = stringResource(R.string.buddy_cd, name)
    Box(
        modifier = modifier
            .size(size)
            .testTag("buddy-${buddy.id}")
            .semantics { contentDescription = description },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBuddy(buddy, pose)
        }
        if (showPlate) {
            // The letter plate the buddy stands at: real text, so it localises and follows the
            // system font instead of being painted into artwork.
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
                border = BorderStroke(2.dp, Color(buddy.bodyBottomArgb)),
                modifier = Modifier.padding(bottom = size * 0.02f),
            ) {
                Text(
                    text = buddy.glyph,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(buddy.bodyBottomArgb),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                )
            }
        }
    }
}

/** The Qaida hall's letter plates: the hall's buddies side by side, each at its own plate. */
@Composable
fun LetterBuddyPlates(
    buddies: List<LetterBuddy>,
    pose: BuddyPose = BuddyPose.IDLE,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.testTag("buddy-plates"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        buddies.forEach { buddy ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LetterBuddyFigure(buddy = buddy, pose = pose, size = size, showPlate = true)
                Text(
                    text = stringResource(buddy.nameRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// The drawing itself — every measure is a fraction of the shorter side, so the
// figure keeps its proportions at any size and never clips.
// ---------------------------------------------------------------------------

private val InkDark = Color(0xFF22303A)
private val MouthDark = Color(0xFF5B3733)
private val Blush = Color(0xFFF5A0A8)
private val Tongue = Color(0xFFF58C93)
private val Sheen = Color(0x40FFFFFF)
private val Shadow = Color(0x22000000)

private fun DrawScope.drawBuddy(buddy: LetterBuddy, pose: BuddyPose) {
    val s = minOf(size.width, size.height)
    val cx = size.width / 2f
    val top = Color(buddy.bodyTopArgb)
    val bottom = Color(buddy.bodyBottomArgb)
    val bodyBrush = Brush.verticalGradient(listOf(top, bottom))

    // Contact shadow first: the buddy stands on the deck, it does not float over it.
    oval(Shadow, cx - s * 0.30f, size.height * 0.885f, s * 0.30f, s * 0.055f)

    drawTopper(buddy, pose, cx, s, top)
    drawArms(buddy, pose, cx, s, top, bottom)

    // Body + clay sheen.
    oval(bodyBrush, cx - s * 0.34f, size.height * 0.20f, s * 0.34f, s * 0.36f)
    oval(Sheen, cx - s * 0.24f, size.height * 0.26f, s * 0.11f, s * 0.07f)

    // Feet.
    oval(bottom, cx - s * 0.24f, size.height * 0.85f, s * 0.10f, s * 0.06f)
    oval(bottom, cx + s * 0.05f, size.height * 0.85f, s * 0.10f, s * 0.06f)

    drawFace(buddy, pose, cx, s)
}

/** The signature topper: antennae (Abc), heart on a stalk (Alif), crest (Bey), leaf (Jeem). */
private fun DrawScope.drawTopper(buddy: LetterBuddy, pose: BuddyPose, cx: Float, s: Float, top: Color) {
    val headY = size.height * 0.21f
    val lift = if (pose == BuddyPose.CHEER) size.height * 0.012f else 0f
    when (buddy) {
        LetterBuddy.ABC -> listOf(-1f, 1f).forEach { side ->
            val stalk = Path().apply {
                moveTo(cx + side * s * 0.13f, headY + lift)
                quadraticBezierTo(cx + side * s * 0.20f, size.height * 0.11f, cx + side * s * 0.21f, size.height * 0.07f + lift)
            }
            drawPath(stalk, top, style = Stroke(s * 0.05f, cap = StrokeCap.Round))
            drawCircle(top, radius = s * 0.085f, center = Offset(cx + side * s * 0.21f, size.height * 0.06f + lift))
        }

        LetterBuddy.ALIF -> {
            val stalk = Path().apply {
                moveTo(cx, headY + lift)
                quadraticBezierTo(cx + s * 0.10f, size.height * 0.10f, cx + s * 0.02f, size.height * 0.06f + lift)
            }
            drawPath(stalk, top, style = Stroke(s * 0.055f, cap = StrokeCap.Round))
            drawHeart(cx + s * 0.02f, size.height * 0.05f + lift, s * 0.085f, Color(buddy.accentArgb))
        }

        LetterBuddy.BEY -> {
            oval(top, cx - s * 0.055f, size.height * 0.06f, s * 0.055f, s * 0.09f)
            oval(top, cx - s * 0.20f, size.height * 0.10f, s * 0.05f, s * 0.075f)
            oval(top, cx + s * 0.10f, size.height * 0.10f, s * 0.05f, s * 0.075f)
        }

        LetterBuddy.JEEM -> {
            val stalk = Path().apply {
                moveTo(cx, headY + lift)
                quadraticBezierTo(cx + s * 0.14f, size.height * 0.08f, cx - s * 0.02f, size.height * 0.05f + lift)
            }
            drawPath(stalk, top, style = Stroke(s * 0.055f, cap = StrokeCap.Round))
            oval(Color(buddy.accentArgb), cx - s * 0.16f, size.height * 0.03f + lift, s * 0.075f, s * 0.045f)
        }
    }
}

/** Arms move with the pose — the only thing a buddy "animates", and it never implies speech. */
private fun DrawScope.drawArms(buddy: LetterBuddy, pose: BuddyPose, cx: Float, s: Float, top: Color, bottom: Color) {
    val arm = if (buddy == LetterBuddy.JEEM) bottom else top
    val midY = size.height * 0.62f
    val raisedY = size.height * 0.36f
    when (pose) {
        BuddyPose.IDLE, BuddyPose.POINT -> {
            oval(arm, cx - s * 0.44f, midY, s * 0.08f, s * 0.12f)
            if (pose == BuddyPose.POINT) {
                // One arm out toward the letter plate, the other resting.
                oval(arm, cx + s * 0.30f, size.height * 0.50f, s * 0.14f, s * 0.075f)
            } else {
                oval(arm, cx + s * 0.36f, midY, s * 0.08f, s * 0.12f)
            }
        }

        BuddyPose.WAVE -> {
            oval(arm, cx - s * 0.44f, midY, s * 0.08f, s * 0.12f)
            oval(arm, cx + s * 0.32f, raisedY, s * 0.085f, s * 0.16f)
        }

        BuddyPose.CHEER -> {
            oval(arm, cx - s * 0.42f, raisedY, s * 0.085f, s * 0.16f)
            oval(arm, cx + s * 0.32f, raisedY, s * 0.085f, s * 0.16f)
        }

        BuddyPose.THINK -> {
            // Arms folded across the belly, the way the approved Jeem art sits.
            oval(arm, cx - s * 0.26f, size.height * 0.74f, s * 0.17f, s * 0.07f)
            oval(arm, cx + s * 0.08f, size.height * 0.76f, s * 0.17f, s * 0.07f)
        }
    }
}

private fun DrawScope.drawFace(buddy: LetterBuddy, pose: BuddyPose, cx: Float, s: Float) {
    val eyeY = size.height * 0.46f
    // Jeem is drawn with brows in the approved art; THINK lifts brows for every buddy.
    if (buddy == LetterBuddy.JEEM || pose == BuddyPose.THINK) {
        val browY = size.height * (if (pose == BuddyPose.THINK) 0.335f else 0.36f)
        val accent = Color(buddy.bodyBottomArgb)
        brow(accent, cx - s * 0.23f, browY, s)
        brow(accent, cx + s * 0.07f, browY, s)
    }

    listOf(-1f, 1f).forEach { side ->
        val eyeCx = cx + side * s * 0.145f
        oval(Color.White, eyeCx - s * 0.11f, eyeY - s * 0.12f, s * 0.11f, s * 0.13f)
        // THINK glances up and to the side — thinking, never wincing.
        val gx = if (pose == BuddyPose.THINK) -s * 0.02f else 0f
        val gy = if (pose == BuddyPose.THINK) -s * 0.03f else 0f
        oval(InkDark, eyeCx - s * 0.075f + gx, eyeY - s * 0.095f + gy, s * 0.075f, s * 0.095f)
        drawCircle(Color.White, radius = s * 0.028f, center = Offset(eyeCx - s * 0.03f + gx, eyeY - s * 0.05f + gy))
        drawCircle(Color.White, radius = s * 0.013f, center = Offset(eyeCx + s * 0.03f + gx, eyeY + s * 0.04f + gy))
    }

    oval(Blush, cx - s * 0.30f, size.height * 0.58f, s * 0.075f, s * 0.05f)
    oval(Blush, cx + s * 0.15f, size.height * 0.58f, s * 0.075f, s * 0.05f)

    if (pose == BuddyPose.WAVE || pose == BuddyPose.CHEER) {
        // Open, laughing mouth with a tongue: celebration, not a spoken line.
        oval(MouthDark, cx - s * 0.10f, size.height * 0.575f, s * 0.10f, s * 0.085f)
        oval(Tongue, cx - s * 0.07f, size.height * 0.62f, s * 0.07f, s * 0.045f)
    } else {
        drawArc(
            color = MouthDark,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - s * 0.09f, size.height * 0.55f),
            size = Size(s * 0.18f, s * 0.12f),
            style = Stroke(s * 0.035f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.brow(color: Color, left: Float, top: Float, s: Float) {
    drawArc(
        color = color,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(left, top),
        size = Size(s * 0.16f, s * 0.09f),
        style = Stroke(s * 0.03f, cap = StrokeCap.Round),
    )
}

/** Two overlapping circles and a wedge — the small red heart that tops Alif. */
private fun DrawScope.drawHeart(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color, radius = r * 0.62f, center = Offset(cx - r * 0.5f, cy))
    drawCircle(color, radius = r * 0.62f, center = Offset(cx + r * 0.5f, cy))
    val wedge = Path().apply {
        moveTo(cx - r * 0.95f, cy + r * 0.18f)
        lineTo(cx, cy + r * 1.25f)
        lineTo(cx + r * 0.95f, cy + r * 0.18f)
        close()
    }
    drawPath(wedge, color)
}

/** Ellipse helper: the DrawScope API takes a bounding size, the art below thinks in radii. */
private fun DrawScope.oval(color: Color, left: Float, top: Float, rx: Float, ry: Float) {
    drawOval(color = color, topLeft = Offset(left, top), size = Size(rx * 2f, ry * 2f))
}

private fun DrawScope.oval(brush: Brush, left: Float, top: Float, rx: Float, ry: Float) {
    drawOval(brush = brush, topLeft = Offset(left, top), size = Size(rx * 2f, ry * 2f))
}
