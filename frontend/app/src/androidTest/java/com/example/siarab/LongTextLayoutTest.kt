package com.example.siarab

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.siarab.ui.history.HistoryDetailScreen
import com.example.siarab.ui.profile.ChangePasswordScreen
import com.example.siarab.ui.profile.EditProfileScreen
import com.example.siarab.ui.statistics.StatisticsScreen
import com.example.siarab.ui.theme.SIARABTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LongTextLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun longArabicAndTranslationDoNotOverlap() {
        val arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val translation = "Dengan nama Allah yang maha penyayang, maha penyayang."
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                SIARABTheme {
                    HistoryDetailScreen(darkTheme = true, arabic = arabic, translation = translation)
                }
            }
        }
        val title = compose.onNodeWithText("Detail Kosa Kata").getUnclippedBoundsInRoot()
        val word = compose.onNodeWithText(arabic).getUnclippedBoundsInRoot()
        val meaning = compose.onAllNodes(androidx.compose.ui.test.hasText(translation))[0].getUnclippedBoundsInRoot()
        assertTrue(title.bottom <= word.top)
        assertTrue(word.bottom <= meaning.top)
    }

    @Test fun statisticsLabelsAreVisibleAtLargerFontScale() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                SIARABTheme {
                    StatisticsScreen(darkTheme = true, onBackClick = {}, onHomeClick = {}, onHistoryClick = {},
                        onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
                }
            }
        }
        compose.onNodeWithText("dipelajari").assertIsDisplayed()
        compose.onNodeWithText("dilakukan").assertIsDisplayed()
    }

    @Test fun profileFieldsHaveEnoughHeight() {
        compose.setContent {
            SIARABTheme {
                EditProfileScreen(darkTheme = true, initialName = "ScanArab Guest", initialEmail = "guest@example.com",
                    onBackClick = {}, onSaveClick = { _, _ -> }, onHomeClick = {}, onHistoryClick = {},
                    onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("ScanArab Guest").assertIsDisplayed()
        val field = compose.onNodeWithText("guest@example.com").getUnclippedBoundsInRoot()
        assertTrue(field.bottom - field.top >= 56.dp)
    }

    @Test fun passwordFieldsHaveEnoughHeight() {
        compose.setContent {
            SIARABTheme {
                ChangePasswordScreen(darkTheme = true, onBackClick = {}, onSaveClick = { _, _, _ -> },
                    onHomeClick = {}, onHistoryClick = {}, onTakePhotoClick = {}, onQuizClick = {}, onProfileClick = {})
            }
        }
        compose.onNodeWithText("Masukkan password lama").assertIsDisplayed()
        val field = compose.onNodeWithText("Masukkan password lama").getUnclippedBoundsInRoot()
        assertTrue(field.bottom - field.top >= 56.dp)
    }
}
