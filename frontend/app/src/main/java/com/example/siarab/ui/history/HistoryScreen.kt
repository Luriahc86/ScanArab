package com.example.siarab.ui.history

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.BalooBhaijaan2

// ============================================================
// MODEL
// ============================================================

data class HistoryItem(
    val id: Int,
    val arabicText: String,
    val translation: String,
    val transliteration: String,
    val date: String,
    val imageUri: String? = null
)

// ============================================================
// SAMPLE DATA
// ============================================================

private val sampleHistory = listOf(
    HistoryItem(
        id = 1,
        arabicText = "كِتَاب",
        translation = "Buku",
        transliteration = "Kitāb",
        date = "16 Sep 2026",
        imageUri = null
    ),
    HistoryItem(
        id = 2,
        arabicText = "قَلَم",
        translation = "Pena",
        transliteration = "Qalam",
        date = "15 Sep 2026",
        imageUri = null
    ),
    HistoryItem(
        id = 3,
        arabicText = "بَيْت",
        translation = "Rumah",
        transliteration = "Bayt",
        date = "14 Sep 2026",
        imageUri = null
    ),
    HistoryItem(
        id = 4,
        arabicText = "مَاء",
        translation = "Air",
        transliteration = "Mā'",
        date = "13 Sep 2026",
        imageUri = null
    ),
    HistoryItem(
        id = 5,
        arabicText = "مَدْرَسَة",
        translation = "Sekolah",
        transliteration = "Madrasah",
        date = "12 Sep 2026",
        imageUri = null
    )
)

// ============================================================
// MAIN SCREEN
// ============================================================

@Composable
fun HistoryScreen(
    darkTheme: Boolean,
    onTakePhotoClick: () -> Unit,
    onHistoryItemClick: (id: Int) -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBackClick: () -> Unit = {},
    onPlayClick: () -> Unit = {},

    // Data dari GET /history. Kalau onSearchChange diisi, pencarian
    // dilakukan backend (?search=) dan tidak difilter lagi di sini.
    historyItems: List<HistoryItem> = sampleHistory,
    onSearchChange: ((String) -> Unit)? = null,
    onLoadMore: () -> Unit = {}
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredHistory = remember(searchQuery, historyItems) {
        if (searchQuery.isBlank() || onSearchChange != null) {
            historyItems
        } else {
            historyItems.filter { item ->
                item.arabicText.contains(
                    searchQuery,
                    ignoreCase = true
                ) ||
                        item.translation.contains(
                            searchQuery,
                            ignoreCase = true
                        ) ||
                        item.transliteration.contains(
                            searchQuery,
                            ignoreCase = true
                        )
            }
        }
    }

    // ========================================================
    // COLORS
    // ========================================================

    val backgroundColor = if (darkTheme) {
        Color(0xFF17152E)
    } else {
        Color(0xFFFFF6DF)
    }

    val surfaceColor = if (darkTheme) {
        Color(0xFF221F42)
    } else {
        Color.White
    }

    val surfaceVariantColor = if (darkTheme) {
        Color(0xFF2D2956)
    } else {
        Color(0xFFFFF6DF)
    }

    val primaryTextColor = if (darkTheme) {
        Color(0xFFF7F4FF)
    } else {
        Color(0xFF2B2560)
    }

    val secondaryTextColor = if (darkTheme) {
        Color(0xFFABA5D3)
    } else {
        Color(0xFF6E6897)
    }

    val borderColor = if (darkTheme) {
        Color(0xFF3B366A)
    } else {
        Color(0xFFF0E3C2)
    }

    val tealColor = Color(0xFF2F8FF0)

    // ========================================================
    // ROOT
    // ========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {

        // ----------------------------------------------------
        // HEADER
        // ----------------------------------------------------

        HistoryHeader(
            primaryTextColor = primaryTextColor,
            secondaryTextColor = secondaryTextColor,
            onBackClick = onBackClick
        )

        // ----------------------------------------------------
        // SEARCH
        // ----------------------------------------------------

        HistorySearchBar(
            searchQuery = searchQuery,
            onSearchChange = {
                searchQuery = it
                onSearchChange?.invoke(it)
            },
            primaryTextColor = primaryTextColor,
            secondaryTextColor = secondaryTextColor,
            borderColor = borderColor,
            searchBackground = surfaceColor,
            tealColor = tealColor
        )

        // ----------------------------------------------------
        // CONTENT
        // ----------------------------------------------------

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            if (filteredHistory.isEmpty()) {

                EmptyHistoryState(
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                    surfaceVariantColor = surfaceVariantColor
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    itemsIndexed(
                        items = filteredHistory,
                        key = { _, item -> item.id }
                    ) { index, item ->

                        // Muat halaman berikutnya saat item terakhir tampil.
                        if (index == filteredHistory.lastIndex) {
                            LaunchedEffect(filteredHistory.size) {
                                onLoadMore()
                            }
                        }

                        HistoryCard(
                            item = item,
                            cardSurface = surfaceColor,
                            textPrimary = primaryTextColor,
                            textSecondary = secondaryTextColor,
                            cardBorder = borderColor,
                            thumbnailBackground = surfaceVariantColor,
                            thumbnailText = primaryTextColor,
                            buttonBackground = surfaceVariantColor,
                            arrowColor = tealColor,
                            onClick = {
                                onHistoryItemClick(item.id)
                            }
                        )
                    }
                }
            }
        }

        // ----------------------------------------------------
        // BOTTOM BAR
        // ----------------------------------------------------

        SiARABBottomBar(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            selectedItem = "history",
            darkTheme = darkTheme,
            onHomeClick = onHomeClick,
            onHistoryClick = onHistoryClick,
            onTakePhotoClick = onTakePhotoClick,
            onQuizClick = onQuizClick,
            onProfileClick = onProfileClick
        )
    }
}

