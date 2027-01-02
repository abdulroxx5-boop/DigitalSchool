package com.digitalschool.app.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.digitalschool.app.R
import com.digitalschool.app.render3d.Momo3DMath
import com.digitalschool.app.render3d.MomoRenderer
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/**
 * Stage 7b PILOT — one isolated 3D Momo rendered with real OpenGL ES 2.0 (lighting, depth,
 * drag turntable). Deliberately NOT in the child flow: parents reach it from Settings so the
 * interaction quality can be judged before any bigger renderer decision. Falls back to the
 * Stage 1d 2D figure on devices without GLES2 — the fallback is stated, never hidden.
 */
@Composable
fun Momo3DPocScreen(onBack: () -> Unit) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val supportsGles2 = remember {
            val info = (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.deviceConfigurationInfo
            info != null && info.reqGlEsVersion >= 0x20000
        }
        var use3d by remember { mutableStateOf(supportsGles2) }
        var fps by remember { mutableStateOf<Int?>(null) }
        val renderer = remember { MomoRenderer { value -> fps = value } }
        var glView by remember { mutableStateOf<GLSurfaceView?>(null) }

        // The GL render thread must pause with the app — nothing renders or burns battery in background.
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        DisposableEffect(lifecycleOwner) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                when (event) {
                    androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> glView?.onPause()
                    androidx.lifecycle.Lifecycle.Event.ON_RESUME -> glView?.onResume()
                    else -> {}
                }
            }
            lifecycleOwner?.lifecycle?.addObserver(observer)
            onDispose {
                lifecycleOwner?.lifecycle?.removeObserver(observer)
                glView?.onPause()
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
                SectionHeader(text = stringResource(R.string.momo3d_title), modifier = Modifier.weight(1f))
            }

            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.momo3d_note))
            if (!supportsGles2) {
                StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.momo3d_gles_unavailable))
            }

            if (use3d && supportsGles2) {
                DsCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .pointerInput(Unit) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    renderer.yawDegrees += drag.x * 0.5f
                                    renderer.pitchDegrees = Momo3DMath.clamp(
                                        renderer.pitchDegrees + drag.y * 0.5f,
                                        -60f,
                                        60f,
                                    )
                                }
                            },
                    ) {
                        AndroidView(
                            factory = { viewContext ->
                                GLSurfaceView(viewContext).apply {
                                    setEGLContextClientVersion(2)
                                    setRenderer(renderer)
                                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                                    glView = this
                                }
                            },
                            onRelease = { it.onPause() },
                            modifier = Modifier.fillMaxSize(),
                        )
                        fps?.let { value ->
                            Text(
                                text = stringResource(R.string.momo3d_fps, value.toString()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(DsSpacing.s),
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.momo3d_drag_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                    QuietButton(
                        text = stringResource(R.string.momo3d_reset),
                        onClick = {
                            renderer.yawDegrees = -18f
                            renderer.pitchDegrees = 8f
                            renderer.distance = 3.4f
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(
                        text = stringResource(R.string.momo3d_zoom_in),
                        onClick = { renderer.distance = Momo3DMath.clamp(renderer.distance - 0.4f, 2.2f, 5.5f) },
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(
                        text = stringResource(R.string.momo3d_zoom_out),
                        onClick = { renderer.distance = Momo3DMath.clamp(renderer.distance + 0.4f, 2.2f, 5.5f) },
                        modifier = Modifier.weight(1f),
                    )
                    QuietButton(
                        text = stringResource(R.string.momo3d_fallback_2d),
                        onClick = { use3d = false },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                // Honest 2D fallback: the same character from the child screens, clearly labelled.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = DsSpacing.l),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MomoFigure(pose = MomoPose.TALK, size = 160.dp, description = stringResource(R.string.cd_momo))
                    Text(
                        text = stringResource(R.string.momo3d_fallback_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = DsSpacing.m),
                    )
                    if (supportsGles2) {
                        QuietButton(
                            text = stringResource(R.string.momo3d_try_3d),
                            onClick = { use3d = true },
                            modifier = Modifier.padding(top = DsSpacing.m),
                        )
                    }
                }
            }
        }

        DisposableEffect(Unit) {
            onDispose { fps = null }
        }
    }
}
