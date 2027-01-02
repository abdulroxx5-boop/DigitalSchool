package com.digitalschool.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.LetterBuddies
import com.digitalschool.app.model.Subject
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.LetterBuddyPlates
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.ClayTileColors
import com.digitalschool.app.ui.components.clayGradient
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

/**
 * Subject identity for pack subject ids. Packs ship ids like `subject-english-p1`,
 * `subject-islamiyat-p6`, …, so the token is normalized first (strip `subject-` and the
 * `-pN` pack suffix) and only then mapped — matching the raw id against bare tokens made
 * every pack subject fall through to Science. Legacy bare ids (`english`, …) still work.
 * All 15 shipped pack subjects are covered explicitly; only a truly unknown token falls
 * back to Science.
 */
internal fun subjectToken(id: String): String =
    id.removePrefix("subject-").replace(Regex("-p\\d+$"), "")

internal fun subjectNameRes(id: String) = when (subjectToken(id)) {
    "english" -> R.string.subject_english
    "urdu" -> R.string.subject_urdu
    "maths" -> R.string.subject_maths
    "science" -> R.string.subject_science
    "gk" -> R.string.subject_gk
    "islamiyat" -> R.string.subject_islamiyat
    "qaida", "qada" -> R.string.subject_qaida
    "art" -> R.string.subject_art
    "computer" -> R.string.subject_computer
    "evs" -> R.string.subject_evs
    "life" -> R.string.subject_life
    "social" -> R.string.subject_social
    "rhymes" -> R.string.subject_rhymes
    "health" -> R.string.subject_health
    "communication" -> R.string.subject_communication
    else -> R.string.subject_science
}

internal fun subjectIcon(id: String): ImageVector = when (subjectToken(id)) {
    "english" -> Icons.AutoMirrored.Filled.MenuBook
    "urdu" -> Icons.Filled.Chat
    "maths" -> Icons.Filled.Calculate
    "science" -> Icons.Filled.Science
    "gk" -> Icons.Filled.Public
    "islamiyat" -> Icons.Filled.Mosque
    "qaida", "qada" -> Icons.Filled.AutoStories
    "art" -> Icons.Filled.Palette
    "computer" -> Icons.Filled.Computer
    "evs" -> Icons.Filled.Eco
    "life" -> Icons.Filled.VolunteerActivism
    "social" -> Icons.Filled.People
    "rhymes" -> Icons.Filled.MusicNote
    "health" -> Icons.Filled.Favorite
    "communication" -> Icons.Filled.Forum
    else -> Icons.Filled.Science
}

internal fun subjectGrad(id: String): ClayTileColors {
    fun clay(top: Color, bottom: Color) = ClayTileColors(top, bottom, Color.White, Color.White.copy(alpha = 0.8f))
    return when (subjectToken(id)) {
        "english" -> clay(DsColor.ClayBlueTop, DsColor.ClayBlueBottom)
        "urdu" -> clay(DsColor.ClayCoralTop, DsColor.ClayCoralBottom)
        "maths" -> ClayTileColors(DsColor.ClayYellowTop, DsColor.ClayYellowBottom, DsColor.Ink, DsColor.Warning)
        "science" -> clay(DsColor.ClayMintTop, DsColor.ClayMintBottom)
        "gk" -> clay(DsColor.ClayTealTop, DsColor.ClayTealBottom)
        "islamiyat" -> clay(DsColor.ClayPurpleTop, DsColor.ClayPurpleBottom)
        "qaida", "qada" -> clay(DsColor.ClayOrangeTop, DsColor.ClayOrangeBottom)
        "art" -> clay(DsColor.ClayBlueTop, DsColor.ClayBlueBottom)
        "computer" -> clay(DsColor.ClayCoralTop, DsColor.ClayCoralBottom)
        "evs" -> clay(DsColor.ClayYellowTop, DsColor.ClayYellowBottom)
        "life" -> clay(DsColor.ClayMintTop, DsColor.ClayMintBottom)
        "social" -> clay(DsColor.ClayTealTop, DsColor.ClayTealBottom)
        "rhymes" -> clay(DsColor.ClayPurpleTop, DsColor.ClayPurpleBottom)
        "health" -> clay(DsColor.ClayOrangeTop, DsColor.ClayOrangeBottom)
        "communication" -> clay(DsColor.ClayBlueTop, DsColor.ClayBlueBottom)
        else -> clay(DsColor.ClayMintTop, DsColor.ClayMintBottom)
    }
}

