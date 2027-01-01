package com.digitalschool.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StatCard
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import kotlinx.coroutines.delay

/**
 * Interim grown-up entry: press-and-hold. It is a real interaction, and the screen is honest
 * that the PIN gate itself arrives in Stage 2 — no fake security is claimed.
 */
@Composable
fun ParentGateScreen(onBack: () -> Unit, onEnter: () -> Unit) {
    var holding by remember { mutableStateOf(false) }
    LaunchedEffect(holding) {
        if (holding) {
            delay(1500)
            onEnter()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
            SectionHeader(text = stringResource(R.string.parent_gate_title))
        }
        Icon(
            Icons.Filled.Shield,
            contentDescription = null,
            tint = DsColor.Secondary,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.CenterHorizontally),
        )
        Text(
            text = stringResource(R.string.parent_gate_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.parent_hold_note),
            style = MaterialTheme.typography.labelLarge,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(if (holding) DsColor.Secondary else DsColor.PrimaryContainer, MaterialTheme.shapes.medium)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            holding = true
                            try {
                                awaitRelease()
                            } finally {
                                holding = false
                            }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(if (holding) R.string.parent_holding else R.string.parent_hold_button),
                style = MaterialTheme.typography.labelLarge,
                color = if (holding) DsColor.OnSecondary else DsColor.Secondary,
            )
        }
        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_locked_note))
    }
}

@Composable
fun ParentDashboardScreen(onBack: () -> Unit) {
    val lessons = AppStore.countOf(AppStore.SessionEventType.LESSON_COMPLETED)
    val games = AppStore.countOf(AppStore.SessionEventType.GAME_PLAYED)
    val drawings = AppStore.countOf(AppStore.SessionEventType.DRAWING_SAVED)
    val stories = AppStore.countOf(AppStore.SessionEventType.STORY_OPENED)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
            SectionHeader(text = stringResource(R.string.parent_dashboard_title))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            StatCard(label = stringResource(R.string.parent_stats_lessons), value = lessons.toString(), modifier = Modifier.weight(1f))
            StatCard(label = stringResource(R.string.parent_stats_games), value = games.toString(), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            StatCard(label = stringResource(R.string.parent_stats_drawings), value = drawings.toString(), modifier = Modifier.weight(1f))
            StatCard(label = stringResource(R.string.parent_stats_stories), value = stories.toString(), modifier = Modifier.weight(1f))
        }

        SectionHeader(text = stringResource(R.string.parent_recent), modifier = Modifier.padding(top = DsSpacing.s))
        val events = AppStore.sessionLog.takeLast(8).asReversed()
        if (events.isEmpty()) {
            Text(
                text = stringResource(R.string.parent_no_activity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            events.forEach { event ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(DsColor.Primary, CircleShape),
                    )
                    Text(text = stringResource(eventLabelRes(event.type)), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_records_note))
    }
}

private fun eventLabelRes(type: AppStore.SessionEventType): Int = when (type) {
    AppStore.SessionEventType.LESSON_COMPLETED -> R.string.event_lesson_completed
    AppStore.SessionEventType.GAME_PLAYED -> R.string.event_game_played
    AppStore.SessionEventType.DRAWING_SAVED -> R.string.event_drawing_saved
    AppStore.SessionEventType.DRAWING_DELETED -> R.string.event_drawing_deleted
    AppStore.SessionEventType.STORY_OPENED -> R.string.event_story_opened
}

@Preview(showBackground = true, name = "Parent gate", widthDp = 412)
@Composable
private fun GatePreview() {
    DsTheme { ParentGateScreen(onBack = {}, onEnter = {}) }
}

@Preview(showBackground = true, name = "Parent dashboard", widthDp = 412)
@Composable
private fun DashboardPreview() {
    DsTheme { ParentDashboardScreen(onBack = {}) }
}
