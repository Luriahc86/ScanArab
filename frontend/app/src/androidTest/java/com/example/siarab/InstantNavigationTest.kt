package com.example.siarab

import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.siarab.navigation.InstantNavHost
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test

class InstantNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun navigationShowsNewPageImmediatelyThenLoadsContent() {
        val data = CompletableDeferred<String>()
        lateinit var nav: NavHostController
        compose.setContent {
            nav = rememberNavController()
            InstantNavHost(nav, "first") {
                composable("first") { Text("Halaman pertama") }
                composable("second") {
                    var content by remember { mutableStateOf<String?>(null) }
                    LaunchedEffect(Unit) { content = data.await() }
                    Text(content ?: "Memuat halaman...")
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { nav.navigate("second") }
        compose.mainClock.advanceTimeBy(64)
        compose.onNodeWithText("Halaman pertama").assertDoesNotExist()
        compose.onNodeWithText("Memuat halaman...").assertIsDisplayed()
        compose.runOnIdle { data.complete("Isi halaman kedua") }
        compose.mainClock.advanceTimeBy(64)
        compose.onNodeWithText("Isi halaman kedua").assertIsDisplayed()
        compose.runOnIdle { nav.popBackStack() }
        compose.mainClock.advanceTimeBy(64)
        compose.onNodeWithText("Halaman pertama").assertIsDisplayed()
        compose.onNodeWithText("Isi halaman kedua").assertDoesNotExist()
    }
}