@Composable
fun LessonsHubScreen(onOpenSubject: (String) -> Unit, onBack: () -> Unit) {
    DsLandscapeFrame {
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val classLevel = AppStore.currentChild?.classLevel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                    modifier = Modifier.testTag("screen-back"),
                )
                SectionHeader(text = stringResource(R.string.lessons_title))
            }

            when {
                LessonCatalog.loadFailed -> {
                    StateBanner(kind = BannerKind.ERROR, text = stringResource(R.string.content_error_body))
                    EmptyState(
                        title = stringResource(R.string.content_error_title),
                        body = stringResource(R.string.content_error_body),
                    )
                    ChildActionButton(
                        text = stringResource(R.string.content_retry),
                        onClick = { AppStore.retryCatalog() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                !LessonCatalog.isLoaded -> {
                    Text(
                        text = stringResource(R.string.content_loading),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                else -> {
                    val subjects = if (classLevel != null) LessonCatalog.subjectsFor(classLevel) else LessonCatalog.subjects
                    if (subjects.isEmpty()) {
                        EmptyState(
                            title = stringResource(R.string.content_error_title),
                            body = stringResource(R.string.content_error_body),
                        )
                    }
                    subjects.forEach { subject ->
                        ClayListCard(
                            onClick = { onOpenSubject(subject.id) },
                            modifier = Modifier.fillMaxWidth().testTag("subject-${subject.id}"),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(clayGradient(subjectGrad(subject.id).top, subjectGrad(subject.id).bottom), RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(subjectIcon(subject.id), contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = stringResource(subjectNameRes(subject.id)), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = stringResource(
                                            R.string.lessons_count,
                                            localizeNumber(LessonCatalog.lessonsIn(subject, classLevel), lang),
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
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
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectLessonsScreen(subjectId: String, onOpenLesson: (String) -> Unit, onBack: () -> Unit) {
    DsLandscapeFrame {
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val classLevel = AppStore.currentChild?.classLevel
        val completed = AppStore.completedForCurrentChild
        val subject: Subject? = LessonCatalog.subjectById(subjectId)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                    modifier = Modifier.testTag("screen-back"),
                )
                if (subject != null) {
                    SectionHeader(text = stringResource(subjectNameRes(subject.id)))
                }
            }
            if (subject == null) {
                EmptyState(
                    title = stringResource(R.string.lesson_missing_title),
                    body = stringResource(R.string.lesson_missing_body),
                )
                return@Column
            }
            // Letter buddies live in the English chamber and the Qaida hall only
            // (docs/design/universe/05_CHARACTER_SYSTEM.md §7). They stand at their letter
            // plates and pose — the captions and the bundled clips carry every line.
            val buddies = LetterBuddies.buddiesForSubject(subjectId)
            if (buddies.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.l),
                    modifier = Modifier.testTag("subject-buddies"),
                ) {
                    LetterBuddyPlates(buddies = buddies, size = if (buddies.size > 1) 72.dp else 96.dp)
                    Text(
                        text = stringResource(R.string.buddy_plates_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            subject.chapters.forEach { chapter ->
                val lessons = chapter.lessons.filter { classLevel == null || classLevel in it.classes }
                if (lessons.isEmpty()) return@forEach
                SectionHeader(text = chapter.title.forLanguage(lang), modifier = Modifier.padding(top = DsSpacing.s))
                lessons.forEach { lesson ->
                    val isCompleted = lesson.id in completed
                    ClayListCard(
                        onClick = { onOpenLesson(lesson.id) },
                        modifier = Modifier.fillMaxWidth().testTag("lesson-${lesson.id}"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = lesson.title.forLanguage(lang), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = stringResource(R.string.steps_count, localizeNumber(lesson.steps.size, lang)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isCompleted) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = stringResource(R.string.completed_label),
                                    tint = DsColor.Success,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonMissingScreen(onBack: () -> Unit) {
    DsLandscapeFrame {
        LessonMissingContent(onBack = onBack)
    }
}

/**
 * The missing-lesson state on its own, without the landscape shell.
 *
 * A screen that already sits inside a frame (the story reader) reuses this instead of nesting a
 * second deck inside the first.
 */
@Composable
internal fun LessonMissingContent(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            )
            SectionHeader(text = stringResource(R.string.lesson_missing_title))
        }
        EmptyState(
            title = stringResource(R.string.lesson_missing_title),
            body = stringResource(R.string.lesson_missing_body),
        )
    }
}

@Preview(showBackground = true, name = "Lessons hub", widthDp = 412)
@Composable
private fun HubPreview() {
    DsTheme { LessonsHubScreen(onOpenSubject = {}, onBack = {}) }
}

@Preview(showBackground = true, name = "Subject lessons", widthDp = 412)
@Composable
private fun SubjectPreview() {
    DsTheme { SubjectLessonsScreen(subjectId = "english", onOpenLesson = {}, onBack = {}) }
}

@Suppress("unused")
private val sampleClass = ClassLevel.PLAYGROUP
