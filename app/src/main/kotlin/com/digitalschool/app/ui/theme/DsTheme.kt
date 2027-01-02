package com.digitalschool.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Design tokens v1 — docs/design/DESIGN_TOKENS.md. Do not invent ad-hoc colors in screens.
object DsColor {
    val Paper = Color(0xFFFFF8EA)
    val SurfaceLight = Color(0xFFFFFFFF)
    val Ink = Color(0xFF202D32)
    val InkSecondary = Color(0xFF425359)
    val Primary = Color(0xFF005C55)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFDDF3E4)
    val OnPrimaryContainer = Color(0xFF0C3B36)
    val PrimarySubtleOnDark = Color(0xFFBFDCD6)
    val Secondary = Color(0xFF653E68)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFF0E3F1)
    val OnSecondaryContainer = Color(0xFF3C2440)
    val Success = Color(0xFF23653F)
    val Warning = Color(0xFF794900)
    val WarningContainer = Color(0xFFFFF3DC)
    val Error = Color(0xFF992F31)
    val ErrorContainer = Color(0xFFFBE1E7)
    val Outline = Color(0xFF6F7D78)
    val OutlineSoft = Color(0xFFE3E7E4)
    val Slate = Color(0xFF8A9591)
    val Mango = Color(0xFFFFD98A)
    val MangoLight = Color(0xFFFFE9B8)
    val MangoDeep = Color(0xFFE9A63B)
    val Rose = Color(0xFFC2524E)
    val Sky = Color(0xFFDFECFA)
    val Leaf = Color(0xFF7FBF8E)
    val Trunk = Color(0xFF8A5A38)
    val Fur = Color(0xFFFFFDF7)
    val InnerEar = Color(0xFFE8B4B4)
    // Clay v2 palette — soft-3D tile gradients + sky background (owner direction 2027-01-01)
    val ClayBlueTop = Color(0xFF5A9BEE)
    val ClayBlueBottom = Color(0xFF3B7ED8)
    val ClayCoralTop = Color(0xFFF2766A)
    val ClayCoralBottom = Color(0xFFDD5347)
    val ClayMintTop = Color(0xFF57DAA8)
    val ClayMintBottom = Color(0xFF2FB183)
    val ClayYellowTop = Color(0xFFFFC93C)
    val ClayYellowBottom = Color(0xFFF0A824)
    val ClayPurpleTop = Color(0xFFA17BE0)
    val ClayPurpleBottom = Color(0xFF8155C9)
    val ClayTealTop = Color(0xFF43BCD0)
    val ClayTealBottom = Color(0xFF2596AC)
    val ClayOrangeTop = Color(0xFFFFA53B)
    val ClayOrangeBottom = Color(0xFFEF8A1F)
    val ClaySkyTop = Color(0xFFDDEFFD)
    val ClaySkyBottom = Color(0xFFF6FAFF)
    val HeaderBlue = Color(0xFF2C5AAE)
}

object DsSpacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

private val DsShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private val DsTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 30.sp),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    labelLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun DsTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = DsColor.Primary,
        onPrimary = DsColor.OnPrimary,
        primaryContainer = DsColor.PrimaryContainer,
        onPrimaryContainer = DsColor.OnPrimaryContainer,
        secondary = DsColor.Secondary,
        onSecondary = DsColor.OnSecondary,
        secondaryContainer = DsColor.SecondaryContainer,
        onSecondaryContainer = DsColor.OnSecondaryContainer,
        tertiary = DsColor.Success,
        onTertiary = DsColor.OnPrimary,
        error = DsColor.Error,
        onError = Color.White,
        errorContainer = DsColor.ErrorContainer,
        onErrorContainer = DsColor.Ink,
        background = DsColor.Paper,
        onBackground = DsColor.Ink,
        surface = DsColor.SurfaceLight,
        onSurface = DsColor.Ink,
        surfaceVariant = Color(0xFFF1EDE4),
        onSurfaceVariant = DsColor.InkSecondary,
        outline = DsColor.Outline,
        outlineVariant = DsColor.OutlineSoft,
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = DsTypography,
        shapes = DsShapes,
        content = content,
    )
}
