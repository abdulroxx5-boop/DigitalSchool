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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.StoryCatalog
import com.digitalschool.app.ui.components.AvatarGlyph
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CourtyardHero
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.ProgressDots
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

@Composable
fun ChildHomeScreen(
    child: Child?,
    onOpenLessons: () -> Unit,
    onOpenStories: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenDraw: () -> Unit,
    onOpenReading: () -> Unit,
    onOpenWriting: () -> Unit,
    onOpenSpeaking: () -> Unit,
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
    val completed = AppStore.completedForCurrentChild
    val today = remember { java.time.LocalDate.now() }
    val activities = remember(child.classLevel, AppStore.completionHistory.size) {
        com.digitalschool.app.model.TodayPlan.activitiesFor(
            classLevel = child.classLevel,
            completionsByLesson = AppStore.completionHistoryForChild(child.id),
            today = today,
        )
    }
    val firstActivity = activities.firstOrNull()
    val firstLesson = firstActivity?.let { LessonCatalog.subjectOfLesson(it.lessonId)?.let { s -> LessonCatalog.lessonById(s.id, it.lessonId) } }
    val planMinutes = activities.sumOf { it.estimatedMinutes }
    val hasRevision = activities.any { it.kind == com.digitalschool.app.engine.PlanActivityKind.REVISION }
    val (doneCount, totalCount) = LessonCatalog.progressFor(child.classLevel, completed)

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

        CourtyardHero(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            description = stringResource(R.string.home_hero_cd),
        )

        if (firstActivity != null && firstLesson != null) {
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
                        text = stringResource(if (hasRevision) R.string.plan_revision_heading else R.string.plan_heading),
                        style = MaterialTheme.typography.labelMedium,
                        color = DsColor.PrimarySubtleOnDark,
                    )
                    Text(
                        text = firstLesson.title.forLanguage(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = DsColor.OnPrimary,
                    )
                    Text(
                        text = stringResource(
                            R.string.plan_activities_n,
                            localizeNumber(activities.size, lang),
                            localizeNumber(planMinutes, lang),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DsColor.PrimarySubtleOnDark,
                    )
                    Text(
                        text = stringResource(
                            R.string.plan_completed_n,
                            localizeNumber(doneCount, lang),
                            localizeNumber(totalCount, lang),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = DsColor.PrimarySubtleOnDark,
                    )
                    ChildActionButton(
                        text = stringResource(R.string.plan_cta),
                        onClick = onContinuePlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = DsSpacing.s),
                        containerColor = DsColor.OnPrimary,
                        contentColor = DsColor.Primary,
                    )
                }
            }
        } else if (LessonCatalog.isLoaded) {
            StateBanner(kind = BannerKind.SUCCESS, text = stringResource(R.string.plan_all_done))
        } else {
            StateBanner(
                kind = if (LessonCatalog.loadFailed) BannerKind.ERROR else BannerKind.INFO,
                text = stringResource(if (LessonCatalog.loadFailed) R.string.content_error_body else R.string.content_loading),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            HomeTile(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                bg = DsColor.PrimaryContainer,
                title = stringResource(R.string.activity_lessons),
                subtitle = stringResource(
                    R.string.lessons_ready,
                    localizeNumber(LessonCatalog.totalLessons(child.classLevel), lang),
                ),
                onClick = onOpenLessons,
                modifier = Modifier.weight(1f),
            )
            HomeTile(
                icon = Icons.Filled.AutoStories,
                bg = DsColor.Sky,
                title = stringResource(R.string.activity_stories),
                subtitle = stringResource(R.string.stories_count, localizeNumber(StoryCatalog.stories.size, lang)),
                onClick = onOpenStories,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            HomeTile(
                icon = Icons.Filled.SportsEsports,
                bg = DsColor.MangoLight,
                title = stringResource(R.string.activity_play),
                subtitle = stringResource(R.string.games_count, localizeNumber(1, lang)),
                onClick = onOpenGames,
                modifier = Modifier.weight(1f),
            )
            HomeTile(
                icon = Icons.Filled.Brush,
                bg = DsColor.ErrorContainer,
                title = stringResource(R.string.activity_draw),
                subtitle = stringResource(R.string.draw_card_sub),
                onClick = onOpenDraw,
                modifier = Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            HomeTile(
                icon = Icons.Filled.LocalLibrary,
                bg = DsColor.Sky,
                title = stringResource(R.string.activity_reading),
                subtitle = stringResource(R.string.reading_card_sub),
                onClick = onOpenReading,
                modifier = Modifier.weight(1f),
            )
            HomeTile(
                icon = Icons.Filled.Edit,
                bg = DsColor.PrimaryContainer,
                title = stringResource(R.string.activity_writing),
                subtitle = stringResource(R.string.writing_card_sub),
                onClick = onOpenWriting,
                modifier = Modifier.weight(1f),
            )
        }

        DsCard(onClick = onOpenSpeaking, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(DsSpacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(DsColor.SecondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = DsColor.Secondary, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.activity_speaking), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.speaking_card_sub),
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

        DsCard(onClick = onOpenRewards, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(DsSpacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = DsColor.MangoDeep, modifier = Modifier.size(22.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.activity_rewards), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.rewards_first_hint),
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

@Composable
private fun HomeTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DsCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.padding(DsSpacing.m),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = DsColor.Ink, modifier = Modifier.size(22.dp))
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, name = "Child Home", widthDp = 412, heightDp = 980)
@Composable
private fun HomePreview() {
    DsTheme {
        ChildHomeScreen(
            child = Child("demo-1", "Haroon", ClassLevel.NURSERY, 0, "en"),
            onOpenLessons = {}, onOpenStories = {}, onOpenGames = {}, onOpenDraw = {},
            onOpenReading = {}, onOpenWriting = {}, onOpenSpeaking = {},
            onOpenRewards = {}, onContinuePlan = {}, onOpenParent = {},
        )
    }
}
