package com.example.siarab.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import java.util.Calendar

import com.example.siarab.data.remote.UserOut
import com.example.siarab.util.formatMonthYear
import com.example.siarab.util.rememberArabicSpeaker
import com.example.siarab.viewmodel.AuthViewModel
import com.example.siarab.viewmodel.HistoryViewModel
import com.example.siarab.viewmodel.QuizViewModel
import com.example.siarab.viewmodel.ScanState
import com.example.siarab.viewmodel.ScanViewModel
import com.example.siarab.viewmodel.StatsViewModel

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
import com.example.siarab.ui.splash.SplashScreen


// =============================================================
// APP NAVIGATION
// =============================================================

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {

    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // =========================================================
    // VIEW MODEL (dipakai bersama oleh beberapa layar)
    // =========================================================

    val authViewModel: AuthViewModel = viewModel()
    val scanViewModel: ScanViewModel = viewModel()
    val historyViewModel: HistoryViewModel = viewModel()
    val statsViewModel: StatsViewModel = viewModel()
    val quizViewModel: QuizViewModel = viewModel()

    val user by authViewModel.user.collectAsState()
    val authLoading by authViewModel.isLoading.collectAsState()
    val stats by statsViewModel.stats.collectAsState()

    val speaker = rememberArabicSpeaker()

    var resetEmail by rememberSaveable {
        mutableStateOf("")
    }

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // =========================================================
    // PESAN DARI BACKEND (sukses / error) -> TOAST
    // =========================================================

    LaunchedEffect(Unit) {
        merge(
            authViewModel.messages,
            scanViewModel.messages,
            historyViewModel.messages,
            statsViewModel.messages,
            quizViewModel.messages
        ).collect { message ->
            showToast(message)
        }
    }

    // =========================================================
    // TOKEN KEDALUWARSA (401 TOKEN_INVALID) -> LOGIN
    // =========================================================

    LaunchedEffect(Unit) {
        authViewModel.sessionExpired.collect { message ->
            authViewModel.clearUser()
            statsViewModel.clear()
            showToast(message)
            navController.navigateToLogin()
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // =====================================================
        // SPLASH (animasi logo)
        // =====================================================

        composable("splash") {

            SplashScreen(
                darkTheme = darkTheme,

                onFinished = {

                    scope.launch {

                        // Sudah login sebelumnya = langsung ke Home.
                        val loggedIn = authViewModel.restoreSession()

                        navController.navigate(if (loggedIn) "home" else "login") {

                            popUpTo("splash") {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // =====================================================
        // LOGIN
        // =====================================================

        composable("login") {

            LoginScreen(
                darkTheme = darkTheme,

                isLoading = authLoading,

                onLoginClick = { email, password ->

                    authViewModel.login(email, password) {

                        navController.navigate("home") {

                            popUpTo("login") {
                                inclusive = true
                            }

                            launchSingleTop = true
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


        // =====================================================
        // REGISTER
        // =====================================================

        composable("register") {

            RegisterScreen(
                darkTheme = darkTheme,

                isLoading = authLoading,

                onBackClick = {
                    navController.popBackStack()
                },

                onRegisterClick = { name, email, password, confirmPassword ->

                    authViewModel.register(name, email, password, confirmPassword) {

                        // Setelah register berhasil,
                        // Login juga dihapus dari back stack.
                        navController.navigate("home") {

                            popUpTo("login") {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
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

                isLoading = authLoading,

                onBackClick = {
                    navController.popBackStack()
                },

                onSendResetClick = { email ->

                    authViewModel.forgotPassword(email) { sentTo ->

                        resetEmail = sentTo
                        navController.navigate("reset_email_sent")
                    }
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

                email = resetEmail,

                onBackClick = {
                    navController.popBackStack()
                },

                onResendClick = {

                    authViewModel.forgotPassword(resetEmail) {
                        showToast("Link reset dikirim ulang.")
                    }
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

            LaunchedEffect(Unit) {
                authViewModel.loadProfile()
                statsViewModel.loadStats()
            }

            HomeScreen(
                darkTheme = darkTheme,

                userName = user.displayName(),

                learnedWords = stats?.uniqueWords,

                // Backend belum punya jumlah kuis yang diselesaikan.
                quizCompleted = null,

                weeklyScans = stats?.week?.days?.map { it.scans } ?: List(7) { 0 },

                todayIndex = todayIndex(),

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

            LaunchedEffect(Unit) {
                statsViewModel.loadStats()
            }

            val week = stats?.week
            val quiz = stats?.quiz
            val month = formatMonthYear(week?.startDate)

            StatisticsScreen(
                darkTheme = darkTheme,

                periodLabel =
                    if (month.isBlank()) "Minggu ini"
                    else "Minggu ini · $month",

                vocabCount = stats?.uniqueWords,

                totalScans = stats?.totalScans,

                // Backend belum punya jumlah kuis yang diselesaikan.
                quizCompleted = null,

                // Persentase jawaban benar (quiz.accuracy).
                quizAccuracy = quiz?.accuracy?.takeIf { quiz.answered > 0 },

                weeklyScans =
                    week?.days?.map { it.label to it.scans }
                        ?: listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").map { it to 0 },

                weeklyUniqueWords = week?.uniqueWords,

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

                onBackClick = {
                    navController.popBackStack()
                },

                // Foto dari kamera maupun galeri masuk lewat sini.
                onCaptureClick = { uri ->

                    scanViewModel.setPhoto(uri)

                    navController.navigate("preview")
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
        // PREVIEW
        // =====================================================

        composable("preview") {

            val photoUri by scanViewModel.photoUri.collectAsState()

            PreviewScreen(

                photoUri = photoUri,

                onBackClick = {
                    navController.popBackStack()
                },

                onRetakeClick = {
                    navController.popBackStack()
                },

                onUsePhotoClick = {

                    scanViewModel.recognize()

                    navController.navigate("processing")
                }
            )
        }


        // =====================================================
        // PROCESSING (POST /recognize)
        // =====================================================

        composable("processing") {

            val state by scanViewModel.state.collectAsState()

            // Kembali saat masih memproses = batalkan permintaan.
            BackHandler {
                scanViewModel.cancel()
                navController.popBackStack()
            }

            LaunchedEffect(state) {

                when (val current = state) {

                    is ScanState.Success -> {

                        navController.navigate("result") {

                            popUpTo("processing") {
                                inclusive = true
                            }
                        }
                    }

                    is ScanState.Failed -> {

                        scanViewModel.consumeFailure()

                        if (current.errorCode != "TOKEN_INVALID" && current.errorCode != "AUTH_REQUIRED") {

                            showToast(current.message)

                            if (current.needsNewPhoto) {
                                // Foto ulang di layar kamera.
                                navController.popBackStack("scan", inclusive = false)
                            } else {
                                // Coba lagi dengan foto yang sama.
                                navController.popBackStack()
                            }
                        }
                    }

                    else -> Unit
                }
            }

            ProcessingScreen()
        }


        // =====================================================
        // RESULT
        // =====================================================

        composable("result") {

            val state by scanViewModel.state.collectAsState()
            val result = (state as? ScanState.Success)?.result

            val arabic = result?.harakat?.takeIf { it.isNotBlank() } ?: result?.wordRaw.orEmpty()

            ResultScreen(

                arabic = arabic,

                transliteration = result?.phoneticTransliteration.orEmpty(),

                // translation "" = terjemahan gagal di backend.
                translation =
                    result?.translation?.takeIf { it.isNotBlank() }
                        ?: "Terjemahan belum tersedia",

                confidence = result?.confidenceScore ?: 0f,

                onBackClick = {
                    navController.popBackStack()
                },

                onListenClick = {
                    speaker.speak(arabic)
                },

                onSaveClick = {

                    // /recognize sudah otomatis menyimpan ke riwayat.
                    // Fungsi bookmark menunggu keputusan tim (lihat
                    // CATATAN_UNTUK_BACKEND.md).
                    showToast(
                        if (result?.scanId != null) "Hasil scan sudah tersimpan di Riwayat."
                        else "Hasil scan tidak tersimpan ke riwayat."
                    )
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

            LaunchedEffect(Unit) {
                statsViewModel.loadQuizSummary()
            }

            val quizSummary by statsViewModel.quizSummary.collectAsState()

            QuizScreen(
                darkTheme = darkTheme,

                // 10 jawaban terakhir dari GET /quiz/summary.
                multipleChoiceScore = quizSummary?.recent?.let { it.correct to it.answered },

                // Matching belum didukung backend.
                matchingScore = null,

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
        // PILIHAN GANDA (GET /quiz/vocab -> POST /quiz/submit)
        // =====================================================

        composable("pilihan_ganda") {

            val leaveQuiz = {
                if (navController.currentDestination?.route == "pilihan_ganda") {
                    navController.popBackStack()
                }
            }

            LaunchedEffect(Unit) {
                quizViewModel.loadQuestions(onUnavailable = leaveQuiz)
            }

            val questions by quizViewModel.questions.collectAsState()
            val questionBank = questions

            if (questionBank == null) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else {

                PilihanGandaScreen(
                    darkTheme = darkTheme,

                    questionBank = questionBank,

                    onAnswerSelected = { question, answer ->
                        quizViewModel.recordAnswer(question, answer)
                    },

                    onQuizFinished = {
                        quizViewModel.submit()
                    },

                    onRetryClick = {
                        quizViewModel.loadQuestions(onUnavailable = leaveQuiz)
                    },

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
        }


        // =====================================================
        // MATCHING KATA GAMBAR
        // =====================================================
        // Masih memakai data lokal: backend belum punya gambar per kata.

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
        // HISTORY (GET /history)
        // =====================================================

        composable("history") {

            LaunchedEffect(Unit) {
                historyViewModel.refresh()
            }

            val historyItems by historyViewModel.items.collectAsState()

            HistoryScreen(
                darkTheme = darkTheme,

                historyItems = historyItems,

                onSearchChange = { query ->
                    historyViewModel.search(query)
                },

                onLoadMore = {
                    historyViewModel.loadMore()
                },

                onTakePhotoClick = {
                    navController.navigate("scan")
                },

                onHistoryItemClick = { id ->
                    navController.navigate("history_detail/$id")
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
        // HISTORY DETAIL (GET /history/{id})
        // =====================================================

        composable(
            route = "history_detail/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id") ?: 0

            LaunchedEffect(id) {
                historyViewModel.loadDetail(id)
            }

            val detail by historyViewModel.detail.collectAsState()

            HistoryDetailScreen(
                darkTheme = darkTheme,

                arabic = detail?.arabicText.orEmpty(),
                transliteration = detail?.transliteration.orEmpty(),
                translation = detail?.translation.orEmpty(),
                date = detail?.date.orEmpty(),

                onListenClick = {
                    speaker.speak(detail?.arabicText.orEmpty())
                },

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

            LaunchedEffect(Unit) {
                authViewModel.loadProfile()
                statsViewModel.loadStats()
            }

            ProfileScreen(
                darkTheme = darkTheme,

                fullName = user.displayName(),
                email = user?.email.orEmpty(),
                vocabCount = stats?.uniqueWords,

                // Backend belum punya jumlah kuis yang diselesaikan.
                quizCompleted = null,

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
                // LOGOUT (POST /auth/logout)
                // =================================================

                onLogoutClick = {

                    authViewModel.logout {
                        statsViewModel.clear()
                        navController.navigateToLogin()
                    }
                }
            )
        }


        // =====================================================
        // EDIT PROFILE (PUT /auth/profile)
        // =====================================================

        composable("edit_profile") {

            LaunchedEffect(Unit) {
                if (user == null) authViewModel.loadProfile()
            }

            EditProfileScreen(
                darkTheme = darkTheme,

                initialName = user?.fullName.orEmpty(),
                initialEmail = user?.email.orEmpty(),

                // Backend belum bisa mengubah email.
                emailEditable = false,

                isLoading = authLoading,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { name, _ ->

                    authViewModel.updateProfile(name) {
                        navController.popBackStack()
                    }
                },

                onChangePhotoClick = {
                    // Backend belum punya endpoint foto profil.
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
        // CHANGE PASSWORD (POST /auth/change-password)
        // =====================================================

        composable("change_password") {

            ChangePasswordScreen(
                darkTheme = darkTheme,

                isLoading = authLoading,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { oldPassword, newPassword, confirmPassword ->

                    authViewModel.changePassword(oldPassword, newPassword, confirmPassword) {
                        navController.popBackStack()
                    }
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


// =============================================================
// HELPER
// =============================================================

/** Ke Login dan bersihkan seluruh back stack (logout / token kedaluwarsa). */
private fun NavHostController.navigateToLogin() {

    navigate("login") {

        popUpTo(graph.id) {
            inclusive = true
        }

        launchSingleTop = true
    }
}

/** Nama yang ditampilkan: full_name, atau username kalau nama kosong. */
private fun UserOut?.displayName(): String =
    this?.fullName?.takeIf { it.isNotBlank() } ?: this?.username.orEmpty()

/** Indeks hari ini pada grafik Senin (0) .. Minggu (6). */
private fun todayIndex(): Int =
    (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
