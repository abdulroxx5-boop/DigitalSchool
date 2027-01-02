package com.digitalschool.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.BuildConfig
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.data.BackupCodec
import com.digitalschool.app.data.BackupPayload
import com.digitalschool.app.data.CatalogStore
import com.digitalschool.app.data.PdfWriters
import com.digitalschool.app.data.VoiceSettingsStore
import com.digitalschool.app.engine.Certificates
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
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ParentDashboardScreen(onBack: () -> Unit, onOpenSettings: () -> Unit) {
    DsLandscapeFrame {
        val lessons = AppStore.countOf(AppStore.SessionEventType.LESSON_COMPLETED)
        val games = AppStore.countOf(AppStore.SessionEventType.GAME_PLAYED)
        val drawings = AppStore.countOf(AppStore.SessionEventType.DRAWING_SAVED)
        val stories = AppStore.countOf(AppStore.SessionEventType.STORY_OPENED)
        val child = AppStore.currentChild
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var toolsBanner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }
        var certToExport by remember { mutableStateOf<CertExport?>(null) }
        val dateFormatter = remember { java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM) }

        val reportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) {
                scope.launch {
                    val content = buildReportContent(context)
                    val ok = PdfWriters.writeReport(context, uri, content, java.time.LocalDate.now().format(dateFormatter))
                    toolsBanner = if (ok) {
                        BannerKind.SUCCESS to context.getString(R.string.report_generated)
                    } else {
                        BannerKind.ERROR to context.getString(R.string.report_failed)
                    }
                }
            }
        }
        val certLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            val export = certToExport
            if (uri != null && export != null) {
                scope.launch {
                    val ok = PdfWriters.writeCertificate(context, uri, export.childName, export.title, export.subtitle, export.earnedOn)
                    toolsBanner = if (ok) {
                        BannerKind.SUCCESS to context.getString(R.string.cert_pdf_saved)
                    } else {
                        BannerKind.ERROR to context.getString(R.string.cert_pdf_failed)
                    }
                }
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
                StatCard(
                    label = stringResource(R.string.parent_stats_screen_time),
                    value = screenTimeMinutes(AppStore.todayScreenTimeMillis()),
                    modifier = Modifier.weight(1f),
                )
                StatCard(label = stringResource(R.string.parent_stats_drawings), value = drawings.toString(), modifier = Modifier.weight(1f))
                StatCard(label = stringResource(R.string.parent_stats_stories), value = stories.toString(), modifier = Modifier.weight(1f))
            }
            val todayLimitMinutes = AppStore.dailyLimitMinutes(AppStore.currentChildId)
            if (todayLimitMinutes > 0 && child != null) {
                Text(
                    text = stringResource(
                        R.string.time_limit_today,
                        (AppStore.todayScreenTimeMillis() / 60_000L).toInt(),
                        todayLimitMinutes,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            toolsBanner?.let { (kind, text) -> StateBanner(kind = kind, text = text) }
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

            // Certificates: earned states come from real completion history; locked ones state their requirement.
            SectionHeader(text = stringResource(R.string.tools_certificates_title), modifier = Modifier.padding(top = DsSpacing.s))
            val subjects = CatalogStore.subjects
            if (subjects == null) {
                Text(
                    text = stringResource(R.string.cert_pack_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val certificateResults = remember(subjects, history) {
                    val idsPerSubject = subjects.associate { s ->
                        s.id to s.chapters.flatMap { c -> c.lessons }.map { it.id }.toSet()
                    }
                    val completed = history.keys
                    Certificates.evaluate(
                        history = history.values.flatten(),
                        today = today,
                        completedPerSubject = idsPerSubject.mapValues { (_, ids) -> ids.count { it in completed } },
                        totalPerSubject = idsPerSubject.mapValues { it.value.size },
                        lessonIdsPerSubject = idsPerSubject,
                    )
                }
                Text(
                    text = stringResource(R.string.cert_save_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                certificateResults.forEach { result ->
                    val earned = result.earnedOn != null
                    val titleText = stringResource(certTitleRes(result.certificateId))
                    val subtitleText = stringResource(R.string.cert_pdf_heading)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (earned) {
                                    Modifier.clickable {
                                        certToExport = CertExport(
                                            childName = child?.nickname ?: "",
                                            title = titleText,
                                            subtitle = subtitleText,
                                            earnedOn = result.earnedOn!!,
                                        )
                                        certLauncher.launch("digital-school-certificate-${result.certificateId}.pdf")
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(vertical = DsSpacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    ) {
                        Icon(
                            imageVector = if (earned) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (earned) DsColor.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp),
                        )
                        Column {
                            Text(text = titleText, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = if (earned) {
                                    stringResource(R.string.cert_earned_on, result.earnedOn!!.format(dateFormatter))
                                } else {
                                    stringResource(R.string.cert_locked, stringResource(certRequirementRes(result.certificateId)))
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Printable learning report — the same honest numbers the dashboard shows, as a PDF.
            SectionHeader(text = stringResource(R.string.report_title), modifier = Modifier.padding(top = DsSpacing.s))
            QuietButton(
                text = stringResource(R.string.report_export_pdf),
                onClick = { reportLauncher.launch("digital-school-report.pdf") },
            )

            SectionHeader(text = stringResource(R.string.parent_recent), modifier = Modifier.padding(top = DsSpacing.s))
            val events = AppStore.recentEvents(8)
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
}

/** Parent settings: interface language switch, per-child management, content health and backup/restore. */
@Composable
fun ParentSettingsScreen(onBack: () -> Unit, onOpenMomo3d: () -> Unit = {}) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var banner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }
        var deleteTarget by remember { mutableStateOf<Child?>(null) }
        var confirmText by remember { mutableStateOf("") }
        var deleting by remember { mutableStateOf(false) }
        var pendingRestore by remember { mutableStateOf<Pair<BackupPayload, String>?>(null) }

        val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                AppStore.exportBackup { json ->
                    if (json == null) {
                        banner = BannerKind.ERROR to context.getString(R.string.backup_failed)
                    } else {
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                try {
                                    context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                                        out.write(json.toByteArray(Charsets.UTF_8))
                                    } != null
                                } catch (e: Exception) {
                                    false
                                }
                            }
                            banner = if (ok) {
                                BannerKind.SUCCESS to context.getString(R.string.backup_saved)
                            } else {
                                BannerKind.ERROR to context.getString(R.string.backup_failed)
                            }
                        }
                    }
                }
            }
        }
        val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val text = withContext(Dispatchers.IO) {
                        try {
                            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        } catch (e: Exception) {
                            null
                        }
                    }
                    when {
                        text == null -> banner = BannerKind.ERROR to context.getString(R.string.backup_read_failed)
                        else -> when (val decoded = BackupCodec.decode(text)) {
                            is BackupCodec.DecodeResult.Malformed ->
                                banner = BannerKind.ERROR to context.getString(R.string.backup_invalid, decoded.reason)
                            is BackupCodec.DecodeResult.Success -> pendingRestore = decoded.payload to text
                        }
                    }
                }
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

            // Bundled narration coverage: what share of registered lesson/story lines have an
            // offline MP3 clip. Captions always play regardless; nothing is synthesized at runtime
            // and nothing leaves the device.
            SectionHeader(text = stringResource(R.string.settings_voice_title), modifier = Modifier.padding(top = DsSpacing.s))
            val voiceSettings = VoiceSettingsStore(context)
            var voiceOn by remember { mutableStateOf(true) }
            // Read the persisted toggle once from DataStore (suspend is safe inside LaunchedEffect).
            LaunchedEffect(voiceSettings) {
                voiceOn = voiceSettings.current()
            }
            LaunchedEffect(voiceOn) {
                com.digitalschool.app.audio.NarrationPlayer.setEnabled(voiceOn)
                scope.launch { voiceSettings.setEnabled(voiceOn) }
            }
            val reg = com.digitalschool.app.audio.NarrationRegistry
            val total = reg.totalCount()
            val synthetic = reg.syntheticCount()
            Text(
                text = stringResource(R.string.narration_coverage_summary, total, synthetic),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                DsChip(
                    text = stringResource(R.string.voice_on),
                    selected = voiceOn,
                    onClick = {
                        voiceOn = true
                        com.digitalschool.app.audio.NarrationPlayer.setEnabled(true)
                        scope.launch { VoiceSettingsStore(context).setEnabled(true) }
                    },
                )
                DsChip(
                    text = stringResource(R.string.voice_off),
                    selected = !voiceOn,
                    onClick = {
                        voiceOn = false
                        com.digitalschool.app.audio.NarrationPlayer.setEnabled(false)
                        scope.launch { VoiceSettingsStore(context).setEnabled(false) }
                    },
                )
            }
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.narration_offline_note))

            // 3D pilot entry point: kept out of the child flow until the pilot passes review.
            SectionHeader(text = stringResource(R.string.momo3d_parent_section), modifier = Modifier.padding(top = DsSpacing.s))
            QuietButton(text = stringResource(R.string.momo3d_parent_row), onClick = onOpenMomo3d)

            SectionHeader(text = stringResource(R.string.parent_children_title), modifier = Modifier.padding(top = DsSpacing.s))
            Text(
                text = stringResource(R.string.settings_time_limit_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                    Column(modifier = Modifier.padding(DsSpacing.m)) {
                    Row(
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
                    // Daily screen-time limit for this child (0 = no limit).
                    Spacer(modifier = Modifier.height(DsSpacing.m))
                    Text(
                        text = stringResource(R.string.settings_time_limit_title),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.height(DsSpacing.s))
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                        val currentLimit = AppStore.dailyLimitMinutes(child.id)
                        listOf(0, 15, 30).forEach { minutes ->
                            DsChip(
                                text = if (minutes == 0) {
                                    stringResource(R.string.time_limit_off)
                                } else {
                                    stringResource(R.string.time_limit_minutes, minutes)
                                },
                                selected = currentLimit == minutes,
                                onClick = { AppStore.setDailyLimit(child.id, minutes) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(DsSpacing.s))
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                        val currentLimit = AppStore.dailyLimitMinutes(child.id)
                        listOf(60, 90, 120).forEach { minutes ->
                            DsChip(
                                text = stringResource(R.string.time_limit_minutes, minutes),
                                selected = currentLimit == minutes,
                                onClick = { AppStore.setDailyLimit(child.id, minutes) },
                            )
                        }
                    }
                    }
                }
            }

            // Content health: the real pack state, shown honestly with retry — never a silent fallback.
            SectionHeader(text = stringResource(R.string.health_title), modifier = Modifier.padding(top = DsSpacing.s))
            val subjects = CatalogStore.subjects
            if (subjects != null) {
                val lessonCount = subjects.sumOf { s -> s.chapters.sumOf { c -> c.lessons.size } }
                StateBanner(
                    kind = BannerKind.SUCCESS,
                    text = stringResource(R.string.health_ok, subjects.size.toString(), lessonCount.toString()),
                )
            } else if (CatalogStore.loadFailed) {
                StateBanner(kind = BannerKind.ERROR, text = stringResource(R.string.health_failed))
                QuietButton(text = stringResource(R.string.health_retry), onClick = { AppStore.retryCatalog() })
            } else {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.health_checking))
            }

            // Backup/restore: device-local JSON via SAF; restore always creates NEW profiles.
            SectionHeader(text = stringResource(R.string.backup_title), modifier = Modifier.padding(top = DsSpacing.s))
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.backup_note))
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                QuietButton(
                    text = stringResource(R.string.backup_export),
                    onClick = { backupLauncher.launch("digital-school-backup.json") },
                    modifier = Modifier.weight(1f),
                )
                QuietButton(
                    text = stringResource(R.string.backup_import),
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Build identity (docs/RELEASE.md §1): which build is installed on this device?
            // The signing key is disclosed here too, so an alpha/test build is never mistaken
            // for a store build once the owner's release keystore is wired in.
            SectionHeader(text = stringResource(R.string.about_build_title), modifier = Modifier.padding(top = DsSpacing.s))
            StateBanner(
                kind = BannerKind.INFO,
                text = stringResource(
                    R.string.about_build_info,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.BUILD_COMMIT,
                    BuildConfig.BUILD_TIME,
                ),
                modifier = Modifier.testTag("build-info"),
            )
            StateBanner(
                kind = BannerKind.INFO,
                text = stringResource(
                    if (BuildConfig.IS_PRODUCTION_SIGNED) {
                        R.string.about_build_signed_production
                    } else {
                        R.string.about_build_signed_test
                    },
                ),
                modifier = Modifier.testTag("build-signing"),
            )

            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_records_note))
        }

        pendingRestore?.let { (payload, text) ->
            AlertDialog(
                onDismissRequest = { pendingRestore = null },
                title = { Text(stringResource(R.string.backup_import_confirm_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.backup_import_confirm_body,
                            payload.children.size.toString(),
                        ),
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pendingRestore = null
                            AppStore.importBackup(text) { outcome ->
                                banner = when (outcome) {
                                    is AppStore.ImportOutcome.Imported -> BannerKind.SUCCESS to
                                        context.getString(R.string.backup_imported, outcome.childrenCount.toString(), outcome.rowCount.toString())
                                    is AppStore.ImportOutcome.Invalid -> BannerKind.ERROR to
                                        context.getString(R.string.backup_invalid, outcome.problems.take(2).joinToString("; "))
                                    AppStore.ImportOutcome.Failed -> BannerKind.ERROR to context.getString(R.string.backup_failed)
                                }
                            }
                        },
                    ) { Text(stringResource(R.string.backup_confirm)) }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRestore = null }) { Text(stringResource(R.string.gallery_cancel)) }
                },
            )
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

