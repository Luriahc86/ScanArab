package com.example.siarab.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.graphics.RectF
import android.graphics.Matrix
import android.graphics.ImageFormat
import android.widget.Toast
import android.util.Log
import android.view.OrientationEventListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.CoralPop
import com.example.siarab.ui.theme.Grape
import com.example.siarab.ui.theme.LeafGreen
import com.example.siarab.ui.theme.NightInk
import com.example.siarab.ui.theme.SkyBlue
import com.example.siarab.ui.theme.SunnyYellow
import com.example.siarab.ui.theme.SunnyYellowDeep
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val ScanBackground = Color(0xFF100E22)
private val ScrimColor = Color(0xFF100E22).copy(alpha = 0.62f)
private val GlassColor = Color(0xFF100E22).copy(alpha = 0.45f)
private val MutedOnDark = Color(0xFFC9C4E6)

/**
 * Mode scan layar penuh. Bottom navigation sengaja disembunyikan
 * supaya fokus ke kamera; keluar lewat tombol kembali.
 */
@Composable
fun ScanScreen(
    guestMode: Boolean = false,
    darkTheme: Boolean = true,
    onBackClick: () -> Unit = {},
    onCaptureClick: (Uri) -> Unit = {},
    onGallerySelected: (Uri) -> Unit = onCaptureClick,
    onGalleryClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    val context = LocalContext.current
    val panelColor = if (darkTheme) NightInk.copy(alpha = 0.96f) else Color(0xFFFFF6DF)
    val panelText = if (darkTheme) Color.White else Color(0xFF2B2560)
    val panelMuted = if (darkTheme) MutedOnDark else Color(0xFF6E6897)
    val controlBackground = if (darkTheme) Color.White.copy(alpha = 0.12f) else Color(0xFFF0E3C2)
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var torchOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraPreview by remember { mutableStateOf<PreviewView?>(null) }
    var frameBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var deviceRotation by remember { mutableStateOf(0) }
    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation != ORIENTATION_UNKNOWN) {
                    deviceRotation = ((orientation + 45) / 90 * 90) % 360
                }
            }
        }
        if (listener.canDetectOrientation()) listener.enable()
        onDispose { listener.disable() }
    }

    // Kilatan putih singkat saat memotret
    val shutterFlash = remember { Animatable(0f) }

    /*
     * CameraX Controller
     */
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasCameraPermission = granted
        }

    // Foto galeri dipotong secara manual sebelum masuk ke pratinjau.
    val galleryLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) onGallerySelected(uri)
        }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
    }

    LaunchedEffect(torchOn) {
        cameraController.enableTorch(torchOn)
    }

    fun takePhoto() {
        if (isCapturing) return
        val preview = cameraPreview
        val bounds = frameBounds
        val sensorToView = preview?.sensorToViewTransform?.let { Matrix(it) }
        if (preview == null || bounds == null || sensorToView == null) {
            Toast.makeText(context, "Kamera belum siap, coba lagi.", Toast.LENGTH_SHORT).show()
            return
        }
        val location = IntArray(2)
        preview.getLocationInWindow(location)
        val scanRect = RectF(bounds.left - location[0], bounds.top - location[1],
            bounds.right - location[0], bounds.bottom - location[1])
        val rotationAtShutter = deviceRotation
        isCapturing = true

        scope.launch {
            shutterFlash.snapTo(0.85f)
            shutterFlash.animateTo(0f, tween(260))
        }

        cameraController.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val captured = try {
                        require(image.format == ImageFormat.JPEG) { "Unsupported camera image format" }
                        val buffer = image.planes[0].buffer.duplicate()
                        val jpeg = ByteArray(buffer.remaining()).also { buffer.get(it) }
                        jpeg to Matrix(image.imageInfo.sensorToBufferTransformMatrix)
                    } catch (error: Exception) {
                        Log.e("ScanCamera", "Camera image could not be read", error)
                        isCapturing = false
                        Toast.makeText(context, "Foto gagal dibaca, silakan coba lagi.", Toast.LENGTH_LONG).show()
                        return
                    } finally {
                        image.close()
                    }
                    scope.launch {
                        val croppedFile = File.createTempFile("siarab_crop_", ".jpg", context.cacheDir)
                        val result = withContext(Dispatchers.IO) {
                            runCatching { cropCameraFrame(captured.first, sensorToView, captured.second, scanRect, croppedFile, rotationAtShutter) }
                        }
                        isCapturing = false
                        if (result.isSuccess) {
                            onCaptureClick(Uri.fromFile(croppedFile))
                        } else {
                            Log.e("ScanCamera", "Camera frame crop failed", result.exceptionOrNull())
                            croppedFile.delete()
                            Toast.makeText(context, "Foto gagal dipotong, silakan coba lagi.", Toast.LENGTH_LONG).show()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    Log.e("ScanCamera", "Camera capture failed", exception)
                    Toast.makeText(context, "Foto gagal diambil, silakan coba lagi.", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (darkTheme) ScanBackground else Color(0xFFFFF6DF))
    ) {

        // Kotak scan responsif: 84% lebar layar, maks 380dp, rasio 4:3
        val frameWidth = (maxWidth * 0.84f).coerceAtMost(380.dp)
        val frameHeight = frameWidth * 0.72f
        // Sedikit di atas tengah, memberi ruang untuk panel kontrol
        val frameCenterYOffset = (-48).dp

        // =====================================================
        // CAMERA PREVIEW
        // =====================================================

        if (hasCameraPermission) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        controller = cameraController
                        cameraPreview = this
                    }
                },
                update = { previewView ->
                    previewView.controller = cameraController
                }
            )

            ScanScrim(
                frameWidth = frameWidth,
                frameHeight = frameHeight,
                centerYOffset = frameCenterYOffset
            )

            ScanFrame(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = frameCenterYOffset)
                    .size(frameWidth, frameHeight)
                    .testTag("scan_frame")
                    .onGloballyPositioned { frameBounds = it.boundsInWindow() }
            )

            // Petunjuk di bawah kotak scan
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = frameCenterYOffset + frameHeight / 2 + 44.dp)
                    .clip(CircleShape)
                    .background(GlassColor)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = null,
                    tint = SunnyYellow,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Posisikan teks Arab di dalam kotak",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

        } else {

            PermissionState(
                modifier = Modifier.align(Alignment.Center),
                darkTheme = darkTheme,
                onAllowClick = {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
        }

        // =====================================================
        // TOP BAR
        // =====================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(panelColor)
                .testTag("scan_header")
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            GlassIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                darkTheme = darkTheme,
                onClick = onBackClick
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Scan Kosa Kata",
                color = panelText,
                fontFamily = Baloo2,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.weight(1f))

            GlassIconButton(
                icon = if (torchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                contentDescription = if (torchOn) "Matikan senter" else "Nyalakan senter",
                darkTheme = darkTheme,
                active = torchOn,
                enabled = hasCameraPermission,
                onClick = { torchOn = !torchOn }
            )
        }

        // =====================================================
        // BOTTOM CONTROLS
        // =====================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .testTag("scan_controls")
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(panelColor)
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text =
                    if (isCapturing) "Memotret…"
                    else "Pastikan teks terang & tidak buram",
                color = panelMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LabeledControl(
                    icon = Icons.Rounded.PhotoLibrary,
                    label = "Galeri",
                    iconColor = panelText,
                    labelColor = panelMuted,
                    background = controlBackground,
                    onClick = {
                        onGalleryClick()
                        galleryLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    }
                )

                ShutterButton(
                    enabled = hasCameraPermission && !isCapturing,
                    onClick = ::takePhoto
                )

                // Penyeimbang visual agar tombol rana tetap di tengah
                if (guestMode) LabeledControl(icon = Icons.AutoMirrored.Rounded.HelpOutline, label = "Kuis", iconColor = panelText, labelColor = panelMuted, background = controlBackground, onClick = onQuizClick)
                else Spacer(modifier = Modifier.width(56.dp))
            }
        }

        // Kilatan rana
        if (shutterFlash.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = shutterFlash.value))
            )
        }
    }
}


