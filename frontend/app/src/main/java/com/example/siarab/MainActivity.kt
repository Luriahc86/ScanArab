package com.example.siarab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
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

            // Pilihan mode gelap disimpan supaya tidak kembali
            // ke mode terang setiap aplikasi dibuka ulang.
            val preferences = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
            )

            var darkTheme by rememberSaveable {
                mutableStateOf(
                    preferences.getBoolean(KEY_DARK_THEME, false)
                )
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

                // Background diberi warna tema supaya area
                // status bar ikut gelap saat mode gelap aktif.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                ) {

                    AppNavigation(
                        darkTheme = darkTheme,

                        onDarkThemeChange = { isDark ->
                            darkTheme = isDark

                            preferences.edit()
                                .putBoolean(KEY_DARK_THEME, isDark)
                                .apply()
                        }
                    )
                }
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "siarab_prefs"
        const val KEY_DARK_THEME = "dark_theme"
    }
}