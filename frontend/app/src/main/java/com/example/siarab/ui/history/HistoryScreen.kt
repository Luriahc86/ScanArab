package com.example.siarab.ui.history

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.siarab.ui.components.SiARABBottomBar

// =============================================================
// COLORS
// =============================================================

private val HistoryGreen = Color(0xFF3A8F82)
private val HistoryDarkGreen = Color(0xFF2D796F)

private val Background = Color(0xFFF7F5F1)
private val CardWhite = Color.White

private val TextDark = Color(0xFF24312F)
private val TextMuted = Color(0xFF7A8582)

private val ThumbnailBackground = Color(0xFFE8F3F0)
private val ThumbnailText = Color(0xFF3A8F82)


// =============================================================
// DATA MODEL
// =============================================================

data class HistoryItem(
    val id: Int,
    val arabic: String,
    val translation: String,
    val date: String,

    // Foto asli yang digunakan ketika kosa kata dibuat.
    // Nanti akan diisi dengan Uri foto hasil kamera.
    val imageUri: Uri? = null,

    // Placeholder sementara kalau imageUri belum tersedia.
    val placeholderText: String = ""
)


// =============================================================
// HISTORY SCREEN
// =============================================================

@Composable
fun HistoryScreen(
    historyItems: List<HistoryItem> = sampleHistoryItems(),

    onBackClick: () -> Unit = {},
    onTakePhotoClick: () -> Unit = {},
    onHistoryItemClick: (HistoryItem) -> Unit = {},
    onPlayClick: (HistoryItem) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredItems = historyItems.filter { item ->
        item.arabic.contains(searchQuery, ignoreCase = true) ||
                item.translation.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        // =====================================================
        // MAIN CONTENT
        //
        // HEADER TIDAK MASUK LazyColumn.
        // Jadi header akan tetap berada di atas ketika list
        // di-scroll.
        // =====================================================

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // =================================================
            // FIXED HEADER
            // =================================================
            HistoryHeader(
                totalItems = historyItems.size,
                searchQuery = searchQuery,
                onSearchQueryChange = {
                    searchQuery = it
                }
            )

            // =================================================
            // HISTORY LIST
            // =================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 13.dp,
                    bottom = 95.dp
                ),

                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                items(
                    items = filteredItems,
                    key = {
                        it.id
                    }
                ) { item ->

                    HistoryCard(
                        item = item,

                        onClick = {
                            onHistoryItemClick(item)
                        },

                        onPlayClick = {
                            onPlayClick(item)
                        }
                    )
                }
            }
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        SiARABBottomBar(
            modifier = Modifier
                .align(Alignment.BottomCenter),

            selectedItem = "history",

            onHomeClick = onHomeClick,

            onHistoryClick = onHistoryClick,

            onTakePhotoClick = onTakePhotoClick,

            onQuizClick = onQuizClick,

            onProfileClick = onProfileClick
        )
    }
}


// =============================================================
// HISTORY HEADER
// =============================================================

@Composable
private fun HistoryHeader(
    totalItems: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(HistoryGreen)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 16.dp
            )
    ) {

        // -----------------------------------------------------
        // TITLE
        // -----------------------------------------------------

        Text(
            text = "History Kosa Kata",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "$totalItems kata telah dipelajari",
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 10.sp
        )

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        // -----------------------------------------------------
        // SEARCH BAR
        // -----------------------------------------------------

        HistorySearchBar(
            value = searchQuery,
            onValueChange = onSearchQueryChange
        )
    }
}


// =============================================================
// SEARCH BAR
// =============================================================

@Composable
private fun HistorySearchBar(
    value: String,
    onValueChange: (String) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                Color.White.copy(alpha = 0.15f)
            )
            .padding(horizontal = 11.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Cari",
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(15.dp)
        )

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,

            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color.White,
                fontSize = 10.sp
            ),

            modifier = Modifier.fillMaxWidth(),

            decorationBox = { innerTextField ->

                if (value.isEmpty()) {
                    Text(
                        text = "Cari kata Arab atau arti...",
                        color = Color.White.copy(alpha = 0.60f),
                        fontSize = 10.sp
                    )
                }

                innerTextField()
            }
        )
    }
}


