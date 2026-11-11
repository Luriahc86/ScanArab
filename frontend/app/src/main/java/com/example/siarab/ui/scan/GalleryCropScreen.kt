package com.example.siarab.ui.scan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.data.loadScaledBitmap
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.theme.ScanArabTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.max

private enum class CropHandle { TopLeft, TopRight, BottomLeft, BottomRight, Move, None }
private const val MinSelection = 0.05f
private const val GalleryBitmapMaxSize = 3072
private val SelectionSaver = listSaver<Rect, Float>(
    save = { listOf(it.left, it.top, it.right, it.bottom) },
    restore = { Rect(it[0], it[1], it[2], it[3]) }
)

internal fun fittedImageBounds(canvas: IntSize, imageWidth: Int, imageHeight: Int): Rect {
    if (canvas.width <= 0 || canvas.height <= 0 || imageWidth <= 0 || imageHeight <= 0) return Rect.Zero
    val scale = min(canvas.width.toFloat() / imageWidth, canvas.height.toFloat() / imageHeight)
    val width = imageWidth * scale
    val height = imageHeight * scale
    val left = (canvas.width - width) / 2f
    val top = (canvas.height - height) / 2f
    return Rect(left, top, left + width, top + height)
}

internal fun cropGalleryPhoto(context: Context, source: Uri, selection: Rect, target: File) {
    require(selection.left >= 0f && selection.top >= 0f && selection.right <= 1f && selection.bottom <= 1f)
    require(selection.left < selection.right && selection.top < selection.bottom)
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    require(bounds.outWidth > 0 && bounds.outHeight > 0)
    val rotation = runCatching {
        resolver.openInputStream(source)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    }.getOrDefault(0)
    val uprightWidth = if (rotation == 90 || rotation == 270) bounds.outHeight else bounds.outWidth
    val uprightHeight = if (rotation == 90 || rotation == 270) bounds.outWidth else bounds.outHeight
    val upright = Rect(selection.left * uprightWidth, selection.top * uprightHeight,
        selection.right * uprightWidth, selection.bottom * uprightHeight)
    val raw = when (rotation) {
        90 -> Rect(upright.top, bounds.outHeight - upright.right, upright.bottom, bounds.outHeight - upright.left)
        180 -> Rect(bounds.outWidth - upright.right, bounds.outHeight - upright.bottom,
            bounds.outWidth - upright.left, bounds.outHeight - upright.top)
        270 -> Rect(bounds.outWidth - upright.bottom, upright.left, bounds.outWidth - upright.top, upright.right)
        else -> upright
    }
    val left = floor(raw.left).toInt().coerceIn(0, bounds.outWidth - 1)
    val top = floor(raw.top).toInt().coerceIn(0, bounds.outHeight - 1)
    val right = ceil(raw.right).toInt().coerceIn(left + 1, bounds.outWidth)
    val bottom = ceil(raw.bottom).toInt().coerceIn(top + 1, bounds.outHeight)
    var sample = 1
    while (max(right - left, bottom - top) / sample > GalleryBitmapMaxSize) sample *= 2
    val cropped = resolver.openInputStream(source)?.use { stream ->
        val decoder = BitmapRegionDecoder.newInstance(stream, false) ?: error("Foto tidak dapat dibaca")
        try { decoder.decodeRegion(android.graphics.Rect(left, top, right, bottom), BitmapFactory.Options().apply { inSampleSize = sample }) }
        finally { decoder.recycle() }
    } ?: error("Area foto tidak dapat dibaca")
    val longest = max(cropped.width, cropped.height)
    val scale = if (longest > 2048) 2048f / longest else 1f
    val transform = Matrix().apply { postScale(scale, scale); postRotate(rotation.toFloat()) }
    val oriented = try { Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, transform, true) }
        catch (error: Exception) { cropped.recycle(); throw error }
    val opaque = Bitmap.createBitmap(oriented.width, oriented.height, Bitmap.Config.ARGB_8888)
    try {
        android.graphics.Canvas(opaque).apply {
            drawColor(android.graphics.Color.WHITE)
            drawBitmap(oriented, 0f, 0f, null)
        }
        target.outputStream().use { check(opaque.compress(Bitmap.CompressFormat.JPEG, 95, it)) }
    } finally {
        opaque.recycle()
        if (oriented !== cropped) oriented.recycle()
        cropped.recycle()
    }
}

