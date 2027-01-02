package com.digitalschool.app.ui.screens

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.WordCatalog
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.DsChip
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import java.io.File

/**
 * Speaking studio: guardian-consented, mic-permission-gated self-recording practice.
 * Honest capability: no automatic pronunciation checking (no offline ASR is claimed);
 * the child records, listens back and compares. Recordings stay in app-private storage
 * and can be deleted immediately. Capture stops on exit or background.
 */
@Composable
fun SpeakScreen(onExit: () -> Unit) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val childId = AppStore.currentChild?.id

        var consented by rememberSaveable { mutableStateOf(false) }
        var micGranted by rememberSaveable { mutableStateOf(false) }
        var wordIndex by rememberSaveable { mutableIntStateOf(0) }
        var recording by remember { mutableStateOf(false) }
        var recordedFile by remember { mutableStateOf<File?>(null) }
        var playing by remember { mutableStateOf(false) }
        var banner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }

        val recorder = remember { mutableStateOf<MediaRecorder?>(null) }
        val player = remember { mutableStateOf<MediaPlayer?>(null) }

        val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            micGranted = granted
            if (!granted) {
                banner = BannerKind.INFO to context.getString(R.string.speak_denied)
            }
        }

        fun stopRecording() {
            try {
                recorder.value?.stop()
                recordedFile?.let { if (it.length() > 0) AppStore.recordEvent(AppStore.SessionEventType.SPEAKING_PRACTICED) }
            } catch (e: Exception) {
                banner = BannerKind.ERROR to context.getString(R.string.speak_error)
            }
            recorder.value?.release()
            recorder.value = null
            recording = false
        }

        fun stopPlayback() {
            try { player.value?.stop() } catch (e: Exception) { /* already stopped */ }
            player.value?.release()
            player.value = null
            playing = false
        }

        // Backgrounding must stop capture and playback immediately — not only when the screen
        // leaves composition. (MainActivity stops narration audio; these are the mic and the
        // child's own recording, which nothing else stops.)
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        StopOnPauseEffect(lifecycleOwner) {
            if (recording) {
                try { stopRecording() } catch (e: Exception) { /* recorder already released */ }
            }
            if (playing) stopPlayback()
        }

        // Capture stops the moment this screen leaves composition (navigation).
        DisposableEffect(Unit) {
            onDispose {
                if (recording) {
                    try { recorder.value?.stop() } catch (e: Exception) { /* nothing recorded */ }
                    recorder.value?.release()
                    recorder.value = null
                }
                player.value?.release()
                player.value = null
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = {
                    if (recording) stopRecording()
                    if (playing) stopPlayback()
                    onExit()
                })
                SectionHeader(text = stringResource(R.string.activity_speaking))
            }

            banner?.let { (kind, text) -> StateBanner(kind = kind, text = text) }

            if (!consented) {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.speak_consent_body))
                Text(
                    text = stringResource(R.string.speak_consent_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ChildActionButton(
                    text = stringResource(R.string.speak_consent_allow),
                    onClick = { consented = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (!micGranted) {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.speak_perm_note))
                Text(
                    text = stringResource(R.string.speak_denied),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ChildActionButton(
                    text = stringResource(R.string.speak_perm_allow),
                    onClick = {
                        if (childId != null) {
                            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                val word = WordCatalog.words[wordIndex % WordCatalog.words.size]
                Text(text = stringResource(R.string.speak_words_label), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                    WordCatalog.words.forEachIndexed { index, item ->
                        DsChip(
                            text = WordCatalog.display(item, lang),
                            selected = index == wordIndex % WordCatalog.words.size,
                            onClick = {
                                if (!recording) {
                                    wordIndex = index
                                    recordedFile = null
                                }
                            },
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = DsColor.PrimaryContainer,
                ) {
                    Text(
                        text = WordCatalog.display(word, lang),
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(DsSpacing.xl),
                    )
                }

                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.speak_practice_note))

                if (!recording) {
                    ChildActionButton(
                        text = stringResource(R.string.speak_record),
                        onClick = {
                            if (playing) stopPlayback()
                            val dir = File(File(context.filesDir, "speaks"), childId ?: "_unassigned")
                            dir.mkdirs()
                            val file = File(dir, "speak-${word.id}-${System.currentTimeMillis()}.m4a")
                            try {
                                recorder.value = newRecorder(context, file)
                                recorder.value?.start()
                                recordedFile = file
                                recording = true
                            } catch (e: Exception) {
                                banner = BannerKind.ERROR to context.getString(R.string.speak_error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Surface(
                        onClick = { stopRecording() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = DsColor.Error,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(DsSpacing.m),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = null, tint = DsColor.OnPrimary, modifier = Modifier.size(22.dp))
                            Text(
                                text = stringResource(R.string.speak_stop),
                                style = MaterialTheme.typography.labelLarge,
                                color = DsColor.OnPrimary,
                            )
                        }
                    }
                }

                recordedFile?.let { file ->
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        Surface(
                            onClick = {
                                if (playing) {
                                    stopPlayback()
                                } else {
                                    try {
                                        player.value = MediaPlayer().apply {
                                            setDataSource(file.absolutePath)
                                            prepare()
                                            start()
                                        }
                                        playing = true
                                    } catch (e: Exception) {
                                        banner = BannerKind.ERROR to context.getString(R.string.speak_error)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = DsColor.Primary,
                                )
                                Text(
                                    text = stringResource(if (playing) R.string.speak_stop else R.string.speak_play),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DsColor.Primary,
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                stopPlayback()
                                file.delete()
                                recordedFile = null
                            },
                            modifier = Modifier.height(48.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = DsSpacing.m),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.gallery_delete), tint = DsColor.Error, modifier = Modifier.size(18.dp))
                                Text(stringResource(R.string.gallery_delete), style = MaterialTheme.typography.labelLarge, color = DsColor.Error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun newRecorder(context: Context, file: File): MediaRecorder {
    val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        MediaRecorder()
    }
    recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
    recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
    recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
    recorder.setAudioEncodingBitRate(96_000)
    recorder.setAudioSamplingRate(44_100)
    recorder.setOutputFile(file.absolutePath)
    recorder.prepare()
    return recorder
}

/**
 * Runs [onPause] the moment the lifecycle reaches `ON_PAUSE` (app backgrounded, permission
 * dialog, …) and removes the observer on dispose. Extracted so the wiring is composable-testable
 * with a plain [androidx.lifecycle.LifecycleRegistry] owner.
 */
@Composable
internal fun StopOnPauseEffect(lifecycleOwner: androidx.lifecycle.LifecycleOwner?, onPause: () -> Unit) {
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) onPause()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }
}

@Preview(showBackground = true, name = "Speaking consent", widthDp = 412)
@Composable
private fun SpeakPreview() {
    DsTheme { SpeakScreen(onExit = {}) }
}
