package com.digitalschool.app.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.Child
import com.digitalschool.app.ui.components.AvatarGlyph
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.DsChip
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StatCard
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

@Composable
fun ParentDashboardScreen(onBack: () -> Unit, onOpenSettings: () -> Unit) {
    val lessons = AppStore.countOf(AppStore.SessionEventType.LESSON_COMPLETED)
    val games = AppStore.countOf(AppStore.SessionEventType.GAME_PLAYED)
    val drawings = AppStore.countOf(AppStore.SessionEventType.DRAWING_SAVED)
    val stories = AppStore.countOf(AppStore.SessionEventType.STORY_OPENED)
    val child = AppStore.currentChild

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
            SectionHeader(text = stringResource(R.string.parent_dashboard_title), modifier = Modifier.weight(1f))
            QuietButton(text = stringResource(R.string.parent_open_settings), onClick = onOpenSettings)
        }

        if (child != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                AvatarGlyph(variant = child.avatarIndex, size = 36.dp)
                Text(
                    text = stringResource(R.string.parent_viewing_child, child.nickname),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            StatCard(label = stringResource(R.string.parent_stats_lessons), value = lessons.toString(), modifier = Modifier.weight(1f))
            StatCard(label = stringResource(R.string.parent_stats_games), value = games.toString(), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
            StatCard(label = stringResource(R.string.parent_stats_drawings), value = drawings.toString(), modifier = Modifier.weight(1f))
            StatCard(label = stringResource(R.string.parent_stats_stories), value = stories.toString(), modifier = Modifier.weight(1f))
        }

        // Real weekly aggregate + changing mastery signals, from the completion history only.
        val today = remember { java.time.LocalDate.now() }
        val history = AppStore.completionHistoryForChild(AppStore.currentChildId)
        val flatHistory = history.values.flatten()
        val weekCount = com.digitalschool.app.engine.LearningStats.completionsWithin(flatHistory, today, days = 7)
        StateBanner(
            kind = BannerKind.INFO,
            text = stringResource(R.string.parent_week_completed, weekCount.toString()),
        )
        if (flatHistory.isEmpty()) {
            Text(
                text = stringResource(R.string.parent_no_mastery_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val needsPractice = history.entries.mapNotNull { (lessonId, records) ->
                val score = com.digitalschool.app.engine.Mastery.score(records)
                if (score < com.digitalschool.app.engine.Mastery.PRACTICE_THRESHOLD) lessonId else null
            }
            val strong = history.entries.mapNotNull { (lessonId, records) ->
                val score = com.digitalschool.app.engine.Mastery.score(records)
                if (score >= com.digitalschool.app.engine.Mastery.STRONG_THRESHOLD) lessonId else null
            }
            if (needsPractice.isNotEmpty()) {
                SectionHeader(text = stringResource(R.string.parent_needs_practice), modifier = Modifier.padding(top = DsSpacing.s))
                needsPractice.forEach { lessonId ->
                    Text(
                        text = lessonTitle(lessonId),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = DsSpacing.m),
                    )
                }
            }
            if (strong.isNotEmpty()) {
                SectionHeader(text = stringResource(R.string.parent_going_strong), modifier = Modifier.padding(top = DsSpacing.s))
                strong.forEach { lessonId ->
                    Text(
                        text = lessonTitle(lessonId),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = DsSpacing.m),
                    )
                }
            }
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

/** Parent settings: interface language switch and per-child management with confirmed deletion. */
@Composable
fun ParentSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var banner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<Child?>(null) }
    var confirmText by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
            SectionHeader(text = stringResource(R.string.parent_settings_title))
        }

        banner?.let { (kind, text) -> StateBanner(kind = kind, text = text) }

        SectionHeader(text = stringResource(R.string.settings_language))
        Text(
            text = stringResource(R.string.settings_language_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            DsChip(
                text = stringResource(R.string.lang_system),
                selected = current.isEmpty(),
                onClick = { AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.getEmptyLocaleList()) },
            )
            DsChip(
                text = stringResource(R.string.lang_english),
                selected = current.startsWith("en"),
                onClick = { AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.forLanguageTags("en")) },
            )
            DsChip(
                text = stringResource(R.string.lang_urdu),
                selected = current.startsWith("ur"),
                onClick = { AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.forLanguageTags("ur")) },
            )
        }

        SectionHeader(text = stringResource(R.string.parent_children_title), modifier = Modifier.padding(top = DsSpacing.s))
        val children = AppStore.children.toList()
        if (children.isEmpty()) {
            Text(
                text = stringResource(R.string.picker_empty_title),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        children.forEach { child ->
            DsCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(DsSpacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    AvatarGlyph(variant = child.avatarIndex, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = child.nickname, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(child.classLevel.labelRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (child.id == AppStore.currentChildId) {
                        DsChip(text = stringResource(R.string.active_child), selected = true)
                    } else {
                        QuietButton(
                            text = stringResource(R.string.switch_child),
                            onClick = { AppStore.setCurrentChild(child.id) },
                        )
                    }
                    Surface(
                        onClick = { deleteTarget = child; confirmText = "" },
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.delete_child_cd),
                                tint = DsColor.Error,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_records_note))
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_child_title, target.nickname)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                    Text(stringResource(R.string.delete_child_body))
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        label = { Text(stringResource(R.string.delete_child_type_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = confirmText.trim() == target.nickname && !deleting,
                    onClick = {
                        deleting = true
                        AppStore.deleteChild(target.id) { ok ->
                            deleting = false
                            deleteTarget = null
                            banner = if (ok) {
                                BannerKind.SUCCESS to context.getString(R.string.child_deleted, target.nickname)
                            } else {
                                BannerKind.ERROR to context.getString(R.string.delete_child_failed)
                            }
                        }
                    },
                ) { Text(stringResource(R.string.delete_child_confirm), color = DsColor.Error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.gallery_cancel)) }
            },
        )
    }
}

private fun eventLabelRes(type: AppStore.SessionEventType): Int = when (type) {
    AppStore.SessionEventType.LESSON_COMPLETED -> R.string.event_lesson_completed
    AppStore.SessionEventType.GAME_PLAYED -> R.string.event_game_played
    AppStore.SessionEventType.DRAWING_SAVED -> R.string.event_drawing_saved
    AppStore.SessionEventType.DRAWING_DELETED -> R.string.event_drawing_deleted
    AppStore.SessionEventType.STORY_OPENED -> R.string.event_story_opened
    AppStore.SessionEventType.READING_COMPLETED -> R.string.event_reading_completed
    AppStore.SessionEventType.WRITING_COMPLETED -> R.string.event_writing_completed
    AppStore.SessionEventType.SPEAKING_PRACTICED -> R.string.event_speaking_practiced
}

/** Lesson titles for mastery lists come from the loaded pack; unknown IDs degrade honestly. */
private fun lessonTitle(lessonId: String): String =
    com.digitalschool.app.model.LessonCatalog.subjectOfLesson(lessonId)
        ?.let { subject -> com.digitalschool.app.model.LessonCatalog.lessonById(subject.id, lessonId) }
        ?.title?.en ?: lessonId

@Preview(showBackground = true, name = "Parent dashboard", widthDp = 412)
@Composable
private fun DashboardPreview() {
    DsTheme { ParentDashboardScreen(onBack = {}, onOpenSettings = {}) }
}

@Preview(showBackground = true, name = "Parent settings", widthDp = 412, heightDp = 780)
@Composable
private fun SettingsPreview() {
    DsTheme { ParentSettingsScreen(onBack = {}) }
}