@Composable
fun GalleryCropScreen(photoUri: Uri?, onBackClick: () -> Unit, onCropped: (Uri) -> Unit) {
    val context = LocalContext.current
    val colors = ScanArabTheme.colors
    val scope = rememberCoroutineScope()
    var loading by remember(photoUri) { mutableStateOf(true) }
    var bitmap by remember(photoUri) { mutableStateOf<Bitmap?>(null) }
    var error by remember(photoUri) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var selection by rememberSaveable(photoUri?.toString(), stateSaver = SelectionSaver) { mutableStateOf(Rect(0f, 0f, 1f, 1f)) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    BackHandler(enabled = saving) { }

    LaunchedEffect(photoUri) {
        loading = true
        bitmap = withContext(Dispatchers.IO) { photoUri?.let { loadScaledBitmap(context, it, GalleryBitmapMaxSize) } }
        if (bitmap == null) error = "Foto tidak dapat dibuka. Silakan pilih foto lain."
        loading = false
    }

    Column(Modifier.fillMaxSize().background(colors.background)) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 20.dp, top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick, enabled = !saving) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = colors.textPrimary)
            }
            Text("Potong Foto", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Text("Tarik sudut kotak untuk memilih teks Arab yang ingin di-scan.",
            color = colors.textSecondary, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        ErrorMessage(error, modifier = Modifier.padding(horizontal = 20.dp))

        Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp).onSizeChanged { canvasSize = it }
            .testTag("gallery_crop_area"), contentAlignment = Alignment.Center) {
            val image = bitmap
            if (loading) CircularProgressIndicator(color = colors.primary)
            else if (image != null) {
                Image(image.asImageBitmap(), contentDescription = "Foto yang akan dipotong", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                val bounds = fittedImageBounds(canvasSize, image.width, image.height)
                val crop = Rect(bounds.left + selection.left * bounds.width, bounds.top + selection.top * bounds.height,
                    bounds.left + selection.right * bounds.width, bounds.top + selection.bottom * bounds.height)
                val currentCrop by rememberUpdatedState(crop)
                Canvas(Modifier.fillMaxSize().pointerInput(bounds, saving) {
                    var handle = CropHandle.None
                    val touchRadius = 36.dp.toPx()
                    detectDragGestures(
                        onDragStart = { pos ->
                            val visibleCrop = currentCrop
                            val corners = listOf(CropHandle.TopLeft to visibleCrop.topLeft, CropHandle.TopRight to visibleCrop.topRight,
                                CropHandle.BottomLeft to visibleCrop.bottomLeft, CropHandle.BottomRight to visibleCrop.bottomRight)
                            val nearest = corners.minByOrNull { (pos - it.second).getDistance() }
                            handle = when {
                                saving || bounds.width <= 0f || bounds.height <= 0f -> CropHandle.None
                                nearest != null && (pos - nearest.second).getDistance() <= touchRadius -> nearest.first
                                visibleCrop.contains(pos) -> CropHandle.Move
                                else -> CropHandle.None
                            }
                        },
                        onDragEnd = { handle = CropHandle.None },
                        onDragCancel = { handle = CropHandle.None },
                        onDrag = { change, amount ->
                            if (handle != CropHandle.None && bounds.width > 0 && bounds.height > 0) {
                                change.consume()
                                val dx = amount.x / bounds.width
                                val dy = amount.y / bounds.height
                                val s = selection
                                selection = when (handle) {
                                    CropHandle.TopLeft -> Rect((s.left + dx).coerceIn(0f, s.right - MinSelection), (s.top + dy).coerceIn(0f, s.bottom - MinSelection), s.right, s.bottom)
                                    CropHandle.TopRight -> Rect(s.left, (s.top + dy).coerceIn(0f, s.bottom - MinSelection), (s.right + dx).coerceIn(s.left + MinSelection, 1f), s.bottom)
                                    CropHandle.BottomLeft -> Rect((s.left + dx).coerceIn(0f, s.right - MinSelection), s.top, s.right, (s.bottom + dy).coerceIn(s.top + MinSelection, 1f))
                                    CropHandle.BottomRight -> Rect(s.left, s.top, (s.right + dx).coerceIn(s.left + MinSelection, 1f), (s.bottom + dy).coerceIn(s.top + MinSelection, 1f))
                                    CropHandle.Move -> {
                                        val x = dx.coerceIn(-s.left, 1f - s.right)
                                        val y = dy.coerceIn(-s.top, 1f - s.bottom)
                                        Rect(s.left + x, s.top + y, s.right + x, s.bottom + y)
                                    }
                                    CropHandle.None -> s
                                }
                            }
                        }
                    )
                }) {
                    if (bounds.width > 0f && bounds.height > 0f) {
                        val shade = Color.Black.copy(alpha = 0.55f)
                        drawRect(shade, Offset(bounds.left, bounds.top), androidx.compose.ui.geometry.Size(bounds.width, crop.top - bounds.top))
                        drawRect(shade, Offset(bounds.left, crop.bottom), androidx.compose.ui.geometry.Size(bounds.width, bounds.bottom - crop.bottom))
                        drawRect(shade, Offset(bounds.left, crop.top), androidx.compose.ui.geometry.Size(crop.left - bounds.left, crop.height))
                        drawRect(shade, Offset(crop.right, crop.top), androidx.compose.ui.geometry.Size(bounds.right - crop.right, crop.height))
                        drawRect(Color.White, crop.topLeft, crop.size, style = Stroke(2.dp.toPx()))
                        listOf(crop.topLeft, crop.topRight, crop.bottomLeft, crop.bottomRight).forEach {
                            drawCircle(colors.yellow, radius = 7.dp.toPx(), center = it)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBackClick, enabled = !saving, modifier = Modifier.weight(1f)) { Text("Batal") }
            Button(onClick = {
                val currentUri = photoUri ?: return@Button
                val currentSelection = selection
                saving = true
                error = null
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            val target = File.createTempFile("siarab_gallery_crop_", ".jpg", context.cacheDir)
                            try { cropGalleryPhoto(context, currentUri, currentSelection, target); target }
                            catch (error: Exception) { target.delete(); throw error }
                        }
                    }
                    saving = false
                    result.onSuccess { onCropped(Uri.fromFile(it)) }
                        .onFailure { error = "Foto gagal dipotong. Silakan coba lagi." }
                }
            }, enabled = bitmap != null && !loading && !saving, modifier = Modifier.weight(1f)) {
                Text(if (saving) "Memproses..." else "Potong Foto")
            }
        }
    }
}
