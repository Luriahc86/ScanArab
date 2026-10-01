package com.example.siarab.ui.quiz

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.ui.components.SiARABBottomBar
import kotlinx.coroutines.delay
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.BalooBhaijaan2

@Composable
fun MatchingKataGambarScreen(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    // =========================================================
    // BANK SOAL RANDOM
    // =========================================================

    var currentItems by remember {
        mutableStateOf(
            matchingBank
                .shuffled()
                .take(4)
        )
    }

    // Posisi gambar diacak
    var shuffledImages by remember {
        mutableStateOf(
            currentItems.shuffled()
        )
    }

    // =========================================================
    // SELECTION
    // =========================================================

    var selectedArabicId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedImageId by remember {
        mutableStateOf<Int?>(null)
    }

    // =========================================================
    // PASANGAN BENAR
    // =========================================================

    var matchedIds by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    // =========================================================
    // PASANGAN SALAH
    //
    // DIPISAH:
    // wrongArabicIds = kata Arab yang salah
    // wrongImageIds  = gambar yang salah
    // =========================================================

    var wrongArabicIds by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var wrongImageIds by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    // =========================================================
    // SELESAI
    // =========================================================

    var finished by remember {
        mutableStateOf(false)
    }

    // =========================================================
    // TOTAL YANG SUDAH DIJAWAB
    //
    // Setiap 1 pasangan salah hanya dihitung 1.
    // =========================================================

    val answeredCount =
        matchedIds.size + wrongArabicIds.size

    // =========================================================
    // CEK SELESAI
    // =========================================================

    LaunchedEffect(
        matchedIds.size,
        wrongArabicIds.size
    ) {

        if (
            currentItems.isNotEmpty() &&
            answeredCount == currentItems.size
        ) {

            delay(400)

            finished = true
        }
    }

    // =========================================================
    // DIALOG KONFIRMASI KELUAR
    // =========================================================

    var showExitDialog by remember { mutableStateOf(false) }
    var pendingNavigation by remember { mutableStateOf<(() -> Unit)?>(null) }

    val handleExit: (() -> Unit) -> Unit = { onConfirm ->
        if (!finished) {
            pendingNavigation = onConfirm
            showExitDialog = true
        } else {
            onConfirm()
        }
    }

    // =========================================================
    // BACK HANDLER
    // =========================================================

    BackHandler(enabled = !finished) {
        handleExit(onBackClick)
    }

    // =========================================================
    // COLORS
    // =========================================================

    val background =
        if (darkTheme)
            Color(0xFF17152E)
        else
            Color(0xFFFFF6DF)

    val surface =
        if (darkTheme)
            Color(0xFF221F42)
        else
            Color.White

    val cardBackground =
        if (darkTheme)
            Color(0xFF2D2956)
        else
            Color.White

    val primaryText =
        if (darkTheme)
            Color(0xFFF7F4FF)
        else
            Color(0xFF2B2560)

    val secondaryText =
        if (darkTheme)
            Color(0xFFABA5D3)
        else
            Color(0xFF6E6897)

    val border =
        if (darkTheme)
            Color(0xFF3B366A)
        else
            Color(0xFFF0E3C2)

    val green =
        Color(0xFF2F8FF0)

    val correctBackground =
        if (darkTheme)
            Color(0xFF1D2F5E)
        else
            Color(0xFFDDF4E8)

    val wrongBackground =
        if (darkTheme)
            Color(0xFF45233A)
        else
            Color(0xFFFFE5E5)

    val correctColor =
        Color(0xFF1FAF6B)

    val wrongColor =
        Color(0xFFFF5A5F)

    // =========================================================
    // MAIN
    // =========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        // =====================================================
        // CONTENT
        // =====================================================

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            if (finished) {

                MatchingResultContent(
                    darkTheme = darkTheme,
                    correctCount = matchedIds.size,
                    totalQuestions = currentItems.size,

                    onRetry = {

                        val newItems =
                            matchingBank
                                .shuffled()
                                .take(4)

                        currentItems =
                            newItems

                        shuffledImages =
                            newItems.shuffled()

                        selectedArabicId = null
                        selectedImageId = null

                        matchedIds =
                            emptySet()

                        wrongArabicIds =
                            emptySet()

                        wrongImageIds =
                            emptySet()

                        finished = false
                    },

                    onBackToQuiz =
                        onBackClick
                )

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                ) {

                    // =================================================
                    // HEADER
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(green)
                            .padding(
                                horizontal = 18.dp,
                                vertical = 12.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(
                                    RoundedCornerShape(10.dp)
                                )
                                .background(
                                    Color.White.copy(
                                        alpha = 0.18f
                                    )
                                )
                                .clickable {
                                    handleExit(onBackClick)
                                },
                            contentAlignment =
                                Alignment.Center
                        ) {

                            Icon(
                                imageVector =
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription =
                                    "Kembali",
                                tint = Color.White,
                                modifier =
                                    Modifier.size(20.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier.width(12.dp)
                        )

                        Text(
                            text =
                                "Matching Kata-Gambar",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight =
                                FontWeight.Bold,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "$answeredCount/${currentItems.size}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    // =================================================
                    // INSTRUCTION
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 18.dp,
                                vertical = 12.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                "Tap kata Arab, lalu tap gambarnya",
                            color =
                                secondaryText,
                            fontSize = 12.sp,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "$answeredCount/${currentItems.size}",
                            color = green,
                            fontSize = 12.sp,
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    // =================================================
                    // LABEL KOLOM
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 18.dp
                            ),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "KATA ARAB",
                            color =
                                secondaryText,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.Medium,
                            textAlign =
                                TextAlign.Center,
                            modifier =
                                Modifier.weight(1f)
                        )

                        Text(
                            text = "GAMBAR",
                            color =
                                secondaryText,
                            fontSize = 11.sp,
                            fontWeight =
                                FontWeight.Medium,
                            textAlign =
                                TextAlign.Center,
                            modifier =
                                Modifier.weight(1f)
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    // =================================================
                    // MATCHING GRID
                    // =================================================

                    currentItems.forEachIndexed {
                            index,
                            arabicItem
                        ->

                        val imageItem =
                            shuffledImages[index]

                        // ---------------------------------------------
                        // STATUS ARAB
                        // ---------------------------------------------

                        val arabicMatched =
                            matchedIds.contains(
                                arabicItem.id
                            )

                        val arabicWrong =
                            wrongArabicIds.contains(
                                arabicItem.id
                            )

                        val arabicSelected =
                            selectedArabicId ==
                                    arabicItem.id

                        // ---------------------------------------------
                        // STATUS IMAGE
                        // ---------------------------------------------

                        val imageMatched =
                            matchedIds.contains(
                                imageItem.id
                            )

                        val imageWrong =
                            wrongImageIds.contains(
                                imageItem.id
                            )

                        val imageSelected =
                            selectedImageId ==
                                    imageItem.id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 18.dp,
                                    vertical = 4.dp
                                ),
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            // =================================================
                            // KARTU KATA ARAB
                            // =================================================

                            val arabicBackground =
                                when {

                                    arabicMatched ->
                                        correctBackground

                                    arabicWrong ->
                                        wrongBackground

                                    else ->
                                        cardBackground
                                }

                            val arabicBorder =
                                when {

                                    arabicMatched ->
                                        green

                                    arabicWrong ->
                                        wrongColor

                                    arabicSelected ->
                                        green

                                    else ->
                                        border
                                }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(116.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        arabicBackground
                                    )
                                    .border(
                                        1.dp,
                                        arabicBorder,
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .clickable(
                                        enabled =
                                            !arabicMatched &&
                                                    !arabicWrong
                                    ) {

                                        selectedArabicId =
                                            if (
                                                selectedArabicId ==
                                                arabicItem.id
                                            ) {
                                                null
                                            } else {
                                                arabicItem.id
                                            }

                                        selectedImageId =
                                            null
                                    },
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Column(
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        fontFamily = BalooBhaijaan2,
                                        text =
                                            arabicItem.arabic,
                                        color =
                                            when {

                                                arabicMatched ->
                                                    green

                                                arabicWrong ->
                                                    wrongColor

                                                else ->
                                                    primaryText
                                            },
                                        fontSize =
                                            23.sp,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    if (arabicMatched) {

                                        Spacer(
                                            modifier =
                                                Modifier.height(
                                                    3.dp
                                                )
                                        )

                                        Icon(
                                            imageVector =
                                                Icons.Rounded.Check,
                                            contentDescription =
                                                "Benar",
                                            tint =
                                                green,
                                            modifier =
                                                Modifier.size(
                                                    15.dp
                                                )
                                        )
                                    }

                                    if (arabicWrong) {

                                        Spacer(
                                            modifier =
                                                Modifier.height(
                                                    3.dp
                                                )
                                        )

                                        Icon(
                                            imageVector =
                                                Icons.Rounded.Close,
                                            contentDescription =
                                                "Salah",
                                            tint =
                                                wrongColor,
                                            modifier =
                                                Modifier.size(
                                                    15.dp
                                                )
                                        )
                                    }
                                }
                            }

                            // =================================================
                            // KARTU GAMBAR
                            // =================================================

                            val imageBackground =
                                when {

                                    imageMatched ->
                                        correctBackground

                                    imageWrong ->
                                        wrongBackground

                                    else ->
                                        cardBackground
                                }

                            val imageBorder =
                                when {

                                    imageMatched ->
                                        green

                                    imageWrong ->
                                        wrongColor

                                    imageSelected ->
                                        green

                                    else ->
                                        border
                                }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(116.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        imageBackground
                                    )
                                    .border(
                                        1.dp,
                                        imageBorder,
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .clickable(
                                        enabled =
                                            selectedArabicId != null &&
                                                    !imageMatched &&
                                                    !imageWrong
                                    ) {

                                        val selectedId =
                                            selectedArabicId
                                                ?: return@clickable

                                        selectedImageId =
                                            imageItem.id

                                        // =================================
                                        // BENAR
                                        // =================================

                                        if (
                                            selectedId ==
                                            imageItem.id
                                        ) {

                                            matchedIds =
                                                matchedIds +
                                                        imageItem.id

                                        }

                                        // =================================
                                        // SALAH
                                        // =================================

                                        else {

                                            /*
                                             * PENTING:
                                             *
                                             * ID Arab dan ID gambar
                                             * disimpan TERPISAH.
                                             */

                                            wrongArabicIds =
                                                wrongArabicIds +
                                                        selectedId

                                            wrongImageIds =
                                                wrongImageIds +
                                                        imageItem.id
                                        }

                                        // Reset selection
                                        selectedArabicId =
                                            null

                                        selectedImageId =
                                            null
                                    },
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                // =================================================
                                // PLACEHOLDER
                                // =================================================

                                Icon(
                                    imageVector =
                                        Icons.Rounded.Image,
                                    contentDescription =
                                        imageItem.translation,
                                    tint =
                                        when {

                                            imageMatched ->
                                                green

                                            imageWrong ->
                                                wrongColor

                                            darkTheme ->
                                                Color(
                                                    0xFFABA5D3
                                                )

                                            else ->
                                                Color(
                                                    0xFF6E6897
                                                )
                                        },
                                    modifier =
                                        Modifier.size(42.dp)
                                )

                                if (imageMatched) {

                                    Icon(
                                        imageVector =
                                            Icons.Rounded.Check,
                                        contentDescription =
                                            "Benar",
                                        tint =
                                            green,
                                        modifier =
                                            Modifier
                                                .align(
                                                    Alignment.TopEnd
                                                )
                                                .padding(7.dp)
                                                .size(15.dp)
                                    )
                                }

                                if (imageWrong) {

                                    Icon(
                                        imageVector =
                                            Icons.Rounded.Close,
                                        contentDescription =
                                            "Salah",
                                        tint =
                                            wrongColor,
                                        modifier =
                                            Modifier
                                                .align(
                                                    Alignment.TopEnd
                                                )
                                                .padding(7.dp)
                                                .size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // =================================================
                    // INFO
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 18.dp
                            )
                            .clip(
                                RoundedCornerShape(10.dp)
                            )
                            .background(
                                if (darkTheme)
                                    Color(0xFF1D2F5E)
                                else
                                    Color(0xFFE4F0FD)
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 9.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.Info,
                            contentDescription =
                                null,
                            tint = green,
                            modifier =
                                Modifier.size(13.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.width(6.dp)
                        )

                        Text(
                            text =
                                "Pilih kata Arab dulu, lalu tap gambar yang sesuai",
                            color = green,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )
                }
            }
        }

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        SiARABBottomBar(
            selectedItem = "quiz",
            darkTheme = darkTheme,

            onHomeClick = { handleExit(onHomeClick) },
            onHistoryClick = { handleExit(onHistoryClick) },
            onTakePhotoClick = { handleExit(onTakePhotoClick) },
            onQuizClick = { handleExit(onQuizClick) },
            onProfileClick = { handleExit(onProfileClick) }
        )
    }

    // =========================================================
    // DIALOG KONFIRMASI KELUAR
    // =========================================================

    if (showExitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {
                showExitDialog = false
                pendingNavigation = null
            },
            title = {
                Text(
                    text = "Keluar dari Quiz?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryText
                )
            },
            text = {
                Text(
                    text = "Kemajuan quiz kamu tidak akan disimpan. Jika kamu masuk lagi, quiz akan diulang dari awal.",
                    fontSize = 13.sp,
                    color = secondaryText
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showExitDialog = false
                        val action = pendingNavigation
                        pendingNavigation = null
                        action?.invoke()
                    }
                ) {
                    Text(
                        text = "Keluar",
                        color = Color(0xFFFF5A5F),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showExitDialog = false
                        pendingNavigation = null
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = green,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}


// =====================================================================
// HASIL MATCHING
// =====================================================================

@Composable
private fun MatchingResultContent(
    darkTheme: Boolean,
    correctCount: Int,
    totalQuestions: Int,
    onRetry: () -> Unit,
    onBackToQuiz: () -> Unit
) {

    val background =
        if (darkTheme)
            Color(0xFF17152E)
        else
            Color(0xFFFFF6DF)

    val surface =
        if (darkTheme)
            Color(0xFF221F42)
        else
            Color.White

    val primaryText =
        if (darkTheme)
            Color(0xFFF7F4FF)
        else
            Color(0xFF2B2560)

    val secondaryText =
        if (darkTheme)
            Color(0xFFABA5D3)
        else
            Color(0xFF6E6897)

    val border =
        if (darkTheme)
            Color(0xFF3B366A)
        else
            Color(0xFFF0E3C2)

    val green =
        Color(0xFF2F8FF0)

    val wrongColor =
        Color(0xFFFF5A5F)

    val wrongCount =
        totalQuestions - correctCount

    val score =
        if (totalQuestions > 0) {

            (
                    correctCount.toFloat() /
                            totalQuestions.toFloat() *
                            100f
                    ).toInt()

        } else {
            0
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(
                rememberScrollState()
            )
    ) {

        // =================================================
        // HEADER
        // =================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(green)
                .padding(
                    top = 16.dp,
                    bottom = 20.dp
                ),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "Hasil Matching Kata",
                color =
                    Color.White.copy(
                        alpha = 0.9f
                    ),
                fontSize = 12.sp
            )

            Spacer(
                modifier =
                    Modifier.height(3.dp)
            )

            Text(
                fontFamily = Baloo2,
                text = "Quiz Selesai!",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        // =================================================
        // SCORE CARD
        // =================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                )
                .clip(
                    RoundedCornerShape(15.dp)
                )
                .background(surface)
                .padding(20.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .border(
                        width = 7.dp,
                        color = green,
                        shape = CircleShape
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    fontFamily = Baloo2,
                    text = "$score%",
                    color = green,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    when {

                        score >= 80 ->
                            "Sangat Baik"

                        score >= 60 ->
                            "Cukup Baik"

                        else ->
                            "Terus Berlatih"
                    },
                color = green,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(7.dp)
            )

            Text(
                text =
                    "Kamu menjawab benar " +
                            "$correctCount dari " +
                            "$totalQuestions soal",
                color = secondaryText,
                fontSize = 12.sp
            )
        }

        Spacer(
            modifier =
                Modifier.height(14.dp)
        )

        // =================================================
        // STATISTICS
        // =================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            MatchingStatCard(
                modifier =
                    Modifier.weight(1f),
                value =
                    correctCount.toString(),
                label = "Benar",
                background =
                    if (darkTheme)
                        Color(0xFF1D2F5E)
                    else
                        Color(0xFFDDF4E8),
                valueColor =
                    Color(0xFF1FAF6B),
                labelColor =
                    secondaryText
            )

            MatchingStatCard(
                modifier =
                    Modifier.weight(1f),
                value =
                    wrongCount.toString(),
                label = "Salah",
                background =
                    if (darkTheme)
                        Color(0xFF45233A)
                    else
                        Color(0xFFFFE5E5),
                valueColor =
                    wrongColor,
                labelColor =
                    secondaryText
            )

            MatchingStatCard(
                modifier =
                    Modifier.weight(1f),
                value =
                    totalQuestions.toString(),
                label = "Total",
                background =
                    if (darkTheme)
                        Color(0xFF1D2F5E)
                    else
                        Color(0xFFDDF4E8),
                valueColor =
                    Color(0xFF1FAF6B),
                labelColor =
                    secondaryText
            )
        }

        Spacer(
            modifier =
                Modifier.height(14.dp)
        )

        // =================================================
        // DISTRIBUSI
        // =================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                )
                .clip(
                    RoundedCornerShape(14.dp)
                )
                .background(surface)
                .padding(14.dp)
        ) {

            Text(
                text = "Distribusi Jawaban",
                color = primaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(
                        RoundedCornerShape(
                            10.dp
                        )
                    )
            ) {

                if (correctCount > 0) {

                    Box(
                        modifier = Modifier
                            .weight(
                                correctCount.toFloat()
                            )
                            .fillMaxSize()
                            .background(
                                Color(0xFF1FAF6B)
                            )
                    )
                }

                if (wrongCount > 0) {

                    Box(
                        modifier = Modifier
                            .weight(
                                wrongCount.toFloat()
                            )
                            .fillMaxSize()
                            .background(
                                Color(0xFFFF8A8E)
                            )
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        "Benar $score%",
                    color =
                        Color(0xFF1FAF6B),
                    fontSize = 11.sp
                )

                Text(
                    text =
                        "Salah ${100 - score}%",
                    color =
                        Color(0xFFFF8A8E),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(
            modifier =
                Modifier.height(14.dp)
        )

        // =================================================
        // ULANGI QUIZ
        // =================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                )
                .height(46.dp)
                .clip(
                    RoundedCornerShape(11.dp)
                )
                .background(green)
                .clickable {
                    onRetry()
                },
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text = "Ulangi Quiz",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier =
                Modifier.height(10.dp)
        )

        // =================================================
        // KEMBALI
        // =================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 18.dp
                )
                .height(43.dp)
                .clip(
                    RoundedCornerShape(11.dp)
                )
                .border(
                    1.dp,
                    border,
                    RoundedCornerShape(11.dp)
                )
                .clickable {
                    onBackToQuiz()
                },
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text =
                    "Kembali ke Pilihan Quiz",
                color = secondaryText,
                fontSize = 12.sp,
                fontWeight =
                    FontWeight.Medium
            )
        }

        Spacer(
            modifier =
                Modifier.height(20.dp)
        )
    }
}


// =====================================================================
// STAT CARD
// =====================================================================

@Composable
private fun MatchingStatCard(
    modifier: Modifier,
    value: String,
    label: String,
    background: Color,
    valueColor: Color,
    labelColor: Color
) {

    Column(
        modifier = modifier
            .height(70.dp)
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(background),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            fontFamily = Baloo2,
            text = value,
            color = valueColor,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(2.dp)
        )

        Text(
            text = label,
            color = labelColor,
            fontSize = 11.sp
        )
    }
}