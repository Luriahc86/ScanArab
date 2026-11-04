package com.example.siarab.ui.model

import com.example.siarab.data.DayActivityDto
import com.example.siarab.data.QuizStatsDto
import com.example.siarab.data.QuizSummaryDto
import com.example.siarab.data.RecognizeData
import com.example.siarab.data.StatsDto
import com.example.siarab.data.WeekActivityDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class UiModelsTest {

    private val wib = TimeZone.getTimeZone("Asia/Jakarta")

    @Test
    fun formatScanDate_convertsUtcToLocalDay() {
        // 20:00 UTC = 03:00 WIB keesokan harinya.
        assertEquals("15 Okt 2026", formatScanDate("2026-10-14T20:00:00.123456", wib))
        assertEquals("14 Okt 2026", formatScanDate("2026-10-14T01:00:00", wib))
    }

    @Test
    fun formatScanDate_badInputDoesNotCrash() {
        assertEquals("2026-10-14", formatScanDate("2026-10-14", wib))
        assertEquals("", formatScanDate("", wib))
    }

    @Test
    fun chartMax_neverZero() {
        assertEquals(1, LearningSummary.Empty.week.chartMax())
        assertEquals(1, emptyList<DayCount>().chartMax())
        assertEquals(5, listOf(DayCount("Sen", 2, false), DayCount("Sel", 5, true)).chartMax())
    }

    @Test
    fun statsToSummary_marksToday() {
        val stats = StatsDto(
            totalScans = 9,
            uniqueWords = 4,
            week = WeekActivityDto(
                startDate = "2026-10-12",
                endDate = "2026-10-18",
                totalScans = 3,
                uniqueWords = 2,
                days = listOf(
                    DayActivityDto("2026-10-12", "Sen", 1),
                    DayActivityDto("2026-10-13", "Sel", 2)
                )
            ),
            quiz = QuizStatsDto(answered = 10, correct = 7, accuracy = 70)
        )
        val quiz = QuizSummaryDto(
            overall = QuizStatsDto(10, 7, 70),
            recent = QuizStatsDto(10, 7, 70),
            today = QuizStatsDto(4, 3, 75)
        )

        val summary = stats.toSummary(quiz, todayIso = "2026-10-13")

        assertEquals(4, summary.uniqueWords)
        assertEquals(70, summary.quizAccuracy)
        assertEquals(4, summary.quizToday)
        assertEquals(2, summary.scansToday)
        assertFalse(summary.week[0].isToday)
        assertTrue(summary.week[1].isToday)
    }

    @Test
    fun recognizeToScanResult_handlesMissingTranslation() {
        val result = RecognizeData(
            wordRaw = "ثعلب",
            harakat = "ثَعْلَبٌ",
            translation = "",
            confidence = 0.876,
            scanId = null
        ).toScanResult()

        assertEquals(88, result.confidencePercent)
        assertEquals("Terjemahan belum tersedia", result.translation)
        assertFalse(result.savedToHistory)
    }
}
