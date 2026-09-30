package com.example.siarab.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.siarab.ui.theme.SiarabDarkBackground
import com.example.siarab.ui.theme.SiarabDarkSecondaryText
import com.example.siarab.ui.theme.SiarabDarkText
import com.example.siarab.ui.theme.SiarabLightBackground
import com.example.siarab.ui.theme.SiarabLightSecondaryText
import com.example.siarab.ui.theme.SiarabLightText
import com.example.siarab.ui.theme.SiarabTeal
import java.io.File

// Area kamera selalu gelap (seperti aplikasi kamera pada umumnya),
// jadi teks dan tombol di atas kamera memakai warna putih.
private val OverlayScrim = Color.Black.copy(alpha = 0.45f)

@Composable
fun ScanScreen(
    darkTheme: Boolean = false,
    onBackClick: () -> Unit = {},
    onCaptureClick: (Uri) -> Unit = {},
    onGalleryPick: (Uri) -> Unit = {}
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Mencegah tombol ditekan berkali-kali saat foto sedang diambil.
    var isCapturing by remember { mutableStateOf(false) }

    /*
     * CameraX Controller
     */
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            setEnabledUseCases(
                CameraController.IMAGE_CAPTURE
            )
        }
    }

    /*
     * Request permission kamera
     */
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasCameraPermission = granted
        }

    /*
     * Pilih foto dari galeri (Photo Picker, tidak butuh izin tambahan)
     */
    val galleryLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                onGalleryPick(uri)
            }
        }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    /*
     * Bind CameraX ke lifecycle screen
     */
    LaunchedEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
    }

    fun takePhoto() {
        if (isCapturing) return
        isCapturing = true

        val photoFile = File(
            context.cacheDir,
            "siarab_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions =
            ImageCapture.OutputFileOptions
                .Builder(photoFile)
                .build()

        cameraController.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {
                    isCapturing = false
                    onCaptureClick(Uri.fromFile(photoFile))
                }

                override fun onError(
                    exception: ImageCaptureException
                ) {
                    isCapturing = false
                    exception.printStackTrace()

                    Toast.makeText(
                        context,
                        "Gagal mengambil foto, coba lagi",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (!hasCameraPermission) {
        CameraPermissionContent(
            darkTheme = darkTheme,
            onBackClick = onBackClick,
            onAllowClick = {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        /*
         * =========================================================
         * CAMERA PREVIEW
         * =========================================================
         */

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    controller = cameraController
                }
            },
            update = { previewView ->
                previewView.controller = cameraController
            }
        )

        /*
         * =========================================================
         * TOP BAR
         * =========================================================
         */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(OverlayScrim)
                .padding(
                    horizontal = 8.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "Scan Kosa Kata",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        /*
         * =========================================================
         * SCAN FRAME + INSTRUKSI
         * =========================================================
         */

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            ScanFrame(
                modifier = Modifier.size(
                    width = 280.dp,
                    height = 180.dp
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Arahkan kamera ke teks Arab",
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(OverlayScrim)
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
            )
        }

        /*
         * =========================================================
         * BOTTOM CONTROLS
         * =========================================================
         */

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(OverlayScrim)
                .navigationBarsPadding()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Galeri
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(72.dp)
            ) {
                IconButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Pilih dari galeri",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Galeri",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }

            // Tombol ambil foto
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(
                        width = 4.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(SiarabTeal)
                    .clickable(
                        enabled = !isCapturing,
                        onClick = { takePhoto() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Penyeimbang supaya tombol ambil foto tetap di tengah
            Spacer(modifier = Modifier.width(72.dp))
        }
    }
}


/*
 * =============================================================
 * SCAN FRAME (4 sudut berbentuk L)
 * =============================================================
 */

@Composable
private fun ScanFrame(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {

        val stroke = 4.dp.toPx()
        val length = 32.dp.toPx()
        val w = size.width
        val h = size.height

        val corners = listOf(
            // kiri atas
            Offset(0f, 0f) to listOf(Offset(length, 0f), Offset(0f, length)),
            // kanan atas
            Offset(w, 0f) to listOf(Offset(w - length, 0f), Offset(w, length)),
            // kiri bawah
            Offset(0f, h) to listOf(Offset(length, h), Offset(0f, h - length)),
            // kanan bawah
            Offset(w, h) to listOf(Offset(w - length, h), Offset(w, h - length))
        )

        corners.forEach { (corner, ends) ->
            ends.forEach { end ->
                drawLine(
                    color = Color.White,
                    start = corner,
                    end = end,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}


/*
 * =============================================================
 * TAMPILAN SAAT IZIN KAMERA BELUM DIBERIKAN
 * =============================================================
 */

@Composable
private fun CameraPermissionContent(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onAllowClick: () -> Unit
) {

    val background =
        if (darkTheme) SiarabDarkBackground else SiarabLightBackground

    val textPrimary =
        if (darkTheme) SiarabDarkText else SiarabLightText

    val textSecondary =
        if (darkTheme) SiarabDarkSecondaryText else SiarabLightSecondaryText

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = textPrimary
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Kamera diperlukan",
                color = textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Izinkan akses kamera untuk melakukan scan.",
                color = textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Izinkan Kamera",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SiarabTeal)
                    .clickable(onClick = onAllowClick)
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
            )
        }
    }
}