/** Formats accumulated screen-time millis as whole minutes. Honest: never rounds up to impress. */
private fun screenTimeMinutes(millis: Long): String {
    val minutes = millis / 60000
    return if (minutes == 0L) "0 min" else "$minutes min"
}

/** Certificate chosen for PDF export, with display strings resolved ahead of the SAF launch. */
private data class CertExport(val childName: String, val title: String, val subtitle: String, val earnedOn: java.time.LocalDate)

private fun certTitleRes(id: String): Int = when (id) {
    Certificates.FIRST_STEPS -> R.string.cert_first_steps
    Certificates.TEN_LESSONS -> R.string.cert_ten_lessons
    Certificates.WEEK_OF_LEARNING -> R.string.cert_week_of_learning
    Certificates.SUBJECT_STAR -> R.string.cert_subject_star
    else -> R.string.cert_first_steps
}

private fun certRequirementRes(id: String): Int = when (id) {
    Certificates.FIRST_STEPS -> R.string.cert_first_steps_req
    Certificates.TEN_LESSONS -> R.string.cert_ten_lessons_req
    Certificates.WEEK_OF_LEARNING -> R.string.cert_week_of_learning_req
    Certificates.SUBJECT_STAR -> R.string.cert_subject_star_req
    else -> R.string.cert_first_steps_req
}

