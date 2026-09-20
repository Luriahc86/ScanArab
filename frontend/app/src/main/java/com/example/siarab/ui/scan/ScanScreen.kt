package com.example.siarab.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.CameraController
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

private val ScanBackground = Color(0xFF071A17)
private val ScanGreen = Color(0xFF19C37D)
private val ScanWhite = Color.White
private val ScanGray = Color(0xFFB8C4C1)

@Composable
fun ScanScreen(
    onBackClick: () -> Unit = {},
    onCaptureClick: (Uri) -> Unit = {},
    onGalleryClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScanBackground)
    ) {

        /*
         * =========================================================
         * CAMERA PREVIEW
         * =========================================================
         */
        if (hasCameraPermission) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),

                factory = { ctx ->

                    PreviewView(ctx).apply {

                        scaleType =
                            PreviewView.ScaleType.FILL_CENTER

                        controller = cameraController
                    }
                },

                update = { previewView ->

                    previewView.controller =
                        cameraController
                }
            )

        } else {

            /*
             * Kalau permission kamera ditolak
             */
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Kamera diperlukan",
                        color = ScanWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Izinkan akses kamera untuk melakukan scan.",
                        color = ScanGray,
                        fontSize = 14.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ScanGreen)
                            .clickable {
                                permissionLauncher.launch(
                                    Manifest.permission.CAMERA
                                )
                            }
                            .padding(
                                horizontal = 20.dp,
                                vertical = 12.dp
                            )
                    ) {

                        Text(
                            text = "Izinkan Kamera",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        /*
         * =========================================================
         * DARK OVERLAY ATAS
         * =========================================================
         */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(
                    Color.Black.copy(alpha = 0.45f)
                )
                .align(Alignment.TopCenter)
        )

        /*
         * =========================================================
         * TOP BAR
         * =========================================================
         */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 8.dp,
                    end = 16.dp,
                    top = 40.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBackClick
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = ScanWhite
                )
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = "Scan Kosa Kata",
                color = ScanWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        /*
         * =========================================================
         * SCAN FRAME
         * =========================================================
         */

        Box(
            modifier = Modifier
                .size(
                    width = 280.dp,
                    height = 210.dp
                )
                .align(Alignment.Center)
        ) {

            ScanCorners()
        }

        /*
         * =========================================================
         * SAMPLE ARABIC TEXT
         * =========================================================
         */

        Text(
            text = "كِتَابٌ",
            color = ScanWhite,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 10.dp)
        )

        /*
         * =========================================================
         * INSTRUCTION
         * =========================================================
         */

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 150.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(
                    Color.Black.copy(alpha = 0.55f)
                )
                .padding(
                    horizontal = 18.dp,
                    vertical = 10.dp
                )
        ) {

            Text(
                text = "Arahkan kamera ke teks Arab",
                color = ScanWhite,
                fontSize = 13.sp
            )
        }

        /*
         * =========================================================
         * BOTTOM CAMERA CONTROLS
         * =========================================================
         */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 105.dp)
        ) {

            /*
             * Gallery
             */

            IconButton(
                onClick = onGalleryClick,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 40.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Color.Black.copy(alpha = 0.55f)
                    )
            ) {

                Icon(
                    imageVector = Icons.Default.Collections,
                    contentDescription = "Galeri",
                    tint = ScanWhite,
                    modifier = Modifier.size(26.dp)
                )
            }

            /*
             * CAMERA CAPTURE BUTTON
             */

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(ScanWhite)
                    .padding(6.dp)
                    .border(
                        width = 3.dp,
                        color = ScanGreen,
                        shape = CircleShape
                    )
                    .clickable(
                        enabled = hasCameraPermission
                    ) {

                        /*
                         * File temporary untuk hasil foto
                         */

                        val photoFile = File(
                            context.cacheDir,
                            "siarab_${System.currentTimeMillis()}.jpg"
                        )

                        val outputOptions =
                            ImageCapture.OutputFileOptions
                                .Builder(photoFile)
                                .build()

                        /*
                         * Ambil foto
                         */

                        cameraController.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),

                            object :
                                ImageCapture.OnImageSavedCallback {

                                override fun onImageSaved(
                                    outputFileResults:
                                    ImageCapture.OutputFileResults
                                ) {

                                    /*
                                     * URI hasil foto
                                     */

                                    val photoUri =
                                        Uri.fromFile(photoFile)

                                    /*
                                     * Kirim foto ke PreviewScreen
                                     */

                                    onCaptureClick(photoUri)
                                }

                                override fun onError(
                                    exception: ImageCaptureException
                                ) {

                                    exception.printStackTrace()
                                }
                            }
                        )
                    }
            ) {

                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Ambil Foto",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.Center)
                )
            }
        }

        /*
         * =========================================================
         * BOTTOM NAVIGATION
         * =========================================================
         */

        ScanBottomNavigation(
            modifier = Modifier
                .align(Alignment.BottomCenter),

            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onScanClick = {},
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}