// =============================================================
// SCRIM (menggelapkan area di luar kotak scan)
// =============================================================

@Composable
private fun ScanScrim(
    frameWidth: Dp,
    frameHeight: Dp,
    centerYOffset: Dp
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        drawRect(ScrimColor)

        val w = frameWidth.toPx()
        val h = frameHeight.toPx()
        val left = (size.width - w) / 2f
        val top = (size.height - h) / 2f + centerYOffset.toPx()

        drawRoundRect(
            color = Color.Black,
            topLeft = Offset(left, top),
            size = Size(w, h),
            cornerRadius = CornerRadius(24.dp.toPx()),
            blendMode = BlendMode.Clear
        )
    }
}


// =============================================================
// SCAN FRAME (bracket 4 warna + garis scan bergerak)
// =============================================================

@Composable
private fun ScanFrame(modifier: Modifier = Modifier) {

    val transition = rememberInfiniteTransition(label = "scan")

    val lineProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val bracketPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracketPulse"
    )

    Canvas(modifier = modifier) {

        val stroke = 6.dp.toPx()
        val arm = 34.dp.toPx()
        val radius = 18.dp.toPx()
        // bracket sedikit "bernafas" keluar-masuk
        val inset = -stroke / 2f - 3.dp.toPx() * bracketPulse

        fun corner(color: Color, flipX: Boolean, flipY: Boolean) {
            val x0 = if (flipX) size.width - inset else inset
            val y0 = if (flipY) size.height - inset else inset
            val dx = if (flipX) -1f else 1f
            val dy = if (flipY) -1f else 1f

            val path = Path().apply {
                moveTo(x0, y0 + dy * arm)
                lineTo(x0, y0 + dy * radius)
                quadraticTo(x0, y0, x0 + dx * radius, y0)
                lineTo(x0 + dx * arm, y0)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        corner(CoralPop, flipX = false, flipY = false)
        corner(SkyBlue, flipX = true, flipY = false)
        corner(LeafGreen, flipX = false, flipY = true)
        corner(Grape, flipX = true, flipY = true)

        // Garis scan coral dengan jejak cahaya
        val margin = 18.dp.toPx()
        val lineY = margin + (size.height - margin * 2) * lineProgress
        val glowHeight = 44.dp.toPx()
        val movingDown = lineProgress < 0.5f

        drawRect(
            brush = Brush.verticalGradient(
                colors =
                    if (movingDown) listOf(Color.Transparent, CoralPop.copy(alpha = 0.28f))
                    else listOf(CoralPop.copy(alpha = 0.28f), Color.Transparent),
                startY = if (movingDown) lineY - glowHeight else lineY,
                endY = if (movingDown) lineY else lineY + glowHeight
            ),
            topLeft = Offset(margin, if (movingDown) lineY - glowHeight else lineY),
            size = Size(size.width - margin * 2, glowHeight)
        )

        val lineHeight = 5.dp.toPx()
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(margin - 2.dp.toPx(), lineY - lineHeight / 2 - 2.dp.toPx()),
            size = Size(size.width - margin * 2 + 4.dp.toPx(), lineHeight + 4.dp.toPx()),
            cornerRadius = CornerRadius(lineHeight)
        )
        drawRoundRect(
            color = CoralPop,
            topLeft = Offset(margin, lineY - lineHeight / 2),
            size = Size(size.width - margin * 2, lineHeight),
            cornerRadius = CornerRadius(lineHeight / 2)
        )
    }
}