// ============================================================
// HEADER
// ============================================================

@Composable
private fun HistoryHeader(
    primaryTextColor: Color,
    secondaryTextColor: Color,
    onBackClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 18.dp,
                bottom = 8.dp
            )
    ) {

        Text(
            fontFamily = Baloo2,
            text = "Riwayat Pembelajaran",
            color = primaryTextColor,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "Lihat kembali hasil pembelajaranmu",
            color = secondaryTextColor,
            fontSize = 14.sp
        )
    }
}

// ============================================================
// SEARCH BAR
// ============================================================

@Composable
private fun HistorySearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    borderColor: Color,
    searchBackground: Color,
    tealColor: Color
) {

    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        singleLine = true,

        placeholder = {
            Text(
                text = "Cari riwayat...",
                color = secondaryTextColor
            )
        },

        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Cari",
                tint = secondaryTextColor
            )
        },

        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onSearchChange("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus",
                        tint = secondaryTextColor
                    )
                }
            }
        },

        shape = RoundedCornerShape(14.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = searchBackground,
            unfocusedContainerColor = searchBackground,

            focusedTextColor = primaryTextColor,
            unfocusedTextColor = primaryTextColor,

            focusedBorderColor = tealColor,
            unfocusedBorderColor = borderColor,

            cursorColor = tealColor,

            focusedLeadingIconColor = tealColor,
            unfocusedLeadingIconColor = secondaryTextColor
        )
    )
}

// ============================================================
// HISTORY CARD
// ============================================================

@Composable
private fun HistoryCard(
    item: HistoryItem,
    cardSurface: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBorder: Color,
    thumbnailBackground: Color,
    thumbnailText: Color,
    buttonBackground: Color,
    arrowColor: Color,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(18.dp)
            )
            .background(cardSurface)
            .border(
                width = 1.dp,
                color = cardBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable {
                onClick()
            }
            .padding(12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        // ----------------------------------------------------
        // THUMBNAIL
        // ----------------------------------------------------

        HistoryThumbnail(
            imageUri = item.imageUri,
            arabicText = item.arabicText,
            thumbnailBackground = thumbnailBackground,
            thumbnailText = thumbnailText
        )

        Spacer(
            modifier = Modifier.width(14.dp)
        )

        // ----------------------------------------------------
        // TEXT
        // ----------------------------------------------------

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                fontFamily = BalooBhaijaan2,
                text = item.arabicText,
                color = textPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = item.transliteration,
                color = textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                modifier = Modifier.height(3.dp)
            )

            Text(
                text = item.translation,
                color = textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = textSecondary
                )

                Spacer(
                    modifier = Modifier.width(5.dp)
                )

                Text(
                    text = item.date,
                    color = textSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        // ----------------------------------------------------
        // ARROW
        // ----------------------------------------------------

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(
                    RoundedCornerShape(12.dp)
                )
                .background(buttonBackground),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Detail",
                modifier = Modifier.size(15.dp),
                tint = arrowColor
            )
        }
    }
}

// ============================================================
// THUMBNAIL
// TANPA COIL
// ============================================================

@Composable
private fun HistoryThumbnail(
    imageUri: String?,
    arabicText: String,
    thumbnailBackground: Color,
    thumbnailText: Color
) {

    val context = LocalContext.current

    val bitmap: Bitmap? = remember(imageUri) {

        if (imageUri.isNullOrBlank()) {
            null
        } else {
            try {
                val uri = Uri.parse(imageUri)

                context.contentResolver
                    .openInputStream(uri)
                    ?.use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)
                    }
            } catch (e: Exception) {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(thumbnailBackground),
        contentAlignment = Alignment.Center
    ) {

        if (bitmap != null) {

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Gambar riwayat",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

        } else {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color(0xFF2F8FF0)
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                Text(
                    fontFamily = BalooBhaijaan2,
                    text = arabicText,
                    color = thumbnailText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================
// EMPTY STATE
// ============================================================

@Composable
private fun EmptyHistoryState(
    primaryTextColor: Color,
    secondaryTextColor: Color,
    surfaceVariantColor: Color
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(
                    RoundedCornerShape(20.dp)
                )
                .background(surfaceVariantColor),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = Color(0xFF2F8FF0)
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            fontFamily = Baloo2,
            text = "Belum ada riwayat",
            color = primaryTextColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = "Hasil scan dan pembelajaranmu akan muncul di sini.",
            color = secondaryTextColor,
            fontSize = 13.sp
        )
    }
}