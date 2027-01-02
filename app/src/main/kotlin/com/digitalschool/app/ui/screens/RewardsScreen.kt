package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.engine.Rewards
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/** Badges come only from real recorded lesson completions — criteria are always shown. */
@Composable
fun RewardsScreen(onBack: () -> Unit) {
    DsLandscapeFrame {
        val lessons = AppStore.countOf(AppStore.SessionEventType.LESSON_COMPLETED)
        val earned = Rewards.earnedBadgeIds(lessons)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l)
                .testTag("rewards-screen"),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.rewards_title))
            }
            if (lessons == 0) {
                EmptyState(
                    title = stringResource(R.string.rewards_empty_title),
                    body = stringResource(R.string.rewards_empty_body),
                )
            }
            BadgeCard(
                title = stringResource(R.string.badge_first),
                criteria = stringResource(R.string.criteria_1),
                earned = Rewards.FIRST_STEPS in earned,
                note = null,
                tag = "first",
            )
            BadgeCard(
                title = stringResource(R.string.badge_curious),
                criteria = stringResource(R.string.criteria_2),
                earned = Rewards.CURIOUS_LEARNER in earned,
                note = null,
                tag = "curious",
            )
            BadgeCard(
                title = stringResource(R.string.badge_steady),
                criteria = stringResource(R.string.criteria_3),
                earned = false, // needs day-by-day history — never faked from session data
                note = stringResource(R.string.badge_steady_note),
                tag = "steady",
            )
        }
    }
}

@Composable
private fun BadgeCard(title: String, criteria: String, earned: Boolean, note: String?, tag: String) {
    // The tag carries the earned state: an instrumented journey asserts `badge-earned-first`
    // instead of matching a localized label, so a translation change can never fake a pass.
    ClayListCard(
        onClick = {},
        modifier = Modifier.fillMaxWidth().testTag(if (earned) "badge-earned-$tag" else "badge-locked-$tag"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = if (earned) DsColor.MangoDeep else DsColor.Slate,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DsSpacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(if (earned) R.string.badge_earned else R.string.badge_not_earned),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (earned) DsColor.Success else DsColor.Slate,
                )
                Text(text = criteria, style = MaterialTheme.typography.bodyMedium)
                note?.let {
                    Text(text = it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Rewards", widthDp = 412)
@Composable
private fun RewardsPreview() {
    DsTheme { RewardsScreen(onBack = {}) }
}
