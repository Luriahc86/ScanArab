package com.example.siarab

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.quiz.QuizScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GuestQuizUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun guestMustAcceptNoticeBeforeContinuing() {
        var entered = 0
        compose.setContent { SIARABTheme { LoginScreen(darkTheme = true, onGuestClick = { entered++ }) } }
        compose.onNodeWithText("Hanya scan; hasil tidak disimpan.").assertDoesNotExist()
        compose.onNodeWithText("Lanjut sebagai tamu").performScrollTo().performClick()
        compose.onNodeWithText("Halo Tamu ScanArab").assertIsDisplayed()
        compose.onNodeWithText("Kembali ke login").performClick()
        compose.runOnIdle { assertEquals(0, entered) }
        compose.onNodeWithText("Lanjut sebagai tamu").performScrollTo().performClick()
        compose.onNodeWithText("Oke").performClick()
        compose.runOnIdle { assertEquals(1, entered) }
    }

    @Test fun guestQuizHasNoStatisticsOrBottomNavigation() {
        var scans = 0
        compose.setContent { SIARABTheme { QuizScreen(darkTheme = true, guestMode = true, onTakePhotoClick = { scans++ }) } }
        compose.onNodeWithText("Pilihan Ganda").assertExists()
        compose.onNodeWithText("Matching Gambar").assertExists()
        compose.onNodeWithText("Statistik Kuis").assertDoesNotExist()
        compose.onNodeWithText("Riwayat").assertDoesNotExist()
        compose.onNodeWithText("← Kembali ke scan").performClick()
        compose.runOnIdle { assertEquals(1, scans) }
    }
}
