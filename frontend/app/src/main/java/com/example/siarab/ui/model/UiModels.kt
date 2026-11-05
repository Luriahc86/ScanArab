package com.example.siarab.ui.model

import com.example.siarab.data.HistoryItemDto
import com.example.siarab.data.QuizQuestionDto
import com.example.siarab.data.QuizSummaryDto
import com.example.siarab.data.RecognizeData
import com.example.siarab.data.StatsDto
import com.example.siarab.ui.history.HistoryItem
import com.example.siarab.ui.quiz.PilihanGandaQuestion
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

// =============================================================
// MODEL UNTUK LAYAR
// =============================================================

data class DayCount(
    val label: String,
    val count: Int,
    val isToday: Boolean
)

data class LearningSummary(
    val totalScans: Int,
    val uniqueWords: Int,
    val weekTotalScans: Int,
    val weekUniqueWords: Int,
    val week: List<DayCount>,
    val quizAnswered: Int,
    val quizAccuracy: Int,
    val quizToday: Int,
    val scansToday: Int = 0
) {
    companion object {
        val Empty = LearningSummary(
            totalScans = 0,
            uniqueWords = 0,
            weekTotalScans = 0,
            weekUniqueWords = 0,
            week = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                .map { DayCount(it, 0, false) },
            quizAnswered = 0,
            quizAccuracy = 0,
            quizToday = 0
        )
    }
}

data class ScanResult(
    val arabic: String,
    val transliteration: String,
    val translation: String,
    // 0 - 100
    val confidencePercent: Int,
    val savedToHistory: Boolean,
    val isMock: Boolean = false,
    val translationNotice: String? = null
)

// Target harian di kartu Home. Backend belum menyimpan target per user.
const val DailyQuizTarget = 10

// Grafik batang membagi dengan nilai terbesar; minimal 1 supaya
// minggu tanpa aktivitas tidak menghasilkan NaN (dan crash).
fun List<DayCount>.chartMax(): Int = maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1

// ---------------------------------------------------------
// KONVERSI DARI JSON
// ---------------------------------------------------------

fun StatsDto.toSummary(quiz: QuizSummaryDto?, todayIso: String): LearningSummary =
    LearningSummary(
        totalScans = totalScans,
        uniqueWords = uniqueWords,
        weekTotalScans = week.totalScans,
        weekUniqueWords = week.uniqueWords,
        week = week.days.map { DayCount(it.label, it.scans, it.date == todayIso) },
        quizAnswered = this.quiz.answered,
        quizAccuracy = this.quiz.accuracy,
        quizToday = quiz?.today?.answered ?: 0,
        scansToday = week.days.firstOrNull { it.date == todayIso }?.scans ?: 0
    )

fun RecognizeData.toScanResult() = ScanResult(
    arabic = harakat.ifBlank { wordRaw },
    transliteration = phonetic.orEmpty(),
    translation = translation.ifBlank { "Terjemahan belum tersedia" },
    confidencePercent = (confidence * 100).roundToInt().coerceIn(0, 100),
    savedToHistory = scanId != null,
    isMock = ocrMode == "mock",
    translationNotice = when (translationStatus) {
        "unavailable" -> when (translationErrorCode) {
            "TRANSLATION_TIMEOUT" -> "Tulisan Arab berhasil dikenali. Layanan terjemahan terlalu lama merespons."
            else -> "Tulisan Arab berhasil dikenali, tetapi terjemahan sedang tidak tersedia."
        }
        "disabled" -> "Terjemahan tidak diaktifkan untuk scan ini."
        else -> null
    }
)

fun HistoryItemDto.toHistoryItem(imageUri: String? = null) = HistoryItem(
    id = id,
    arabicText = vocab?.harakat ?: "—",
    translation = vocab?.translation ?: "Detail kosakata belum tersedia",
    transliteration = vocab?.phonetic.orEmpty(),
    date = formatScanDate(scannedAt),
    imageUri = imageUri
)

fun QuizQuestionDto.toPilihanGanda() = PilihanGandaQuestion(
    id = questionId,
    arabic = prompt,
    transliteration = phonetic.orEmpty(),
    correctAnswer = correctAnswer,
    options = options,
    wordId = wordId,
    questionType = questionType
)

// ---------------------------------------------------------
// TANGGAL
// ---------------------------------------------------------

private val IndonesianMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

// Backend mengirim waktu UTC tanpa zona, misal "2026-10-14T01:22:34.123456".
// Diubah ke zona waktu HP, contoh "14 Okt 2026".
fun formatScanDate(utcIso: String, zone: TimeZone = TimeZone.getDefault()): String {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val date = runCatching { parser.parse(utcIso.take(19)) }.getOrNull() ?: return utcIso.take(10)

    val calendar = java.util.Calendar.getInstance(zone).apply { time = date }
    val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
    val month = IndonesianMonths[calendar.get(java.util.Calendar.MONTH)]
    val year = calendar.get(java.util.Calendar.YEAR)
    return "$day $month $year"
}

// Tanggal hari ini (zona HP) dalam format yang sama dengan backend, "2026-10-14".
fun todayIso(zone: TimeZone = TimeZone.getDefault()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zone }.format(java.util.Date())
