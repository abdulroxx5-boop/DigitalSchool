package com.digitalschool.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/** Quiet section title used across screens. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = MaterialTheme.typography.titleLarge, modifier = modifier)
}

/** Card surface; clickable only when a click handler is provided. No business logic lives here. */
@Composable
fun DsCard(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable () -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            content = content,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            content = content,
        )
    }
}

/** Primary child action — 56dp tall per the design system. */
@Composable
fun ChildActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Secondary quiet action — outlined, 48dp. */
@Composable
fun QuietButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, if (enabled) DsColor.Secondary else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) DsColor.Secondary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DsChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val bg = if (selected) DsColor.PrimaryContainer else MaterialTheme.colorScheme.surface
    val border = if (selected) DsColor.Primary else MaterialTheme.colorScheme.outlineVariant
    val inner: @Composable () -> Unit = {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) DsColor.OnPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = DsSpacing.m, vertical = DsSpacing.s),
        )
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.small, color = bg, border = BorderStroke(1.dp, border), content = inner)
    } else {
        Surface(modifier = modifier, shape = MaterialTheme.shapes.small, color = bg, border = BorderStroke(1.dp, border), content = inner)
    }
}

/** One progress indicator; optional spoken description for screen readers. */
@Composable
fun ProgressDots(total: Int, current: Int, modifier: Modifier = Modifier, progressDescription: String? = null) {
    val base = if (progressDescription != null) {
        modifier.semantics { this.contentDescription = progressDescription }
    } else {
        modifier
    }
    Row(
        modifier = base,
        horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            val isCurrent = index + 1 == current
            val isDone = index + 1 < current
            Surface(
                modifier = Modifier.size(12.dp),
                shape = CircleShape,
                color = when {
                    isDone -> DsColor.Primary
                    isCurrent -> MaterialTheme.colorScheme.surface
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                border = BorderStroke(
                    width = if (isCurrent) 3.dp else 1.dp,
                    color = if (isCurrent) DsColor.Primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {}
        }
    }
}

enum class BannerKind { INFO, SUCCESS, WARNING, ERROR }

/** Honest state banner: info / success / warning / error — always text plus an icon, never color alone. */
@Composable
fun StateBanner(kind: BannerKind, text: String, modifier: Modifier = Modifier) {
    val (bg, fg, iconRes) = when (kind) {
        BannerKind.INFO -> Triple(DsColor.Sky, DsColor.Ink, R.drawable.ic_info)
        BannerKind.SUCCESS -> Triple(DsColor.PrimaryContainer, DsColor.Success, R.drawable.ic_check)
        BannerKind.WARNING -> Triple(DsColor.WarningContainer, DsColor.Warning, R.drawable.ic_warning)
        BannerKind.ERROR -> Triple(DsColor.ErrorContainer, DsColor.Error, R.drawable.ic_error)
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(DsSpacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
        ) {
            Icon(painter = painterResource(iconRes), contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = fg)
        }
    }
}

/** Empty-state block: explains one clear next action. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    DsCard(onClick = null, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(DsSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.s),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionText != null && onAction != null) {
                ChildActionButton(text = actionText, onClick = onAction, modifier = Modifier.padding(top = DsSpacing.s))
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    DsCard(onClick = null, modifier = modifier) {
        Column(modifier = Modifier.padding(DsSpacing.m), verticalArrangement = Arrangement.spacedBy(DsSpacing.xs)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Caption bubble: the always-visible text channel. Audio is never the only channel. */@Composable
fun CaptionBubble(speaker: String, text: String, modifier: Modifier = Modifier) {
    DsCard(onClick = null, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(DsSpacing.m)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(DsSpacing.xs),
        ) {
            Text(text = speaker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Round 44dp icon button for back/close actions. */
@Composable
fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, name = "Components")
@Composable
private fun ComponentsPreview() {
    DsTheme {
        Column(
            modifier = Modifier.padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            SectionHeader(text = stringResource(R.string.plan_heading))
            ChildActionButton(text = stringResource(R.string.plan_cta), onClick = {})
            QuietButton(text = stringResource(R.string.skip), onClick = {})
            DsChip(text = stringResource(R.string.lang_english), selected = true)
            ProgressDots(total = 5, current = 2, progressDescription = stringResource(R.string.cd_step_progress))
            StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.audio_note))
            CaptionBubble(speaker = stringResource(R.string.caption_speaker), text = "One, two, three!")
        }
    }
}
