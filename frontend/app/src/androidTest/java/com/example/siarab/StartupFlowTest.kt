package com.example.siarab

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class StartupFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun startupShowsSplashBeforeLogin() {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Lanjut sebagai tamu").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(8000)
        compose.mainClock.autoAdvance = true
        compose.waitUntil(timeoutMillis = 15000) {
            compose.onAllNodesWithText("Lanjut sebagai tamu").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Lanjut sebagai tamu").assertExists()
    }
}
