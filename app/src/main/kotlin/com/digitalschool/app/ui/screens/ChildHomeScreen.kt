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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.StoryCatalog
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.ClayCharacterBounce
import com.digitalschool.app.ui.components.ClayCountBadge
import com.digitalschool.app.ui.components.ClayGuideStrip
import com.digitalschool.app.ui.components.ClayTile
import com.digitalschool.app.ui.components.ClayTileColors
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.components.clayGradient
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

/**
 * Child home — clay soft-3D design (v2): sky gradient, character strip, plump
 * gradient tiles. Every tile is a real destination; the count badge shows real data.
 */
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
    DsLandscapeFrame {
        if (child == null) {
            EmptyState(
                title = stringResource(R.string.picker_empty_title),
                body = stringResource(R.string.picker_empty_body),
                modifier = Modifier.padding(DsSpacing.l),
            )
            return@DsLandscapeFrame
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
                .padding(horizontal = DsSpacing.l, vertical = DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            // Header: big bubbly title + greeting + real-completion badge
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DsColor.HeaderBlue,
                    )
                    Text(
                        text = stringResource(R.string.home_greeting, child.nickname),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DsColor.InkSecondary,
                    )
                    Text(
                        text = stringResource(child.classLevel.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = DsColor.InkSecondary,
                    )
                }
                ClayCountBadge(
                    text = localizeNumber(doneCount, lang),
                    cd = stringResource(R.string.home_badge_cd, localizeNumber(doneCount, lang)),
                )
            }

            // Character strip: four clay friends with a springy bounce on tap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ClayCharacterBounce(0, 72.dp, stringResource(R.string.char_name_abc), onClick = { })
                ClayCharacterBounce(1, 72.dp, stringResource(R.string.char_name_alif), onClick = { })
                ClayCharacterBounce(2, 72.dp, stringResource(R.string.char_name_bey), onClick = { })
                ClayCharacterBounce(3, 72.dp, stringResource(R.string.char_name_jeem), onClick = { })
            }

            // Guide characters: Haroon, Zimal, Momo, Kiki, Bibi (approved originals)
            ClayGuideStrip()

            if (firstActivity != null && firstLesson != null) {
                Surface(
                    onClick = onContinuePlan,
                    shape = RoundedCornerShape(28.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(clayGradient(DsColor.ClayBlueTop, DsColor.ClayBlueBottom), RoundedCornerShape(28.dp))
                            .padding(DsSpacing.l),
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

            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                ClayTile(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = stringResource(R.string.activity_lessons),
                    subtitle = stringResource(
                        R.string.lessons_ready,
                        localizeNumber(LessonCatalog.totalLessons(child.classLevel), lang),
                    ),
                    colors = ClayTileColors(DsColor.ClayBlueTop, DsColor.ClayBlueBottom, Color.White, Color.White.copy(alpha = 0.8f)),
                    onClick = onOpenLessons,
                    modifier = Modifier.weight(1f).testTag("home-lessons"),
                )
                ClayTile(
                    icon = Icons.Filled.AutoStories,
                    title = stringResource(R.string.activity_stories),
                    subtitle = stringResource(R.string.stories_count, localizeNumber(StoryCatalog.stories.size, lang)),
                    colors = ClayTileColors(DsColor.ClayCoralTop, DsColor.ClayCoralBottom, Color.White, Color.White.copy(alpha = 0.8f)),
                    onClick = onOpenStories,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                ClayTile(
                    icon = Icons.Filled.SportsEsports,
                    title = stringResource(R.string.activity_play),
                    subtitle = stringResource(R.string.games_count, localizeNumber(1, lang)),
                    colors = ClayTileColors(DsColor.ClayMintTop, DsColor.ClayMintBottom, Color.White, Color.White.copy(alpha = 0.8f)),
                    onClick = onOpenGames,
                    modifier = Modifier.weight(1f),
                )
                ClayTile(
                    icon = Icons.Filled.Brush,
                    title = stringResource(R.string.activity_draw),
                    subtitle = stringResource(R.string.draw_card_sub),
                    colors = ClayTileColors(DsColor.ClayYellowTop, DsColor.ClayYellowBottom, DsColor.Ink, DsColor.Warning),
                    onClick = onOpenDraw,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                ClayTile(
                    icon = Icons.Filled.LocalLibrary,
                    title = stringResource(R.string.activity_reading),
                    subtitle = stringResource(R.string.reading_card_sub),
                    colors = ClayTileColors(DsColor.ClayPurpleTop, DsColor.ClayPurpleBottom, Color.White, Color.White.copy(alpha = 0.8f)),
                    onClick = onOpenReading,
                    modifier = Modifier.weight(1f),
                )
                ClayTile(
                    icon = Icons.Filled.Edit,
                    title = stringResource(R.string.activity_writing),
                    subtitle = stringResource(R.string.writing_card_sub),
                    colors = ClayTileColors(DsColor.ClayTealTop, DsColor.ClayTealBottom, Color.White, Color.White.copy(alpha = 0.8f)),
                    onClick = onOpenWriting,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                ClayTile(
                    icon = Icons.Filled.RecordVoiceOver,
                    title = stringResource(R.string.activity_speaking),
                    subtitle = stringResource(R.string.speaking_card_sub),
                    colors = ClayTileColors(Color.White, DsColor.Paper, DsColor.Ink, DsColor.InkSecondary),
                    iconTint = DsColor.ClayBlueBottom,
                    onClick = onOpenSpeaking,
                    modifier = Modifier.weight(1f),
                )
                ClayTile(
                    icon = Icons.Filled.Star,
                    title = stringResource(R.string.activity_rewards),
                    subtitle = stringResource(R.string.rewards_first_hint),
                    colors = ClayTileColors(DsColor.ClayOrangeTop, DsColor.ClayOrangeBottom, Color.White, Color.White.copy(alpha = 0.85f)),
                    onClick = onOpenRewards,
                    modifier = Modifier.weight(1f).testTag("home-rewards"),
                )
            }

            // Parent corner: calm white clay tile (parent-facing, not child-facing)
            Surface(
                onClick = onOpenParent,
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(clayGradient(Color.White, DsColor.Paper), RoundedCornerShape(28.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(DsSpacing.l),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = DsColor.Secondary, modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = stringResource(R.string.parent_corner), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.parent_locked_note),
                                style = MaterialTheme.typography.labelMedium,
                                color = DsColor.InkSecondary,
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DsColor.InkSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(DsSpacing.s))
        }
    }
}

@Preview(showBackground = true, name = "Child Home Clay", widthDp = 412, heightDp = 1100)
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
