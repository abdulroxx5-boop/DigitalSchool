package com.digitalschool.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.engine.generateCountRound
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.components.ProgressDots
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.components.StatCard
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

private const val TOTAL_ROUNDS = 5

@Composable
fun GamesHubScreen(onOpenGame: () -> Unit, onBack: () -> Unit) {
    DsLandscapeFrame {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.games_title))
            }
            ClayListCard(onClick = onOpenGame, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                    Box(
                        modifier = Modifier.size(48.dp).background(DsColor.MangoLight, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = DsColor.Ink, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.game_count_title), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.game_instruction),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_locked_note))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountTapGameScreen(onExit: () -> Unit) {
    DsLandscapeFrame {
        var roundIndex by rememberSaveable { mutableIntStateOf(0) }
        var firstTryHits by rememberSaveable { mutableIntStateOf(0) }
        var totalTaps by rememberSaveable { mutableIntStateOf(0) }
        var wrongThisRound by rememberSaveable { mutableIntStateOf(0) }
        var wrongPicks by rememberSaveable { mutableStateOf(setOf<Int>()) }
        var finished by rememberSaveable { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onExit)
                SectionHeader(text = stringResource(R.string.game_count_title))
            }

            if (finished) {
                MomoFigure(pose = MomoPose.CELEBRATE, size = 110.dp)
                Text(text = stringResource(R.string.game_summary_title), style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
                    StatCard(label = stringResource(R.string.game_first_try, ""), value = localizeNumber(firstTryHits, "en"), modifier = Modifier.weight(1f))
                    StatCard(label = stringResource(R.string.game_taps, ""), value = localizeNumber(totalTaps, "en"), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                    QuietButton(
                        text = stringResource(R.string.game_play_again),
                        onClick = {
                            roundIndex = 0
                            firstTryHits = 0
                            totalTaps = 0
                            wrongThisRound = 0
                            wrongPicks = emptySet()
                            finished = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(text = stringResource(R.string.back), onClick = onExit, modifier = Modifier.weight(1f))
                }
            } else {
                val round = generateCountRound(roundIndex)
                Text(
                    text = stringResource(R.string.game_round_of, localizeNumber(roundIndex + 1, "en"), localizeNumber(TOTAL_ROUNDS, "en")),
                    style = MaterialTheme.typography.labelLarge,
                    color = DsColor.Secondary,
                )
                ProgressDots(total = TOTAL_ROUNDS, current = roundIndex + 1, progressDescription = stringResource(R.string.cd_step_progress))
                Text(text = stringResource(R.string.game_instruction), style = MaterialTheme.typography.titleMedium)
                MomoFigure(pose = if (wrongThisRound > 0) MomoPose.LISTEN else MomoPose.TALK, size = 72.dp)
                if (wrongThisRound > 0) {
                    StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.game_wrong_nudge))
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    round.optionCounts.forEachIndexed { index, count ->
                        val isWrongPick = index in wrongPicks
                        DotCard(
                            count = count,
                            enabled = !isWrongPick,
                            onClick = {
                                totalTaps++
                                if (count == round.targetCount) {
                                    if (wrongThisRound == 0) firstTryHits++
                                    if (roundIndex + 1 >= TOTAL_ROUNDS) {
                                        AppStore.recordEvent(AppStore.SessionEventType.GAME_PLAYED)
                                        finished = true
                                    } else {
                                        roundIndex++
                                        wrongThisRound = 0
                                        wrongPicks = emptySet()
                                    }
                                } else {
                                    wrongThisRound++
                                    wrongPicks = wrongPicks + index
                                }
                            },
                            modifier = Modifier.widthIn(min = 104.dp),
                        )
                    }
                }
            }
        }
    }
}

/** One tap-answer card showing N dots with a localized content description. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DotCard(count: Int, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val cd = stringResource(R.string.game_card_cd, localizeNumber(count, "en"))
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { this.contentDescription = cd },
        shape = MaterialTheme.shapes.large,
        color = if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.outlineVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(DsSpacing.m).widthIn(min = 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DsSpacing.s),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(DsSpacing.xs),
                modifier = Modifier.height(56.dp),
            ) {
                repeat(count) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(DsColor.Rose, CircleShape),
                    )
                }
            }
            Text(text = localizeNumber(count, "en"), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Preview(showBackground = true, name = "Games hub", widthDp = 412)
@Composable
private fun HubPreview() {
    DsTheme { GamesHubScreen(onOpenGame = {}, onBack = {}) }
}

@Preview(showBackground = true, name = "Count game", widthDp = 412, heightDp = 820)
@Composable
private fun GamePreview() {
    DsTheme { CountTapGameScreen(onExit = {}) }
}