// =============================================================
// CONTROLS
// =============================================================

@Composable
private fun ShutterButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        label = "shutterScale"
    )

    // Bentuk mengikuti ikon logo: kotak kuning dengan sisi bawah lebih gelap
    Box(
        modifier = Modifier
            .scale(scale)
            .size(width = 80.dp, height = 84.dp)
            .testTag("scan_shutter")
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) SunnyYellowDeep else Color.Gray)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = "Ambil foto",
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(if (enabled) SunnyYellow else Color.LightGray)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Lingkaran rana di tengah
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .border(4.dp, NightInk, CircleShape)
                    .padding(7.dp)
                    .clip(CircleShape)
                    .background(NightInk)
            )
        }
    }
}

@Composable
private fun LabeledControl(
    icon: ImageVector,
    label: String,
    iconColor: Color,
    labelColor: Color,
    background: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = labelColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    darkTheme: Boolean,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (active) SunnyYellow else if (darkTheme) GlassColor else Color(0xFFF0E3C2))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint =
                when {
                    !enabled -> (if (darkTheme) Color.White else NightInk).copy(alpha = 0.4f)
                    active -> NightInk
                    else -> if (darkTheme) Color.White else NightInk
                },
            modifier = Modifier.size(22.dp)
        )
    }
}


// =============================================================
// PERMISSION STATE
// =============================================================

@Composable
private fun PermissionState(
    modifier: Modifier = Modifier,
    darkTheme: Boolean,
    onAllowClick: () -> Unit
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (darkTheme) Color.White.copy(alpha = 0.10f) else Color(0xFFF0E3C2)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NoPhotography,
                contentDescription = null,
                tint = SunnyYellow,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Kamera belum diizinkan",
            color = if (darkTheme) Color.White else NightInk,
            fontFamily = Baloo2,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "ScanArab butuh kamera untuk membaca teks Arab. Kamu juga bisa memilih foto dari galeri.",
            color = if (darkTheme) MutedOnDark else Color(0xFF6E6897),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(SunnyYellow)
                .clickable(role = Role.Button, onClick = onAllowClick)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Izinkan Kamera",
                color = NightInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
