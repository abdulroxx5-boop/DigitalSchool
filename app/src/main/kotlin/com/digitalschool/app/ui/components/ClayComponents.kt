package com.digitalschool.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalschool.app.R
import com.digitalschool.app.ui.theme.DsColor

/**
 * Soft-3D "clay" design language (v2): plump rounded tiles with gentle vertical
 * gradients, chunky white icon badges and playful press feedback. Inspired by the
 * owner-approved claymorphic direction (owner review, 2027-01-01); all art original.
 */

/** True when the user has disabled system animations (accessibility reduced motion). */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

/** Press feedback: gentle squeeze while pressed (skipped under reduced motion). */
@Composable
fun Modifier.clayPressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "clayPress",
    )
    return this.scale(scale)
}

/** Vertical clay gradient from a base tile color. */
fun clayGradient(top: Color, bottom: Color): Brush = Brush.verticalGradient(
    colors = listOf(top, bottom),
)

data class ClayTileColors(
    val top: Color,
    val bottom: Color,
    val content: Color,
    val subContent: Color,
)

/**
 * Big soft-3D clay tile: gradient fill, icon badge, bold title, muted subtitle.
 * The tile itself is the touch target (child tiles are far larger than 56dp).
 */
@Composable
fun ClayTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    colors: ClayTileColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        modifier = modifier.clayPressScale(interaction),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(clayGradient(colors.top, colors.bottom), RoundedCornerShape(28.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            colors.content.copy(alpha = 0.28f),
                            RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.subContent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Character with name label and a springy bounce animation on tap
 * (animation skipped under reduced motion). Always a real, visible reaction.
 * Pass [artRes] to use a specific drawable (guide characters); otherwise the
 * avatar variant mapping is used.
 */
@Composable
fun ClayCharacterBounce(
    variant: Int,
    size: Dp,
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artRes: Int? = null,
) {
    val scale = remember { Animatable(1f) }
    val reduced = rememberReducedMotion()
    var taps by remember { mutableStateOf(0) }
    LaunchedEffect(taps) {
        if (taps > 0 && !reduced) {
            scale.animateTo(0.86f, spring(dampingRatio = 0.4f, stiffness = 900f))
            scale.animateTo(1.12f, spring(dampingRatio = 0.45f, stiffness = 500f))
            scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 400f))
        }
    }
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        Surface(
            onClick = {
                taps++
                onClick()
            },
            interactionSource = interaction,
            shape = CircleShape,
            color = Color.Transparent,
        ) {
            Image(
                painter = painterResource(artRes ?: characterArtRes(variant)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(size)
                    .scale(scale.value),
            )
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = DsColor.HeaderBlue,
        )
    }
}

/** Soft clay badge bubble showing the child's real completed-lesson count. */
@Composable
fun ClayCountBadge(
    text: String,
    cd: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        modifier = modifier.clearAndSetSemantics { contentDescription = cd },
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(clayGradient(DsColor.ClayYellowTop, DsColor.ClayYellowBottom), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = DsColor.Ink,
            )
        }
    }
}

/**
 * Horizontal clay card for list rows: white clay by default, or a gradient when
 * [colors] is given. Child-facing lists use this for the soft-3D look.
 */
@Composable
fun ClayListCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ClayTileColors? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier.clayPressScale(interaction),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (colors != null) clayGradient(colors.top, colors.bottom)
                    else clayGradient(Color.White, DsColor.Paper),
                    shape,
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

/** Maps an avatar variant index to its bundled clay character art. */
fun characterArtRes(variant: Int): Int = when (((variant % 4) + 4) % 4) {
    0 -> R.drawable.char_abc
    1 -> R.drawable.char_alif
    2 -> R.drawable.char_bey
    else -> R.drawable.char_jeem
}

/** Guide characters (approved originals): Haroon, Zimal, Momo, Kiki, Bibi. */
val guideCharacters: List<Pair<Int, Int>> = listOf(
    R.drawable.char_haroon to R.string.char_name_haroon,
    R.drawable.char_zimal to R.string.char_name_zimal,
    R.drawable.char_momo to R.string.char_name_momo,
    R.drawable.char_kiki to R.string.char_name_kiki,
    R.drawable.char_bibi to R.string.char_name_bibi,
)

/**
 * Guide-character strip: the five approved friends (Haroon, Zimal, Momo, Kiki,
 * Bibi) rendered with the same clay bounce component as the avatar strip.
 * Tap = springy bounce (the real, visible reaction).
 */
@Composable
fun ClayGuideStrip(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        guideCharacters.forEach { (artRes, nameRes) ->
            ClayCharacterBounce(
                variant = 0,
                size = size,
                name = stringResource(nameRes),
                onClick = { },
                artRes = artRes,
            )
        }
    }
}