// =============================================================
// HISTORY CARD
// =============================================================

@Composable
private fun HistoryCard(
    item: HistoryItem,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(CardWhite)
            .clickable {
                onClick()
            }
            .padding(
                start = 12.dp,
                end = 10.dp
            ),

        verticalAlignment = Alignment.CenterVertically
    ) {

        // =====================================================
        // FOTO THUMBNAIL
        // =====================================================

        HistoryThumbnail(
            imageUri = item.imageUri,
            placeholderText = item.placeholderText
        )

        Spacer(
            modifier = Modifier.width(11.dp)
        )

        // =====================================================
        // WORD INFORMATION
        // =====================================================

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = item.arabic,
                color = TextDark,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = item.translation,
                color = TextDark,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = item.date,
                color = TextMuted,
                fontSize = 8.sp
            )
        }

        // =====================================================
        // DENGARKAN
        // =====================================================

        Row(
            modifier = Modifier
                .height(29.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .clickable {
                    onPlayClick()
                }
                .padding(
                    horizontal = 10.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.VolumeUp,
                contentDescription = "Dengarkan",
                tint = TextDark,
                modifier = Modifier.size(12.dp)
            )

            Spacer(
                modifier = Modifier.width(5.dp)
            )

            Text(
                text = "Dengarkan",
                color = TextDark,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        // =====================================================
        // ARROW
        // =====================================================

        Icon(
            imageVector = Icons.Default.ArrowForwardIos,
            contentDescription = "Detail",
            tint = Color(0xFFB6BDBA),
            modifier = Modifier.size(10.dp)
        )
    }
}


// =============================================================
// HISTORY THUMBNAIL
// =============================================================

@Composable
private fun HistoryThumbnail(
    imageUri: Uri?,
    placeholderText: String
) {

    val context = LocalContext.current

    var bitmap by remember(imageUri) {
        mutableStateOf<Bitmap?>(null)
    }

    // ---------------------------------------------------------
    // Kalau sudah ada foto asli, load foto tersebut.
    // ---------------------------------------------------------

    LaunchedEffect(imageUri) {

        if (imageUri != null) {

            bitmap = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver
                        .openInputStream(imageUri)
                        ?.use { inputStream ->
                            android.graphics.BitmapFactory
                                .decodeStream(inputStream)
                        }
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    // ---------------------------------------------------------
    // FOTO ASLI
    // ---------------------------------------------------------

    if (bitmap != null) {

        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Foto kosa kata",
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
        )

    } else {

        // -----------------------------------------------------
        // PLACEHOLDER SEMENTARA
        // -----------------------------------------------------

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ThumbnailBackground),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = placeholderText,
                color = ThumbnailText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// =============================================================
// BOTTOM NAVIGATION
// =============================================================


// =============================================================
// SAMPLE DATA
// =============================================================

private fun sampleHistoryItems(): List<HistoryItem> {

    return listOf(

        HistoryItem(
            id = 1,
            arabic = "كِتَابٌ",
            translation = "Buku",
            date = "12 Sep 2026",
            placeholderText = "ك"
        ),

        HistoryItem(
            id = 2,
            arabic = "قَلَمٌ",
            translation = "Pena",
            date = "11 Sep 2026",
            placeholderText = "ق"
        ),

        HistoryItem(
            id = 3,
            arabic = "مَدْرَسَةٌ",
            translation = "Sekolah",
            date = "10 Sep 2026",
            placeholderText = "م"
        ),

        HistoryItem(
            id = 4,
            arabic = "بَابٌ",
            translation = "Pintu",
            date = "9 Sep 2026",
            placeholderText = "ب"
        ),

        HistoryItem(
            id = 5,
            arabic = "مَاءٌ",
            translation = "Air",
            date = "8 Sep 2026",
            placeholderText = "م"
        ),

        HistoryItem(
            id = 6,
            arabic = "بَيْتٌ",
            translation = "Rumah",
            date = "7 Sep 2026",
            placeholderText = "ب"
        )
    )
}