/** Builds the report from live state at export time — labels localized, data never invented. */
private fun buildReportContent(context: android.content.Context): com.digitalschool.app.engine.ReportBuilder.Content {
    val history = AppStore.completionHistoryForChild(AppStore.currentChildId)
    // True DB totals (GROUP BY over all rows) — the session log is only a 100-row window.
    val eventCounts = AppStore.eventCounts.mapKeys { it.key.name }
    val labels = com.digitalschool.app.engine.ReportBuilder.Labels(
        generated = context.getString(R.string.report_generated_label),
        week = context.getString(R.string.report_week_label),
        total = context.getString(R.string.report_total_label),
        lessonsPlayed = context.getString(R.string.report_lessons_played),
        gamesPlayed = context.getString(R.string.report_games_played),
        storiesOpened = context.getString(R.string.report_stories_opened),
        drawingsSaved = context.getString(R.string.report_drawings_saved),
        needsPractice = context.getString(R.string.parent_needs_practice),
        goingStrong = context.getString(R.string.parent_going_strong),
        emptyNote = context.getString(R.string.report_empty_note),
    )
    return com.digitalschool.app.engine.ReportBuilder.build(
        child = AppStore.currentChild,
        today = java.time.LocalDate.now(),
        historyByLesson = history,
        eventCounts = eventCounts,
        titlesFor = { lessonTitle(it) },
        labels = labels,
    )
}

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
