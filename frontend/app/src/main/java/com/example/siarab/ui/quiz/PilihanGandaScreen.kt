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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siarab.data.ApiResult
import com.example.siarab.data.QuizSubmitDto
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import com.example.siarab.ui.components.ErrorMessage
import com.example.siarab.ui.components.LoadingOrError
import com.example.siarab.ui.components.SiARABBottomBar
import com.example.siarab.ui.theme.Baloo2
import com.example.siarab.ui.theme.BalooBhaijaan2

@Composable
fun PilihanGandaScreen(
    darkTheme: Boolean,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onQuizClick: () -> Unit,
    onProfileClick: () -> Unit,
    guestMode: Boolean = false,

    loadQuestions: suspend () -> ApiResult<List<PilihanGandaQuestion>>,
    onQuizFinished: suspend (List<Pair<PilihanGandaQuestion, String>>, String) -> ApiResult<QuizSubmitDto>

) {

    // =========================================================
    // SOAL
    // =========================================================

    var quizQuestions by remember {
        mutableStateOf<List<PilihanGandaQuestion>>(emptyList())
    }

    var loadAttempt by remember {
        mutableIntStateOf(0)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var loadError by remember {
        mutableStateOf<String?>(null)
    }

    val answers = remember {
        mutableStateListOf<Pair<PilihanGandaQuestion, String>>()
    }

    val currentLoadQuestions by rememberUpdatedState(loadQuestions)

    LaunchedEffect(loadAttempt) {
        isLoading = true
        loadError = null

        when (val result = currentLoadQuestions()) {
            is ApiResult.Success -> {
                quizQuestions = result.data.map { question ->
                    question.copy(options = question.options.shuffled())
                }
                if (quizQuestions.isEmpty()) {
                    loadError = "Belum ada soal kuis. Scan beberapa kata dulu."
                }
            }

            is ApiResult.Failure -> {
                loadError = result.message
            }
        }

        isLoading = false
    }

    var currentQuestion by remember {
        mutableIntStateOf(0)
    }

    var selectedAnswer by remember {
        mutableStateOf<String?>(null)
    }

    var correctCount by remember {
        mutableIntStateOf(0)
    }

    var wrongCount by remember {
        mutableIntStateOf(0)
    }

    var finished by remember {
        mutableStateOf(false)
    }

    var submitAttempt by remember { mutableIntStateOf(0) }
    var submitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var savedResult by remember { mutableStateOf<QuizSubmitDto?>(null) }
    var requestKey by remember { mutableStateOf(java.util.UUID.randomUUID().toString()) }
    val submitAnswers by rememberUpdatedState(onQuizFinished)
    LaunchedEffect(finished, submitAttempt) {
        if (finished && savedResult == null) {
            submitting = true
            submitError = null
            try {
                when (val result = submitAnswers(answers.toList(), requestKey)) {
                    is ApiResult.Success -> savedResult = result.data
                    is ApiResult.Failure -> submitError = result.message
                }
            } finally { submitting = false }
        }
    }

    // =========================================================
    // NAVIGASI KEMBALI
    // =========================================================

    // Keluar sebelum selesai membuang state layar tanpa mengirim hasil.
    // Tunggu pengiriman hasil yang sudah dimulai agar statusnya tidak ambigu.
    BackHandler(enabled = !finished && !isLoading && loadError == null) { onBackClick() }
    BackHandler(enabled = submitting) { }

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

    val cardSurface =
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

    val green = Color(0xFF2F8FF0)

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

    val correctColor = Color(0xFF1FAF6B)
    val wrongColor = Color(0xFFFF5A5F)

    // =========================================================
    // MAIN
    // =========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            if (isLoading || loadError != null) {

                LoadingOrError(
                    isLoading = isLoading,
                    errorMessage = loadError,
                    textColor = primaryText,
                    onRetry = {
                        loadAttempt++
                    }
                )

            } else if (finished) {

                val saved = savedResult
                if (saved == null) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Jawaban selesai", color = primaryText)
                        Text(if (submitting) "Menyimpan hasil..." else "Hasil belum terkonfirmasi tersimpan.", color = secondaryText)
                        if (submitting) CircularProgressIndicator()
                        ErrorMessage(submitError)
                        if (submitError != null) Text("Jawaban tetap tersedia. Periksa koneksi ke laptop, lalu coba simpan lagi.", color = secondaryText)
                        if (submitError != null) Button(enabled = !submitting, onClick = {
                            if (!submitting) { submitting = true; submitAttempt++ }
                        }) { Text("Coba simpan lagi") }
                    }
                } else QuizResultContent(
                    darkTheme = darkTheme,
                    guestMode = guestMode,
                    correctCount = saved.correct,
                    totalQuestions = saved.total,
                    serverScore = saved.score,
                    onRetry = {
                        currentQuestion = 0
                        selectedAnswer = null
                        correctCount = 0
                        wrongCount = 0
                        answers.clear()
                        requestKey = java.util.UUID.randomUUID().toString()
                        savedResult = null
                        submitError = null
                        finished = false
                        isLoading = true
                        loadAttempt++
                    },
                    onBackToQuiz = onBackClick
                )

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                ) {

                    val question =
                        quizQuestions[currentQuestion]

                    // =================================================
                    // HEADER
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(green)
                            .padding(
                                horizontal = 18.dp,
                                vertical = 14.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(onClick = onBackClick)
                                .background(
                                    Color.White.copy(
                                        alpha = 0.18f
                                    )
                                ),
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
                            text = "Pilihan Ganda",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "${currentQuestion + 1}/${quizQuestions.size}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // =================================================
                    // PROGRESS
                    // =================================================

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 18.dp,
                                vertical = 16.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                "Soal ${currentQuestion + 1} dari ${quizQuestions.size}",
                            color = secondaryText,
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(3.dp)
                        ) {

                            repeat(quizQuestions.size) { index ->

                                Box(
                                    modifier = Modifier
                                        .width(
                                            if (index <= currentQuestion)
                                                14.dp
                                            else
                                                5.dp
                                        )
                                        .height(5.dp)
                                        .clip(
                                            RoundedCornerShape(10.dp)
                                        )
                                        .background(
                                            if (
                                                index <= currentQuestion
                                            )
                                                green
                                            else if (darkTheme)
                                                Color(0xFF17152E)
                                            else
                                                Color(0xFFF0E3C2)
                                        )
                                )
                            }
                        }
                    }

                    // =================================================
                    // QUESTION CARD
                    // =================================================

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                            .background(surface)
                            .border(
                                1.dp,
                                border,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 22.dp
                            ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            fontFamily = BalooBhaijaan2,
                            text = question.arabic,
                            color = primaryText,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = question.transliteration,
                            color = secondaryText,
                            fontSize = 13.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = "Apa arti kata di atas?",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    // =================================================
                    // OPTIONS
                    // =================================================

                    question.options.forEach { answer ->

                        val isSelected =
                            selectedAnswer == answer

                        val isCorrect =
                            answer == question.correctAnswer

                        val answered =
                            selectedAnswer != null

                        val answerBackground =
                            when {
                                answered &&
                                        isSelected &&
                                        isCorrect ->
                                    correctBackground

                                answered &&
                                        isSelected &&
                                        !isCorrect ->
                                    wrongBackground

                                else ->
                                    cardSurface
                            }

                        val answerBorder =
                            when {
                                answered &&
                                        isSelected &&
                                        isCorrect ->
                                    correctColor

                                answered &&
                                        isSelected &&
                                        !isCorrect ->
                                    wrongColor

                                else ->
                                    border
                            }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 18.dp,
                                    vertical = 5.dp
                                )
                                .height(46.dp)
                                .clip(
                                    RoundedCornerShape(11.dp)
                                )
                                .background(
                                    answerBackground
                                )
                                .border(
                                    1.dp,
                                    answerBorder,
                                    RoundedCornerShape(11.dp)
                                )
                                .clickable(
                                    enabled =
                                        selectedAnswer == null
                                ) {

                                    selectedAnswer =
                                        answer

                                    answers.add(question to answer)

                                    if (
                                        answer ==
                                        question.correctAnswer
                                    ) {
                                        correctCount++
                                    } else {
                                        wrongCount++
                                    }
                                }
                                .padding(horizontal = 14.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = displayQuizAnswer(answer),
                                color =
                                    when {
                                        answered &&
                                                isSelected &&
                                                isCorrect ->
                                            correctColor

                                        answered &&
                                                isSelected &&
                                                !isCorrect ->
                                            wrongColor

                                        else ->
                                            primaryText
                                    },
                                fontSize = 13.sp,
                                fontWeight =
                                    if (isSelected)
                                        FontWeight.Medium
                                    else
                                        FontWeight.Normal,
                                modifier =
                                    Modifier.weight(1f)
                            )

                            if (
                                answered &&
                                isSelected &&
                                isCorrect
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Rounded.Check,
                                    contentDescription =
                                        "Benar",
                                    tint = correctColor,
                                    modifier =
                                        Modifier.size(18.dp)
                                )
                            }

                            if (
                                answered &&
                                isSelected &&
                                !isCorrect
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Rounded.Close,
                                    contentDescription =
                                        "Salah",
                                    tint = wrongColor,
                                    modifier =
                                        Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // =================================================
                    // FEEDBACK
                    // =================================================

                    if (selectedAnswer != null) {

                        val answerIsCorrect =
                            selectedAnswer ==
                                    question.correctAnswer

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 18.dp,
                                    vertical = 8.dp
                                )
                                .clip(
                                    RoundedCornerShape(11.dp)
                                )
                                .background(
                                    if (answerIsCorrect)
                                        correctBackground
                                    else
                                        wrongBackground
                                )
                                .border(
                                    1.dp,
                                    if (answerIsCorrect)
                                        correctColor
                                    else
                                        wrongColor,
                                    RoundedCornerShape(11.dp)
                                )
                                .padding(12.dp)
                        ) {

                            Text(
                                text =
                                    if (answerIsCorrect)
                                        "✓ Benar!"
                                    else
                                        "✕ Kurang tepat",
                                color =
                                    if (answerIsCorrect)
                                        correctColor
                                    else
                                        wrongColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (!answerIsCorrect) {

                                Spacer(
                                    modifier =
                                        Modifier.height(3.dp)
                                )

                                Text(
                                    text =
                                        "Jawaban yang benar: " +
                                                displayQuizAnswer(question.correctAnswer),
                                    color = secondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(2.dp)
                        )

                        // =================================================
                        // NEXT BUTTON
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
                                    if (selectedAnswer == null || finished) return@clickable
                                    if (
                                        currentQuestion <
                                        quizQuestions.lastIndex
                                    ) {

                                        currentQuestion++
                                        selectedAnswer = null

                                    } else {

                                        finished = true
                                        submitting = true
                                    }
                                },
                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(
                                text =
                                    if (
                                        currentQuestion <
                                        quizQuestions.lastIndex
                                    )
                                        "Soal Berikutnya"
                                    else
                                        "Lihat Hasil",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )
                }
            }
        }

        // =========================================================
        // BOTTOM NAV
        // =========================================================

        if (!guestMode) SiARABBottomBar(
            selectedItem = "quiz",
            darkTheme = darkTheme,

            onHomeClick = {
                if (!submitting) {
                    onHomeClick()
                }
            },

            onHistoryClick = {
                if (!submitting) {
                    onHistoryClick()
                }
            },

            onTakePhotoClick = {
                if (!submitting) {
                    onTakePhotoClick()
                }
            },

            onQuizClick = {
                if (!submitting) {
                    onQuizClick()
                }
            },

            onProfileClick = {
                if (!submitting) {
                    onProfileClick()
                }
            }
        )
    }
}


