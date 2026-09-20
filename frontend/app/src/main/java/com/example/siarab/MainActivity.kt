package com.example.siarab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.siarab.navigation.AppNavigation
import com.example.siarab.ui.theme.SIARABTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // =====================================================
        // ANDROID SPLASH SCREEN
        // =====================================================

        installSplashScreen()

        super.onCreate(savedInstanceState)

        // =====================================================
        // SYSTEM BARS
        // =====================================================

        // System bar tetap dikelola Android.
        WindowCompat.setDecorFitsSystemWindows(
            window,
            true
        )

        setContent {

            // =================================================
            // GLOBAL THEME STATE
            // =================================================

            var darkTheme by rememberSaveable {
                mutableStateOf(false)
            }

            // =================================================
            // THEME
            // =================================================

            SIARABTheme(
                darkTheme = darkTheme
            ) {

                // =================================================
                // SYSTEM BAR APPEARANCE
                // =================================================

                LaunchedEffect(darkTheme) {

                    WindowInsetsControllerCompat(
                        window,
                        window.decorView
                    ).apply {

                        // Light mode:
                        // icon system bar = dark
                        //
                        // Dark mode:
                        // icon system bar = light

                        isAppearanceLightStatusBars = !darkTheme

                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }

                // =================================================
                // APP CONTENT
                // =================================================

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {

                    AppNavigation(
                        darkTheme = darkTheme,

                        onDarkThemeChange = { isDark ->
                            darkTheme = isDark
                        }
                    )
                }
            }
        }
    }
}