package com.example.siarab

import android.os.Bundle
import android.os.Build
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.siarab.navigation.AppNavigation
import com.example.siarab.ui.theme.SIARABTheme
import com.example.siarab.ui.theme.ScanArabTheme

private val MaxContentWidth = 640.dp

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

        // Edge-to-edge; root mengonsumsi inset tepat sekali.
        WindowCompat.setDecorFitsSystemWindows(
            window,
            false
        )

        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) window.navigationBarDividerColor = Color.TRANSPARENT

        setContent {

            // =================================================
            // GLOBAL THEME STATE
            // =================================================

            val systemDark = isSystemInDarkTheme()
            val preferences = getSharedPreferences("scanarab_preferences", MODE_PRIVATE)
            var darkTheme by rememberSaveable {
                mutableStateOf(preferences.getBoolean("dark_theme", systemDark))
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

                // Latar root mengikuti tema agar area di balik
                // status bar / navigation bar ikut berganti warna.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ScanArabTheme.colors.surface)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding(),
                    contentAlignment = Alignment.TopCenter
                ) {

                    // Di tablet / landscape konten dibatasi lebarnya
                    // supaya kartu dan teks tidak melebar berlebihan.
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = MaxContentWidth)
                    ) {

                        AppNavigation(
                            darkTheme = darkTheme,

                            onDarkThemeChange = { isDark ->
                                darkTheme = isDark
                                preferences.edit().putBoolean("dark_theme", isDark).apply()
                            }
                        )
                    }
                }
            }
        }
    }
}
