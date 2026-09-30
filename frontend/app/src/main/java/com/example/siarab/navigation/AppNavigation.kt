package com.example.siarab.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

import com.example.siarab.ui.auth.ForgotPasswordScreen
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.auth.RegisterScreen
import com.example.siarab.ui.auth.ResetEmailSentScreen

import com.example.siarab.ui.home.HomeScreen

import com.example.siarab.ui.scan.PreviewScreen
import com.example.siarab.ui.scan.ProcessingScreen
import com.example.siarab.ui.scan.ResultScreen
import com.example.siarab.ui.scan.ScanScreen

import com.example.siarab.ui.history.HistoryScreen
import com.example.siarab.ui.history.HistoryDetailScreen

import com.example.siarab.ui.quiz.QuizScreen
import com.example.siarab.ui.quiz.PilihanGandaScreen
import com.example.siarab.ui.quiz.MatchingKataGambarScreen

import com.example.siarab.ui.profile.ProfileScreen
import com.example.siarab.ui.profile.EditProfileScreen
import com.example.siarab.ui.profile.ChangePasswordScreen
import com.example.siarab.ui.profile.AboutScreen
import com.example.siarab.ui.profile.HelpScreen

import com.example.siarab.ui.statistics.StatisticsScreen


// =============================================================
// APP NAVIGATION
// =============================================================

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {

    val navController = rememberNavController()

    var capturedPhotoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // =====================================================
        // LOGIN
        // =====================================================

        composable("login") {

            LoginScreen(
                darkTheme = darkTheme,

                onLoginClick = {

                    navController.navigate("home") {

                        popUpTo("login") {
                            inclusive = true
                        }

                        launchSingleTop = true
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


        // =====================================================
        // REGISTER
        // =====================================================

        composable("register") {

            RegisterScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onRegisterClick = {

                    // Setelah register berhasil,
                    // Login juga dihapus dari back stack.
                    navController.navigate("home") {

                        popUpTo("login") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onLoginClick = {

                    navController.navigate("login") {

                        popUpTo("register") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =====================================================
        // FORGOT PASSWORD
        // =====================================================

        composable("forgot_password") {

            ForgotPasswordScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onSendResetClick = {

                    navController.navigate("reset_email_sent")
                },

                onLoginClick = {

                    navController.navigate("login") {

                        popUpTo("forgot_password") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =====================================================
        // RESET EMAIL SENT
        // =====================================================

        composable("reset_email_sent") {

            ResetEmailSentScreen(
                darkTheme = darkTheme,

                email = "email@example.com",

                onBackClick = {
                    navController.popBackStack()
                },

                onResendClick = {
                    // Nanti sambungkan ke API resend reset password.
                },

                onLoginClick = {

                    navController.navigate("login") {

                        popUpTo("reset_email_sent") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =====================================================
        // HOME
        // =====================================================

        composable("home") {

            HomeScreen(
                darkTheme = darkTheme,

                onScanClick = {
                    navController.navigate("scan")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onStatisticsClick = {
                    navController.navigate("statistics")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // STATISTICS
        // =====================================================

        composable("statistics") {

            StatisticsScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // SCAN
        // =====================================================

        composable("scan") {

            ScanScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onCaptureClick = { uri ->

                    capturedPhotoUri = uri

                    navController.navigate("preview")
                },

                onGalleryPick = { uri ->

                    capturedPhotoUri = uri

                    navController.navigate("preview")
                }
            )
        }


        // =====================================================
        // PREVIEW
        // =====================================================

        composable("preview") {

            PreviewScreen(
                darkTheme = darkTheme,

                photoUri = capturedPhotoUri,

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


        // =====================================================
        // PROCESSING
        // =====================================================

        composable("processing") {

            // SEMENTARA: simulasi proses 2 detik lalu pindah ke Result.
            // Nanti bagian delay ini diganti dengan pemanggilan API
            // /recognize, dan hasilnya dikirim ke ResultScreen.
            LaunchedEffect(Unit) {
                delay(2000)

                navController.navigate("result") {
                    popUpTo("processing") {
                        inclusive = true
                    }
                }
            }

            ProcessingScreen(
                darkTheme = darkTheme,

                onCancelClick = {
                    navController.popBackStack()
                }
            )
        }


        // =====================================================
        // RESULT
        // =====================================================

        composable("result") {

            ResultScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onListenClick = {
                    // Nanti sambungkan TTS.
                },

                onSaveClick = {
                    // Nanti sambungkan penyimpanan history.
                },

                onScanAgainClick = {

                    navController.navigate("scan") {

                        popUpTo("scan") {
                            inclusive = true
                        }
                    }
                },

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // QUIZ
        // =====================================================

        composable("quiz") {

            QuizScreen(
                darkTheme = darkTheme,

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    // Sudah di halaman Quiz.
                },

                onProfileClick = {
                    navController.navigate("profile")
                },

                onMultipleChoiceClick = {
                    navController.navigate("pilihan_ganda")
                },

                onMatchingClick = {
                    navController.navigate("matching_kata_gambar")
                }
            )
        }


        // =====================================================
        // PILIHAN GANDA
        // =====================================================

        composable("pilihan_ganda") {

            PilihanGandaScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {

                    navController.navigate("home") {

                        popUpTo("pilihan_ganda") {
                            inclusive = true
                        }
                    }
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // MATCHING KATA GAMBAR
        // =====================================================

        composable("matching_kata_gambar") {

            MatchingKataGambarScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {

                    navController.navigate("home") {

                        popUpTo("matching_kata_gambar") {
                            inclusive = true
                        }
                    }
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {

                    navController.popBackStack()
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // HISTORY
        // =====================================================

        composable("history") {

            HistoryScreen(
                darkTheme = darkTheme,

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onHistoryItemClick = {
                    navController.navigate("history_detail")
                },

                onHomeClick = {

                    navController.navigate("home") {

                        popUpTo("history") {
                            inclusive = true
                        }
                    }
                },

                onHistoryClick = {
                    // Sudah di halaman History.
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // HISTORY DETAIL
        // =====================================================

        composable("history_detail") {

            HistoryDetailScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // PROFILE
        // =====================================================

        composable("profile") {

            ProfileScreen(
                darkTheme = darkTheme,

                onDarkThemeChange = { isDark ->
                    onDarkThemeChange(isDark)
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    // Sudah di Profile.
                },

                onEditProfileClick = {
                    navController.navigate("edit_profile")
                },

                onChangePasswordClick = {
                    navController.navigate("change_password")
                },

                onStatisticsClick = {
                    navController.navigate("statistics")
                },

                onAboutClick = {
                    navController.navigate("about")
                },

                onHelpClick = {
                    navController.navigate("help")
                },

                // =================================================
                // LOGOUT
                // =================================================

                onLogoutClick = {

                    navController.navigate("login") {

                        popUpTo(
                            navController.graph.startDestinationId
                        ) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }


        // =====================================================
        // EDIT PROFILE
        // =====================================================

        composable("edit_profile") {

            EditProfileScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { _, _ ->

                    navController.popBackStack()
                },

                onChangePhotoClick = {
                    // Nanti sambungkan ke Image Picker.
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // CHANGE PASSWORD
        // =====================================================

        composable("change_password") {

            ChangePasswordScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { _, _, _ ->

                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // ABOUT
        // =====================================================

        composable("about") {

            AboutScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }


        // =====================================================
        // HELP
        // =====================================================

        composable("help") {

            HelpScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home")
                },

                onHistoryClick = {
                    navController.navigate("history")
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onQuizClick = {
                    navController.navigate("quiz")
                },

                onProfileClick = {
                    navController.navigate("profile")
                },

                onContactClick = {
                    // Nanti sambungkan ke email/support.
                }
            )
        }
    }
}