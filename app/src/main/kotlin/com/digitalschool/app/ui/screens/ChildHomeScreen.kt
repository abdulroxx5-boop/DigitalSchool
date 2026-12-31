package com.digitalschool.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.ui.components.AvatarGlyph
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.ProgressDots
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

@Composable
fun ChildHomeScreen(
    child: Child?,
    onOpenLessons: () -> Unit,
    onOpenRewards: () -> Unit,
    onContinuePlan: () -> Unit,
    onOpenParent: () -> Unit,
) {
    if (child == null) {
        EmptyState(
            title = stringResource(R.string.picker_empty_title),
            body = stringResource(R.string.picker_empty_body),
            modifier = Modifier.padding(DsSpacing.l),
        )
        return
    }
    val lang = child.lessonLanguage
    val plan = LessonCatalog.planLesson

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            AvatarGlyph(variant = child.avatarIndex, size = 44.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.home_greeting, child.nickname), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = stringResource(child.classLevel.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            onClick = onContinuePlan,
            shape = MaterialTheme.shapes.large,
            color = DsColor.Primary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(DsSpacing.l),
                verticalArrangement = Arrangement.spacedBy(DsSpacing.s),
            ) {
                Text(
                    text = stringResource(R.string.plan_heading),
                    style = MaterialTheme.typography.labelMedium,
                    color = DsColor.PrimarySubtleOnDark,
                )
                Text(
                    text = plan.title.forLanguage(lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = DsColor.OnPrimary,
                )
                Text(
                    text = stringResource(
                        R.string.plan_step,
                        localizeNumber(1, lang),
                        localizeNumber(plan.steps.size, lang),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DsColor.PrimarySubtleOnDark,
                )
                ProgressDots(
                    total = plan.steps.size,
                    current = 1,
                    progressDescription = stringResource(R.string.plan_progress_cd),
                )
                ChildActionButton(
                    text = stringResource(R.string.plan_cta),
                    onClick = onContinuePlan,
                    modifier = Modifier.fillMaxWidth().padding(top = DsSpacing.s),
                    containerColor = DsColor.OnPrimary,
                    contentColor = DsColor.Primary,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            DsCard(onClick = onOpenLessons, modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(DsSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(DsSpacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(DsColor.PrimaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = DsColor.Ink, modifier = Modifier.size(22.dp))
                    }
                    Text(text = stringResource(R.string.activity_lessons), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.lessons_ready, localizeNumber(LessonCatalog.totalLessons(), lang)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            DsCard(onClick = onOpenRewards, modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(DsSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(DsSpacing.xs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(DsColor.MangoLight, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = DsColor.Ink, modifier = Modifier.size(22.dp))
                    }
                    Text(text = stringResource(R.string.activity_rewards), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.rewards_first_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.coming_soon_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
            QuietButton(text = stringResource(R.string.activity_play), onClick = {}, enabled = false, modifier = Modifier.weight(1f))
            QuietButton(text = stringResource(R.string.activity_stories), onClick = {}, enabled = false, modifier = Modifier.weight(1f))
            QuietButton(text = stringResource(R.string.activity_draw), onClick = {}, enabled = false, modifier = Modifier.weight(1f))
        }

        DsCard(onClick = onOpenParent, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(DsSpacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = DsColor.Secondary, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.parent_corner), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.parent_locked_note),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(DsSpacing.s))
    }
}

@Preview(showBackground = true, name = "Child Home", widthDp = 412, heightDp = 900)
@Composable
private fun HomePreview() {
    DsTheme {
        ChildHomeScreen(
            child = Child("demo-1", "Haroon", ClassLevel.NURSERY, 0, "en"),
            onOpenLessons = {}, onOpenRewards = {}, onContinuePlan = {}, onOpenParent = {},
        )
    }
}
