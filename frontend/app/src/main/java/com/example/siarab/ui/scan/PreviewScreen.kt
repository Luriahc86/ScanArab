package com.example.siarab.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.theme.SiarabDarkBackground
import com.example.siarab.ui.theme.SiarabDarkSecondaryText
import com.example.siarab.ui.theme.SiarabDarkSurface
import com.example.siarab.ui.theme.SiarabDarkText
import com.example.siarab.ui.theme.SiarabLightBackground
import com.example.siarab.ui.theme.SiarabLightSecondaryText
import com.example.siarab.ui.theme.SiarabLightText
import com.example.siarab.ui.theme.SiarabTeal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PreviewScreen(
    darkTheme: Boolean = false,
    photoUri: Uri?,
    onBackClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onUsePhotoClick: () -> Unit
) {

    val context = LocalContext.current

    val background =
        if (darkTheme) SiarabDarkBackground else SiarabLightBackground

    val photoBackground =
        if (darkTheme) SiarabDarkSurface else Color(0xFFE7E3DC)

    val textPrimary =
        if (darkTheme) SiarabDarkText else SiarabLightText

    val textSecondary =
        if (darkTheme) SiarabDarkSecondaryText else SiarabLightSecondaryText

    val retakeBackground =
        if (darkTheme) SiarabDarkSurface else Color(0xFFE4DFD6)

    // Foto dimuat di background thread supaya layar tidak patah-patah.
    val photo by produceState<ImageBitmap?>(null, photoUri) {
        value = photoUri?.let { uri ->
            withContext(Dispatchers.IO) {
                loadPhoto(context, uri)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .navigationBarsPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                    tint = textPrimary
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "Pratinjau Foto",
                color = textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(photoBackground),
            contentAlignment = Alignment.Center
        ) {
            val loadedPhoto = photo

            when {
                loadedPhoto != null -> Image(
                    bitmap = loadedPhoto,
                    contentDescription = "Foto yang akan dipindai",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                photoUri != null -> CircularProgressIndicator(
                    color = SiarabTeal,
                    modifier = Modifier.size(32.dp)
                )

                else -> Text(
                    text = "Foto tidak ditemukan",
                    color = textSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = onRetakeClick,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = retakeBackground,
                    contentColor = textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text("Ambil Ulang")
            }

            Button(
                onClick = onUsePhotoClick,
                enabled = photo != null,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SiarabTeal,
                    contentColor = Color.White
                )
            ) {
                Text("Gunakan Foto")
            }
        }
    }
}


/*
 * Membaca foto dari Uri dengan ukuran diperkecil (hemat memori)
 * dan diputar sesuai orientasi kamera (EXIF).
 */
private fun loadPhoto(
    context: Context,
    uri: Uri,
    maxSize: Int = 1600
): ImageBitmap? = runCatching {

    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }

    var sampleSize = 1
    while (
        bounds.outWidth / (sampleSize * 2) >= maxSize ||
        bounds.outHeight / (sampleSize * 2) >= maxSize
    ) {
        sampleSize *= 2
    }

    val bitmap = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(
            it,
            null,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        )
    } ?: return@runCatching null

    val rotation = resolver.openInputStream(uri)?.use {
        when (
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } ?: 0f

    val rotated =
        if (rotation == 0f) {
            bitmap
        } else {
            Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                Matrix().apply { postRotate(rotation) },
                true
            )
        }

    rotated.asImageBitmap()
}.getOrNull()
