package com.example.siarab

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.siarab.ui.profile.AboutScreen
import com.example.siarab.ui.profile.ChangePasswordScreen
import com.example.siarab.ui.profile.HelpScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileHelpTest {
    @get:Rule val compose = createComposeRule()

    @Test fun passwordButtonExplainsMissingFieldsAndSubmitsValidValues() {
        var saved = false
        compose.setContent {
            SIARABTheme {
                ChangePasswordScreen(darkTheme = true, onBackClick = {}, onSaveClick = { _, _, _ -> saved = true },
                    onHomeClick = {}, onHistoryClick = {}, onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("Simpan").performClick()
        compose.onNodeWithText("Masukkan password lama.").assertIsDisplayed()
        compose.onNodeWithText("Masukkan password lama").performTextInput("Oldpass123")
        compose.onNodeWithText("Minimal 8 karakter").performTextInput("Newpass123")
        compose.onNodeWithText("Ulangi password baru").performTextInput("Newpass123")
        compose.onNodeWithText("Simpan").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(true, saved) }
    }

    @Test fun aboutBackButtonRemainsVisibleAfterScrolling() {
        compose.setContent {
            SIARABTheme {
                AboutScreen(darkTheme = true, onBackClick = {}, onHomeClick = {}, onHistoryClick = {},
                    onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("Tentang Aplikasi").performScrollTo()
        compose.onNodeWithContentDescription("Kembali").assertIsDisplayed()
    }

    @Test fun helpNoLongerShowsContactOrBugReport() {
        compose.setContent {
            SIARABTheme {
                HelpScreen(darkTheme = true, onBackClick = {}, onHomeClick = {}, onHistoryClick = {},
                    onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("Bagaimana cara melaporkan bug?").assertDoesNotExist()
        compose.onNodeWithText("Hubungi").assertDoesNotExist()
    }
}
