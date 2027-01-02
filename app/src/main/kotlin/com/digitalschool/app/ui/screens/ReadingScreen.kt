package com.digitalschool.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.engine.generateWordRound
import com.digitalschool.app.model.WordCatalog
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CircleIconButton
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

private const val READING_ROUNDS = 6

/** Reading studio: real word-recognition rounds in the child's lesson language. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(onExit: () -> Unit) {
    DsLandscapeFrame {
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val words = WordCatalog.words
        var roundIndex by rememberSaveable { mutableIntStateOf(0) }
        var firstTryHits by rememberSaveable { mutableIntStateOf(0) }
        var totalTaps by rememberSaveable { mutableIntStateOf(0) }
        var wrongTaps by rememberSaveable { mutableStateOf(setOf<Int>()) }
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
                SectionHeader(text = stringResource(R.string.activity_reading))
            }

            if (finished) {
                MomoFigure(pose = MomoPose.CELEBRATE, size = 110.dp)
                Text(text = stringResource(R.string.reading_complete_title), style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
                    StatCard(label = stringResource(R.string.game_first_try, ""), value = firstTryHits.toString(), modifier = Modifier.weight(1f))
                    StatCard(label = stringResource(R.string.game_taps, ""), value = totalTaps.toString(), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                    QuietButton(
                        text = stringResource(R.string.game_play_again),
                        onClick = {
                            roundIndex = 0
                            firstTryHits = 0
                            totalTaps = 0
                            wrongTaps = emptySet()
                            finished = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(text = stringResource(R.string.back), onClick = onExit, modifier = Modifier.weight(1f))
                }
            } else {
                val round = generateWordRound(roundIndex, words.size)
                Text(
                    text = stringResource(R.string.game_round_of, (roundIndex + 1).toString(), READING_ROUNDS.toString()),
                    style = MaterialTheme.typography.labelLarge,
                    color = DsColor.Secondary,
                )
                ProgressDots(total = READING_ROUNDS, current = roundIndex + 1, progressDescription = stringResource(R.string.cd_step_progress))
                Text(text = stringResource(R.string.reading_instruction), style = MaterialTheme.typography.bodyLarge)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = DsColor.PrimaryContainer,
                ) {
                    Text(
                        text = WordCatalog.display(words[round.targetIndex], lang),
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(DsSpacing.xl),
                    )
                }
                if (wrongTaps.isNotEmpty()) {
                    StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.game_wrong_nudge))
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    round.optionIndices.forEachIndexed { position, wordIndex ->
                        val disabled = wordIndex in wrongTaps
                        Surface(
                            onClick = {
                                totalTaps++
                                if (wordIndex == round.targetIndex) {
                                    if (wrongTaps.isEmpty()) firstTryHits++
                                    if (roundIndex + 1 >= READING_ROUNDS) {
                                        AppStore.recordEvent(AppStore.SessionEventType.READING_COMPLETED)
                                        finished = true
                                    } else {
                                        roundIndex++
                                        wrongTaps = emptySet()
                                    }
                                } else {
                                    wrongTaps = wrongTaps + wordIndex
                                }
                            },
                            enabled = !disabled,
                            modifier = Modifier.heightIn(min = 64.dp),
                            shape = MaterialTheme.shapes.large,
                            color = if (disabled) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Text(
                                text = WordCatalog.display(words[wordIndex], lang),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = DsSpacing.l, vertical = DsSpacing.m),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Reading", widthDp = 412, heightDp = 820)
@Composable
private fun ReadingPreview() {
    DsTheme { ReadingScreen(onExit = {}) }
}