// =====================================================================
// HASIL QUIZ
// =====================================================================

@Composable
private fun QuizResultContent(
    darkTheme: Boolean,
    guestMode: Boolean,
    correctCount: Int,
    totalQuestions: Int,
    serverScore: Int,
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

    val green = Color(0xFF2F8FF0)

    val wrongColor = Color(0xFFFF5A5F)

    val wrongCount =
        totalQuestions - correctCount

    val score = serverScore

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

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
                        text = "Hasil Pilihan Ganda",
                        color = Color.White.copy(
                            alpha = 0.9f
                        ),
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        fontFamily = Baloo2,
                        text = if (guestMode) "Hasil tidak disimpan" else "Hasil tersimpan",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // =================================================
                // SCORE CARD
                // =================================================

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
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
                        modifier = Modifier.height(12.dp)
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
                        modifier = Modifier.height(7.dp)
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
                    modifier = Modifier.height(14.dp)
                )

                // =================================================
                // STATS
                // =================================================

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    ResultStatCard(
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
                        valueColor = Color(0xFF1FAF6B),
                        labelColor = secondaryText
                    )

                    ResultStatCard(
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
                        valueColor = wrongColor,
                        labelColor = secondaryText
                    )

                    ResultStatCard(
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
                        valueColor = Color(0xFF1FAF6B),
                        labelColor = secondaryText
                    )
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // =================================================
                // DISTRIBUSI
                // =================================================

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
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
                        modifier = Modifier.height(10.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(
                                RoundedCornerShape(10.dp)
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
                        modifier = Modifier.height(6.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Benar $score%",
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
                    modifier = Modifier.height(14.dp)
                )

                // =================================================
                // ULANGI
                // =================================================

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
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
                    modifier = Modifier.height(10.dp)
                )

                // =================================================
                // KEMBALI
                // =================================================

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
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
                        text = "Kembali ke Pilihan Quiz",
                        color = secondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}


// =====================================================================
// STAT CARD
// =====================================================================

@Composable
private fun ResultStatCard(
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
            modifier = Modifier.height(2.dp)
        )

        Text(
            text = label,
            color = labelColor,
            fontSize = 11.sp
        )
    }
}
