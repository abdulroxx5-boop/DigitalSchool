package com.digitalschool.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.engine.StrokeAccumulator
import com.digitalschool.app.engine.TraceScorer
import com.digitalschool.app.model.TraceGlyphs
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

/** Writing studio: trace a dotted guide; genuine coverage scoring; retry with a gentle hint. */
@Composable
fun WritingScreen(onExit: () -> Unit) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val lang = AppStore.currentChild?.lessonLanguage ?: "en"
        val glyphs = TraceGlyphs.forLanguage(lang)
        var glyphIndex by remember { mutableIntStateOf(0) }
        var canvasSize by remember { mutableStateOf(IntSize.Zero) }
        // Pen strokes stay separate: lifting the finger ends one stroke and the next touch
        // starts a new one — no connecting line is ever invented between strokes.
        val pen = remember { StrokeAccumulator() }
        var strokeVersion by remember { mutableIntStateOf(0) }
        // Re-snapshot whenever the pen changes — reading strokeVersion subscribes this screen.
        val userStrokes = remember(strokeVersion) { pen.strokes }
        val hasPenPoints = userStrokes.any { it.isNotEmpty() }
        var result by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }
        var bestScore by remember(glyphIndex) { mutableIntStateOf(0) }

        val glyph = glyphs[glyphIndex.coerceIn(0, glyphs.lastIndex)]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onExit)
                SectionHeader(text = stringResource(R.string.activity_writing))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                glyphs.forEachIndexed { index, g ->
                    DsChip(text = g.label.forLanguage(lang), selected = index == glyphIndex, onClick = {
                        glyphIndex = index
                        pen.clear()
                        strokeVersion++
                        result = null
                    })
                }
            }

            Text(
                text = stringResource(R.string.writing_best, bestScore.toString()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(glyphIndex) {
                        detectDragGestures(
                            onDragStart = { start ->
                                result = null
                                pen.beginStroke(Pair(start.x / size.width, start.y / size.height))
                                strokeVersion++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val p = Pair(change.position.x / size.width, change.position.y / size.height)
                                if (pen.addPoint(p)) strokeVersion++
                            },
                        )
                    },
            ) {
                val w = this.size.width
                val h = this.size.height
                // Dotted guide
                glyph.strokes.forEach { strokePts ->
                    if (strokePts.size >= 2) {
                        val path = Path()
                        strokePts.forEachIndexed { i, (nx, ny) ->
                            val point = Offset(nx * w, ny * h)
                            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                        }
                        drawPath(
                            path = path,
                            color = DsColor.Slate,
                            style = Stroke(
                                width = 6f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 20f)),
                            ),
                        )
                        strokePts.forEach { (nx, ny) ->
                            drawCircle(DsColor.Primary, radius = 9f, center = Offset(nx * w, ny * h))
                        }
                    }
                }
                // The child's pen — one path per stroke, never joined across a finger lift.
                userStrokes.forEach { strokePts ->
                    if (strokePts.size >= 2) {
                        val path = Path()
                        strokePts.forEachIndexed { i, (nx, ny) ->
                            val point = Offset(nx * w, ny * h)
                            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                        }
                        drawPath(path, DsColor.Secondary, style = Stroke(width = 16f, cap = StrokeCap.Round))
                    } else if (strokePts.size == 1) {
                        val (nx, ny) = strokePts.first()
                        drawCircle(DsColor.Secondary, radius = 8f, center = Offset(nx * w, ny * h))
                    }
                }
            }

            if (!hasPenPoints && result == null) {
                Text(
                    text = stringResource(R.string.draw_hint),
                    style = MaterialTheme.typography.titleMedium,
                    color = DsColor.Slate,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }

            result?.let { (kind, text) -> StateBanner(kind = kind, text = text) }

            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                OutlinedButton(
                    onClick = { pen.clear(); strokeVersion++; result = null },
                    enabled = hasPenPoints,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.draw_clear)) }
                ChildActionButton(
                    text = stringResource(R.string.writing_check),
                    enabled = hasPenPoints && canvasSize != IntSize.Zero,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val trace = TraceScorer.score(glyph.strokes, pen.flatten())
                        val percent = (trace.coverage * 100).toInt()
                        if (percent > bestScore) bestScore = percent
                        if (trace.passes) {
                            AppStore.recordEvent(AppStore.SessionEventType.WRITING_COMPLETED)
                            result = BannerKind.SUCCESS to context.getString(R.string.writing_success, percent.toString())
                        } else {
                            result = BannerKind.WARNING to context.getString(R.string.writing_try_hint)
                        }
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Writing", widthDp = 412, heightDp = 860)
@Composable
private fun WritingPreview() {
    DsTheme { WritingScreen(onExit = {}) }
}
