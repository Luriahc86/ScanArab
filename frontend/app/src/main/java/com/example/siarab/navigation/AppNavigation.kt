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
import com.example.siarab.ui.history.HistoryScreen
import com.example.siarab.ui.history.HistoryDetailScreen
import com.example.siarab.ui.quiz.QuizScreen
import com.example.siarab.ui.profile.ProfileScreen
import com.example.siarab.ui.statistics.StatisticsScreen
import com.example.siarab.ui.profile.EditProfileScreen
import com.example.siarab.ui.profile.ChangePasswordScreen
import com.example.siarab.ui.profile.AboutScreen
import com.example.siarab.ui.profile.HelpScreen
import com.example.siarab.ui.quiz.PilihanGandaScreen
import com.example.siarab.ui.quiz.MatchingKataGambarScreen

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {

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

        composable("statistics") {
            StatisticsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("statistics") {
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

        composable("quiz") {
            QuizScreen(
                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("quiz") {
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
                    // Sudah di halaman Quiz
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

        composable("history") {
            HistoryScreen(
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
                    // sudah di halaman history
                },
                onQuizClick = {
                    navController.navigate("quiz")
                },
                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }

        composable("history_detail") {
            HistoryDetailScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onTakePhotoClick = {
                    navController.navigate("scan")
                },
                onHomeClick = {
                    navController.navigate("home")
                },
                onHistoryClick = {
                    navController.popBackStack()
                },
                onQuizClick = {
                    navController.navigate("quiz")
                },
                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("profile") {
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
                    // Sudah di halaman Profil
                },

                onStatisticsClick = {
                    navController.navigate("statistics")
                },

                onEditProfileClick = {
                    navController.navigate("edit_profile")
                },

                onChangePasswordClick = {
                    navController.navigate("change_password")
                },

                onAboutClick = {
                    navController.navigate("about")
                },

                onHelpClick = {
                    navController.navigate("help")
                },

                onLogoutClick = {
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                }
            )
        }

        composable("edit_profile") {
            EditProfileScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { name, email ->
                    // Nanti di sini kita sambungkan ke backend
                    // untuk menyimpan nama dan email.
                    navController.popBackStack()
                },

                onChangePhotoClick = {
                    // Nanti kita sambungkan ke gallery/camera
                },

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("edit_profile") {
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

        composable("change_password") {
            ChangePasswordScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { oldPassword, newPassword, confirmPassword ->
                    // Nanti kita sambungkan ke backend.
                    // Untuk sekarang kembali ke halaman Profil.
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("change_password") {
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
        composable("about") {
            AboutScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("about") {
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
        composable("help") {
            HelpScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigate("home") {
                        popUpTo("help") {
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
                },

                onContactClick = {
                    // Nanti sambungkan ke support
                }
            )
        }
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
        composable("matching_kata_gambar") {

            MatchingKataGambarScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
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
    }
}