/*
 * =============================================================
 * SCAN CORNERS
 * =============================================================
 */

@Composable
private fun ScanCorners() {

    val cornerColor = ScanGreen
    val stroke = 4.dp

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        /*
         * TOP LEFT
         */

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(35.dp)
                .border(
                    width = stroke,
                    color = cornerColor,
                    shape = RoundedCornerShape(
                        topStart = 14.dp
                    )
                )
        )

        /*
         * TOP RIGHT
         */

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(35.dp)
                .border(
                    width = stroke,
                    color = cornerColor,
                    shape = RoundedCornerShape(
                        topEnd = 14.dp
                    )
                )
        )

        /*
         * BOTTOM LEFT
         */

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(35.dp)
                .border(
                    width = stroke,
                    color = cornerColor,
                    shape = RoundedCornerShape(
                        bottomStart = 14.dp
                    )
                )
        )

        /*
         * BOTTOM RIGHT
         */

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(35.dp)
                .border(
                    width = stroke,
                    color = cornerColor,
                    shape = RoundedCornerShape(
                        bottomEnd = 14.dp
                    )
                )
        )
    }
}


/*
 * =============================================================
 * BOTTOM NAVIGATION
 * =============================================================
 */

@Composable
private fun ScanBottomNavigation(
    modifier: Modifier = Modifier,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onScanClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Color(0xFF102A25)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),

        horizontalArrangement =
            Arrangement.SpaceAround,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        /*
         * BERANDA
         */

        ScanNavItem(
            icon = Icons.Default.Home,
            label = "Beranda",
            selected = false,
            onClick = onHomeClick
        )

        /*
         * HISTORY
         */

        ScanNavItem(
            icon = Icons.Default.History,
            label = "History",
            selected = false,
            onClick = onHistoryClick
        )

        /*
         * SCAN
         */

        ScanNavItem(
            icon = Icons.Default.PhotoCamera,
            label = "Scan",
            selected = true,
            onClick = onScanClick
        )

        /*
         * QUIZ
         */

        ScanNavItem(
            icon = Icons.Default.Quiz,
            label = "Quiz",
            selected = false,
            onClick = onQuizClick
        )

        /*
         * PROFIL
         */

        ScanNavItem(
            icon = Icons.Default.Person,
            label = "Profil",
            selected = false,
            onClick = onProfileClick
        )
    }
}


/*
 * =============================================================
 * NAV ITEM
 * =============================================================
 */

@Composable
private fun ScanNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = icon,
            contentDescription = label,

            tint =
                if (selected)
                    ScanGreen
                else
                    ScanGray,

            modifier = Modifier.size(23.dp)
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(
            text = label,

            color =
                if (selected)
                    ScanGreen
                else
                    ScanGray,

            fontSize = 11.sp,

            fontWeight =
                if (selected)
                    FontWeight.Bold
                else
                    FontWeight.Normal
        )
    }
}