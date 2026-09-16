package com.example.siarab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.siarab.navigation.AppNavigation
import com.example.siarab.ui.theme.SIARABTheme
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)

        // System bar tetap milik Android
        WindowCompat.setDecorFitsSystemWindows(window, true)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        setContent {

            var darkTheme by rememberSaveable {
                mutableStateOf(false)
            }

            SIARABTheme(
                darkTheme = darkTheme
            ) {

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