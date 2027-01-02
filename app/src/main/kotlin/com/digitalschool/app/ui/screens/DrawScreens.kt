package com.digitalschool.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.DsChip
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_STROKES = 80

private data class BrushStroke(val points: List<Offset>, val argb: Int, val width: Float)

private val palette = listOf(
    DsColor.Rose to R.string.color_rose,
    DsColor.Leaf to R.string.color_leaf,
    Color(0xFF3D6B9E) to R.string.color_sky,
    DsColor.MangoDeep to R.string.color_mango,
    DsColor.Ink to R.string.color_ink,
)

@Composable
fun DrawScreen(onBack: () -> Unit, onOpenGallery: () -> Unit) {
    DsLandscapeFrame(showStage = false) {
        val strokes = remember { mutableStateListOf<BrushStroke>() }
        var current by remember { mutableStateOf<BrushStroke?>(null) }
        var colorIndex by remember { mutableIntStateOf(0) }
        var thickBrush by remember { mutableStateOf(false) }
        var canvasSize by remember { mutableStateOf(IntSize.Zero) }
        var savedBanner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.draw_title), modifier = Modifier.weight(1f))
                DsChip(text = stringResource(R.string.gallery_title), onClick = onOpenGallery)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onSizeChanged { canvasSize = it },
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(strokes.size, colorIndex, thickBrush) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        savedBanner = null
                                        if (strokes.size < MAX_STROKES) {
                                            current = BrushStroke(listOf(start), palette[colorIndex].first.toArgb(), if (thickBrush) 22f else 10f)
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val stroke = current ?: return@detectDragGestures
                                        val last = stroke.points.last()
                                        if ((change.position - last).getDistance() > 4f) {
                                            current = stroke.copy(points = stroke.points + change.position)
                                        }
                                    },
                                    onDragEnd = {
                                        current?.let { if (it.points.size > 1) strokes.add(it) }
                                        current = null
                                    },
                                    onDragCancel = { current = null },
                                )
                            },
                    ) {
                        strokes.forEach { stroke -> drawStrokePath(stroke) }
                        current?.let { drawStrokePath(it) }
                    }
                }
                if (strokes.isEmpty() && current == null) {
                    Text(
                        text = stringResource(R.string.draw_hint),
                        style = MaterialTheme.typography.titleMedium,
                        color = DsColor.Slate,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }

            savedBanner?.let { (kind, text) ->
                StateBanner(kind = kind, text = text)
            }

            // One scrolling line of colours: the palette must never eat the canvas height.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
            ) {
                palette.forEachIndexed { index, (color, labelRes) ->
                    val selected = colorIndex == index
                    Surface(
                        onClick = { colorIndex = index },
                        modifier = Modifier
                            .size(44.dp)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) DsColor.Ink else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape,
                            ),
                        shape = CircleShape,
                        color = color,
                    ) {}
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) DsColor.Ink else DsColor.Slate,
                        modifier = Modifier.padding(start = DsSpacing.xs, end = DsSpacing.s),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                DsChip(text = stringResource(R.string.draw_brush_thin), selected = !thickBrush, onClick = { thickBrush = false })
                DsChip(text = stringResource(R.string.draw_brush_thick), selected = thickBrush, onClick = { thickBrush = true })
            }

            if (strokes.size >= MAX_STROKES) {
                StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.draw_limit_note))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                androidx.compose.material3.OutlinedButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.draw_undo)) }
                androidx.compose.material3.OutlinedButton(
                    onClick = { strokes.clear(); current = null },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.draw_clear)) }
                ChildActionButton(
                    text = stringResource(R.string.draw_save),
                    enabled = strokes.isNotEmpty() && canvasSize != IntSize.Zero,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val snapshot = strokes.toList()
                        val size = canvasSize
                        val dir = File(File(context.filesDir, "drawings"), AppStore.currentChild?.id ?: "_unassigned")
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) { saveStrokesToPng(snapshot, size, dir) }
                            savedBanner = if (ok) {
                                BannerKind.SUCCESS to context.getString(R.string.draw_saved)
                            } else {
                                BannerKind.ERROR to context.getString(R.string.draw_save_failed)
                            }
                            if (ok) AppStore.recordEvent(AppStore.SessionEventType.DRAWING_SAVED)
                        }
                    },
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(stroke: BrushStroke) {
    if (stroke.points.size < 2) return
    val path = Path().apply {
        moveTo(stroke.points.first().x, stroke.points.first().y)
        stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(
        path = path,
        color = Color(stroke.argb),
        style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/** Saves strokes as a PNG in app-private storage (no permission needed). Returns success. */
private fun saveStrokesToPng(strokes: List<BrushStroke>, size: IntSize, dir: File): Boolean {
    return try {
        if (size.width <= 0 || size.height <= 0) return false
        dir.mkdirs()
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                paint.color = stroke.argb
                paint.strokeWidth = stroke.width
                val path = android.graphics.Path().apply {
                    moveTo(stroke.points.first().x, stroke.points.first().y)
                    stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                canvas.drawPath(path, paint)
            }
        }
        val out = File(dir, "drawing-${System.currentTimeMillis()}.png")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        true
    } catch (e: Exception) {
        false
    }
}

/** Bounded decode for preview/thumbnails — never decodes the full bitmap into memory blindly. */
private fun decodeSampled(file: File, maxDim: Int): ImageBitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim && bounds.outHeight / (sample * 2) >= maxDim) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun GalleryRow(
    file: File,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onMove: (() -> Unit)?,
) {
    ClayListCard(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            DrawingThumb(file = file, modifier = Modifier.size(72.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateFormat.getDateInstance().format(Date(file.lastModified())),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.gallery_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (onMove != null) {
                Surface(
                    onClick = onMove,
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = DsColor.PrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.DriveFileMove,
                            contentDescription = stringResource(
                                R.string.gallery_move_to,
                                com.digitalschool.app.data.AppStore.currentChild?.nickname ?: "",
                            ),
                            tint = DsColor.Primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Surface(
                onClick = onDelete,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.gallery_delete),
                        tint = DsColor.Error,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawingThumb(file: File, modifier: Modifier = Modifier) {
    var bitmap by remember(file) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(file) {
        bitmap = withContext(Dispatchers.IO) { decodeSampled(file, 512) }
    }
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center,
    ) {
        bitmap?.let { bmp ->
            Image(bitmap = bmp, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
fun GalleryScreen(onBack: () -> Unit, onDraw: () -> Unit) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val childId = AppStore.currentChild?.id
        val childDir = remember(childId) { File(File(context.filesDir, "drawings"), childId ?: "_unassigned") }
        var refresh by remember { mutableIntStateOf(0) }
        var previewFile by remember { mutableStateOf<File?>(null) }
        var confirmDelete by remember { mutableStateOf<File?>(null) }
        var banner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }

        var files by remember(refresh, childId) { mutableStateOf(emptyList<File>()) }
        LaunchedEffect(refresh, childId) {
            files = withContext(Dispatchers.IO) {
                childDir.listFiles { f -> f.isFile && f.name.endsWith(".png") }
                    ?.sortedByDescending { it.lastModified() }
                    ?: emptyList()
            }
        }
        // Files saved by the earlier single-folder version: shown separately, never silently moved or deleted.
        var legacyFiles by remember(refresh, childId) { mutableStateOf(emptyList<File>()) }
        LaunchedEffect(refresh, childId) {
            legacyFiles = withContext(Dispatchers.IO) {
                val root = File(context.filesDir, "drawings")
                val unassigned = File(root, "_unassigned")
                (root.listFiles { f -> f.isFile && f.name.endsWith(".png") }?.toList() ?: emptyList()) +
                    (unassigned.listFiles { f -> f.isFile && f.name.endsWith(".png") }?.toList() ?: emptyList())
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.gallery_title), modifier = Modifier.weight(1f))
            }

            banner?.let { (kind, text) -> StateBanner(kind = kind, text = text) }

            if (files.isEmpty() && legacyFiles.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.gallery_empty_title),
                    body = stringResource(R.string.gallery_empty_body),
                    actionText = stringResource(R.string.draw_title),
                    onAction = onDraw,
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    files.forEach { file ->
                        GalleryRow(
                            file = file,
                            onOpen = { previewFile = file },
                            onDelete = { confirmDelete = file },
                            onMove = null,
                        )
                    }
                    if (legacyFiles.isNotEmpty()) {
                        SectionHeader(
                            text = stringResource(R.string.gallery_legacy),
                            modifier = Modifier.padding(top = DsSpacing.s),
                        )
                        legacyFiles.forEach { file ->
                            GalleryRow(
                                file = file,
                                onOpen = { previewFile = file },
                                onDelete = { confirmDelete = file },
                                onMove = childId?.let { activeId ->
                                    {
                                        scope.launch {
                                            val ok = withContext(Dispatchers.IO) {
                                                childDir.mkdirs()
                                                file.renameTo(File(childDir, file.name))
                                            }
                                            banner = if (ok) {
                                                BannerKind.SUCCESS to context.getString(
                                                    R.string.gallery_moved,
                                                    AppStore.children.firstOrNull { it.id == activeId }?.nickname ?: "",
                                                )
                                            } else {
                                                BannerKind.ERROR to context.getString(R.string.gallery_delete_failed)
                                            }
                                            refresh++
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        previewFile?.let { file ->
            var bitmap by remember(file) { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(file) {
                bitmap = withContext(Dispatchers.IO) { decodeSampled(file, 1440) }
            }
            Dialog(onDismissRequest = { previewFile = null }) {
                Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(DsSpacing.l),
                        verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(340.dp), contentAlignment = Alignment.Center) {
                            bitmap?.let {
                                Image(bitmap = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { confirmDelete = file },
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) { Text(stringResource(R.string.gallery_delete)) }
                            androidx.compose.material3.OutlinedButton(
                                onClick = { previewFile = null },
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) { Text(stringResource(R.string.gallery_cancel)) }
                        }
                    }
                }
            }
        }

        confirmDelete?.let { file ->
            AlertDialog(
                onDismissRequest = { confirmDelete = null },
                title = { Text(stringResource(R.string.gallery_delete_title)) },
                text = { Text(stringResource(R.string.gallery_delete_body)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) { file.delete() }
                            banner = if (ok) {
                                AppStore.recordEvent(AppStore.SessionEventType.DRAWING_DELETED)
                                refresh++
                                BannerKind.SUCCESS to context.getString(R.string.gallery_deleted)
                            } else {
                                BannerKind.ERROR to context.getString(R.string.gallery_delete_failed)
                            }
                            confirmDelete = null
                            previewFile = null
                        }
                    }) { Text(stringResource(R.string.gallery_delete_yes), color = DsColor.Error) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { confirmDelete = null }) {
                        Text(stringResource(R.string.gallery_cancel))
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true, name = "Draw", widthDp = 412, heightDp = 860)
@Composable
private fun DrawPreview() {
    DsTheme { DrawScreen(onBack = {}, onOpenGallery = {}) }
}

@Preview(showBackground = true, name = "Gallery", widthDp = 412)
@Composable
private fun GalleryPreview() {
    DsTheme { GalleryScreen(onBack = {}, onDraw = {}) }
}
