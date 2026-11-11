package com.example.siarab

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.siarab.ui.quiz.QuizScreen
import com.example.siarab.ui.history.HistoryScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class QuizHeaderLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun headerRemainsReadableWithLargerText() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.4f)) {
                SIARABTheme(darkTheme = true) { QuizScreen(darkTheme = true) }
            }
        }
        val title = compose.onNodeWithText("Quiz Kosa Kata").getUnclippedBoundsInRoot()
        val subtitle = compose.onNodeWithText("Pilih jenis latihan untuk memulai").getUnclippedBoundsInRoot()
        val content = compose.onAllNodesWithText("Pilihan Ganda")[0].getUnclippedBoundsInRoot()
        assertTrue(title.bottom <= subtitle.top)
        assertTrue(subtitle.bottom < content.top)
        assertTrue(title.left >= 0.dp && subtitle.left >= 0.dp)
    }

    @Test fun quizHeaderMatchesHistorySpacing() {
        val history = mutableStateOf(true)
        compose.setContent {
            SIARABTheme(darkTheme = true) {
                if (history.value) HistoryScreen(darkTheme = true, onTakePhotoClick = {},
                    onHistoryItemClick = {}, onHomeClick = {}, onHistoryClick = {}, onQuizClick = {}, onProfileClick = {})
                else QuizScreen(darkTheme = true)
            }
        }
        val historyTitle = compose.onNodeWithText("Riwayat Pembelajaran").getUnclippedBoundsInRoot()
        val historySubtitle = compose.onNodeWithText("Lihat kembali hasil pembelajaranmu").getUnclippedBoundsInRoot()
        compose.runOnIdle { history.value = false }
        val quizTitle = compose.onNodeWithText("Quiz Kosa Kata").getUnclippedBoundsInRoot()
        val quizSubtitle = compose.onNodeWithText("Pilih jenis latihan untuk memulai").getUnclippedBoundsInRoot()
        assertEquals(historyTitle.left, quizTitle.left)
        assertEquals(historyTitle.top, quizTitle.top)
        assertEquals(historySubtitle.top, quizSubtitle.top)
        assertEquals(historySubtitle.left, quizSubtitle.left)
    }
}
