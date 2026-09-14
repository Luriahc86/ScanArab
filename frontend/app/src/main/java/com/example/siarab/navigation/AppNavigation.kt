package com.example.siarab.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.siarab.ui.auth.ForgotPasswordScreen
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.auth.RegisterScreen
import com.example.siarab.ui.auth.ResetEmailSentScreen
import com.example.siarab.ui.home.HomeScreen
import com.example.siarab.ui.scan.PreviewScreen
import com.example.siarab.ui.scan.ProcessingScreen
import com.example.siarab.ui.scan.ResultScreen
import com.example.siarab.ui.scan.ScanScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    var capturedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // =========================
        // LOGIN
        // =========================
        composable("login") {
            LoginScreen(
                onLoginClick = {
                    navController.navigate("home") {
                        popUpTo("login") {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate("register")
                },
                onForgotPasswordClick = {
                    navController.navigate("forgot_password")
                }
            )
        }

        // =========================
        // REGISTER
        // =========================
        composable("register") {
            RegisterScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onRegisterClick = {
                    // Nanti proses register
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // =========================
        // FORGOT PASSWORD
        // =========================
        composable("forgot_password") {
            ForgotPasswordScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSendResetClick = {
                    navController.navigate("reset_email_sent")
                },
                onLoginClick = {
                    navController.popBackStack("login", inclusive = false)
                }
            )
        }

        // =========================
        // RESET EMAIL SENT
        // =========================
        composable("reset_email_sent") {
            ResetEmailSentScreen(
                email = "email@example.com",
                onBackClick = {
                    navController.popBackStack()
                },
                onResendClick = {
                    // Nanti proses kirim ulang email
                },
                onLoginClick = {
                    navController.popBackStack("login", inclusive = false)
                }
            )
        }

        composable("home") {
            HomeScreen(
                onScanClick = {
                    navController.navigate("scan")
                },
                onHistoryClick = {
                    // nanti
                },
                onQuizClick = {
                    // nanti
                },
                onStatisticsClick = {
                    // nanti
                },
                onProfileClick = {
                    // nanti
                }
            )
        }

        composable("scan") {
            ScanScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCaptureClick = { uri ->
                    capturedPhotoUri = uri
                    navController.navigate("preview")
                },
                onGalleryClick = {
                    // sementara
                },
                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                },
                onHistoryClick = {
                    // sementara
                },
                onQuizClick = {
                    // sementara
                },
                onProfileClick = {
                    // sementara
                }
            )
        }

        composable("preview") {
            PreviewScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onRetakeClick = {
                    navController.popBackStack()
                },
                onUsePhotoClick = {
                    navController.navigate("processing")
                }
            )
        }

        composable("processing") {
            ProcessingScreen()

            // Untuk sementara tombol/otomatis ke result belum dibuat.
            // Nanti kita atur state processing.
        }

        composable("result") {
            ResultScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onListenClick = {
                    // nanti TTS
                },
                onSaveClick = {
                    // nanti simpan
                },
                onScanAgainClick = {
                    navController.navigate("scan")
                }
            )
        }
    }
}