package com.example.siarab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.siarab.ui.profile.HelpScreen
import com.example.siarab.ui.splash.SplashScreen
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Rule
import org.junit.Test

class SplashFaqTest {
    @get:Rule val compose = createComposeRule()

    @Test fun splashFinishesAndDisplaysNextScreen() {
        compose.setContent {
            var done by remember { mutableStateOf(false) }
            SIARABTheme {
                if (done) Text("Halaman berikutnya") else SplashScreen(false) { done = true }
            }
        }
        compose.waitUntil(timeoutMillis = 15000) {
            compose.onAllNodesWithText("Halaman berikutnya").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Halaman berikutnya").assertIsDisplayed()
    }

    @Test fun revisedAnswersAreShownAndPhotoQuestionIsRemoved() {
        compose.setContent {
            SIARABTheme {
                HelpScreen(darkTheme = true, onBackClick = {}, onHomeClick = {}, onHistoryClick = {},
                    onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("Bagaimana cara mengubah foto profil?").assertDoesNotExist()
        compose.onNodeWithText("Apakah bisa digunakan tanpa internet?").performClick()
        compose.onNodeWithText("Fitur yang memerlukan server, seperti scan dan terjemahan, membutuhkan koneksi internet. Pastikan perangkat terhubung.").assertIsDisplayed()
    }

    @Test fun loginProvidesGuestEntry() {
        var clicked = false
        compose.setContent {
            SIARABTheme { LoginScreen(darkTheme = false, onGuestClick = { clicked = true }) }
        }
        compose.onNodeWithText("Lanjut sebagai tamu").performScrollTo().performClick()
        compose.onNodeWithText("Oke").performClick()
        compose.runOnIdle { org.junit.Assert.assertTrue(clicked) }
    }
}
