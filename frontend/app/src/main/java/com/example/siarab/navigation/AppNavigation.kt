package com.example.siarab.navigation

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.siarab.data.ApiResult
import com.example.siarab.data.QuizAnswerBody
import com.example.siarab.data.ServiceLocator
import com.example.siarab.data.StoredUser
import com.example.siarab.data.loadImageForUpload
import com.example.siarab.data.map
import com.example.siarab.data.saveScanThumbnail
import com.example.siarab.data.scanThumbnailUri

import com.example.siarab.ui.auth.ForgotPasswordScreen
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.auth.RegisterScreen
import com.example.siarab.ui.auth.ResetEmailSentScreen

import com.example.siarab.ui.components.rememberArabicSpeaker

import com.example.siarab.ui.home.HomeScreen

import com.example.siarab.ui.model.LearningSummary
import com.example.siarab.ui.model.ScanResult
import com.example.siarab.ui.model.toHistoryItem
import com.example.siarab.ui.model.toPilihanGanda
import com.example.siarab.ui.model.toScanResult
import com.example.siarab.ui.model.toSummary
import com.example.siarab.ui.model.todayIso

import com.example.siarab.ui.scan.PreviewScreen
import com.example.siarab.ui.scan.ProcessingScreen
import com.example.siarab.ui.scan.ResultScreen
import com.example.siarab.ui.scan.ScanScreen

import com.example.siarab.ui.history.HistoryItem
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
// NAVIGATION HELPERS
// =============================================================

// Menu bottom bar: tumpukan layar selalu Home -> menu yang dipilih,
// sehingga berpindah menu berkali-kali tidak menumpuk back stack.
private fun NavController.navigateTab(route: String) {
    navigate(route) {
        popUpTo("home")
        launchSingleTop = true
    }
}

// Kembali ke kamera dari Preview/Processing/Result. Kalau Scan tidak ada
// di back stack (misal setelah proses dimatikan sistem), buka Scan baru.
private fun NavController.backToScan() {
    if (!popBackStack("scan", inclusive = false)) {
        navigateTab("scan")
    }
}

// Masuk ke layar awal baru dan buang semua layar sebelumnya
// (dipakai setelah login, logout, dan saat sesi berakhir).
private fun NavController.navigateClearingStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) {
            inclusive = true
        }
        launchSingleTop = true
    }
}


// =============================================================
// MODE DEV: LEWATI LOGIN
// =============================================================
// TODO: kembalikan ke false sebelum rilis. Saat true, aplikasi
// langsung masuk Home tanpa login dan tidak dilempar balik ke
// Login saat server menolak token (fitur yang butuh backend
// akan menampilkan error-nya saja).
private const val DEV_SKIP_LOGIN = true

private val DEV_GUEST_USER = StoredUser(
    id = 0,
    email = "guest@dev.local",
    username = "guest",
    fullName = "Guest (Dev)"
)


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
    val repository = remember { ServiceLocator.repository }

    // Scope milik seluruh aplikasi: dipakai untuk pekerjaan yang harus
    // tetap selesai walau layarnya sudah ditutup (submit kuis, logout).
    val appScope = rememberCoroutineScope()

    val speaker = rememberArabicSpeaker()

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // =========================================================
    // STATE BERSAMA
    // =========================================================

    var currentUser by remember {
        mutableStateOf(repository.currentUser)
    }

    var capturedPhotoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var scanResult by remember {
        mutableStateOf<ScanResult?>(null)
    }

    // Item riwayat yang sedang dibuka di layar detail.
    var selectedHistory by remember {
        mutableStateOf<HistoryItem?>(null)
    }

    var resetEmail by remember {
        mutableStateOf("")
    }

    // Ringkasan belajar untuk Home, Statistik, Profil, dan Quiz.
    var summary by remember {
        mutableStateOf(LearningSummary.Empty)
    }

    var recentQuizCorrect by remember {
        mutableIntStateOf(0)
    }

    var recentQuizAnswered by remember {
        mutableIntStateOf(0)
    }

    var summaryLoading by remember {
        mutableStateOf(false)
    }

    var summaryError by remember {
        mutableStateOf<String?>(null)
    }

    suspend fun loadSummary() {
        summaryLoading = true
        summaryError = null

        val quiz = repository.quizSummary()
        val quizData = (quiz as? ApiResult.Success)?.data
        if (quizData != null) {
            recentQuizCorrect = quizData.recent.correct
            recentQuizAnswered = quizData.recent.answered
        }

        when (val stats = repository.stats()) {
            is ApiResult.Success -> summary = stats.data.toSummary(quizData, todayIso())
            is ApiResult.Failure -> summaryError = stats.message
        }

        summaryLoading = false
    }

    // Token ditolak server (kedaluwarsa / password diganti di HP lain).
    LaunchedEffect(Unit) {
        repository.sessionExpired.collect {
            if (DEV_SKIP_LOGIN) {
                toast("[DEV] Server menolak token, login dilewati.")
                return@collect
            }
            currentUser = null
            toast("Sesi login sudah berakhir. Silakan login kembali.")
            navController.navigateClearingStack("login")
        }
    }

    // Pilih foto dari galeri; alurnya sama dengan foto dari kamera.
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            capturedPhotoUri = uri
            navController.navigate("preview")
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // =====================================================
        // SPLASH (animasi logo + cek login tersimpan)
        // =====================================================

        composable("splash") {

            SplashScreen(
                darkTheme = darkTheme,

                onFinished = {
                    if (DEV_SKIP_LOGIN && !repository.isLoggedIn) {
                        currentUser = DEV_GUEST_USER
                        navController.navigateClearingStack("home")
                    } else if (repository.isLoggedIn) {
                        navController.navigateClearingStack("home")

                        // Perbarui profil di belakang layar. Kalau token sudah
                        // tidak berlaku, sessionExpired mengarahkan ke Login.
                        appScope.launch {
                            val result = repository.refreshProfile()
                            if (result is ApiResult.Success) {
                                currentUser = result.data
                            }
                        }
                    } else {
                        navController.navigateClearingStack("login")
                    }
                }
            )
        }

        // =====================================================
        // LOGIN
        // =====================================================

        composable("login") {

            val scope = rememberCoroutineScope()

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            LoginScreen(
                darkTheme = darkTheme,
                isLoading = isLoading,
                errorMessage = error,

                onLoginClick = { identifier, password ->
                    scope.launch {
                        isLoading = true
                        error = null

                        when (val result = repository.login(identifier, password)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                navController.navigateClearingStack("home")
                            }

                            is ApiResult.Failure -> error = result.message
                        }

                        isLoading = false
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

            val scope = rememberCoroutineScope()

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            RegisterScreen(
                darkTheme = darkTheme,
                isLoading = isLoading,
                errorMessage = error,

                onBackClick = {
                    navController.popBackStack()
                },

                onRegisterClick = { name, email, password ->
                    scope.launch {
                        isLoading = true
                        error = null

                        when (val result = repository.register(name, email, password)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                navController.navigateClearingStack("home")
                            }

                            is ApiResult.Failure -> error = result.message
                        }

                        isLoading = false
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

            val scope = rememberCoroutineScope()

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            ForgotPasswordScreen(
                darkTheme = darkTheme,
                isLoading = isLoading,
                errorMessage = error,

                onBackClick = {
                    navController.popBackStack()
                },

                onSendResetClick = { email ->
                    scope.launch {
                        isLoading = true
                        error = null

                        when (val result = repository.forgotPassword(email)) {
                            is ApiResult.Success -> {
                                resetEmail = email
                                navController.navigate("reset_email_sent")
                            }

                            is ApiResult.Failure -> error = result.message
                        }

                        isLoading = false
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

            val scope = rememberCoroutineScope()

            ResetEmailSentScreen(
                darkTheme = darkTheme,

                email = resetEmail,

                onBackClick = {
                    navController.popBackStack()
                },

                onResendClick = {
                    scope.launch {
                        when (val result = repository.forgotPassword(resetEmail)) {
                            is ApiResult.Success -> toast("Instruksi reset dikirim ulang.")
                            is ApiResult.Failure -> toast(result.message)
                        }
                    }
                },

                onLoginClick = {
                    navController.navigateClearingStack("login")
                }
            )
        }


        // =====================================================
        // HOME
        // =====================================================

        composable("home") {

            LaunchedEffect(Unit) {
                loadSummary()
            }

            HomeScreen(
                darkTheme = darkTheme,
                userName = currentUser?.displayName.orEmpty(),
                summary = summary,

                onScanClick = {
                    navController.navigateTab("scan")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onStatisticsClick = {
                    navController.navigate("statistics")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // STATISTICS
        // =====================================================

        composable("statistics") {

            LaunchedEffect(Unit) {
                loadSummary()
            }

            StatisticsScreen(
                darkTheme = darkTheme,
                summary = summary,
                // Data lama tetap tampil saat memuat ulang; loading penuh hanya
                // kalau belum pernah ada data sama sekali.
                isLoading = summaryLoading && summary == LearningSummary.Empty,
                errorMessage = summaryError,
                onRetry = {
                    appScope.launch { loadSummary() }
                },

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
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

                onCaptureClick = { uri ->

                    capturedPhotoUri = uri

                    navController.navigate("preview")
                },

                onGalleryClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // PREVIEW
        // =====================================================

        composable("preview") {

            PreviewScreen(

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
        // PROCESSING (POST /recognize)
        // =====================================================

        composable("processing") {

            var attempt by remember { mutableIntStateOf(0) }
            var error by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(attempt) {
                error = null

                val uri = capturedPhotoUri
                if (uri == null) {
                    error = "Foto tidak ditemukan. Silakan ambil foto lagi."
                    return@LaunchedEffect
                }

                val imageBytes = withContext(Dispatchers.IO) {
                    loadImageForUpload(context, uri)
                }
                if (imageBytes == null) {
                    error = "Foto tidak bisa dibaca. Silakan ambil foto lagi."
                    return@LaunchedEffect
                }

                when (val result = repository.recognize(imageBytes)) {
                    is ApiResult.Success -> {
                        scanResult = result.data.toScanResult()

                        result.data.scanId?.let { scanId ->
                            withContext(Dispatchers.IO) {
                                saveScanThumbnail(context, scanId, uri)
                            }
                        }

                        // Processing dibuang dari back stack supaya tombol kembali
                        // di Result tidak membuka layar loading lagi.
                        navController.navigate("result") {
                            popUpTo("processing") {
                                inclusive = true
                            }
                        }
                    }

                    is ApiResult.Failure -> error = result.message
                }
            }

            ProcessingScreen(
                errorMessage = error,

                onRetryClick = {
                    attempt++
                },

                onRetakeClick = {
                    navController.backToScan()
                }
            )
        }


        // =====================================================
        // RESULT
        // =====================================================

        composable("result") {

            val result = scanResult

            ResultScreen(
                arabic = result?.arabic.orEmpty(),
                transliteration = result?.transliteration.orEmpty(),
                translation = result?.translation.orEmpty(),
                confidencePercent = result?.confidencePercent ?: 0,
                savedToHistory = result?.savedToHistory ?: false,

                onBackClick = {
                    navController.backToScan()
                },

                onListenClick = {
                    speaker.speak(result?.arabic.orEmpty())
                },

                onSaveClick = {
                    navController.navigateTab("history")
                },

                onScanAgainClick = {
                    navController.backToScan()
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // QUIZ
        // =====================================================

        composable("quiz") {

            LaunchedEffect(Unit) {
                loadSummary()
            }

            QuizScreen(
                darkTheme = darkTheme,
                recentCorrect = recentQuizCorrect,
                recentAnswered = recentQuizAnswered,

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    // Sudah di halaman Quiz.
                },

                onProfileClick = {
                    navController.navigateTab("profile")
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
        // PILIHAN GANDA (GET /quiz/vocab + POST /quiz/submit)
        // =====================================================

        composable("pilihan_ganda") {

            PilihanGandaScreen(
                darkTheme = darkTheme,

                loadQuestions = {
                    repository.quizQuestions(limit = 10)
                        .map { questions -> questions.map { it.toPilihanGanda() } }
                },

                onQuizFinished = { answers ->
                    val body = answers.mapNotNull { (question, selected) ->
                        question.wordId?.let { wordId ->
                            QuizAnswerBody(wordId, question.questionType, selected)
                        }
                    }

                    if (body.isNotEmpty()) {
                        appScope.launch {
                            val result = repository.submitQuiz(body)
                            if (result is ApiResult.Failure) {
                                toast("Hasil kuis gagal disimpan: ${result.message}")
                            }
                        }
                    }
                },

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // MATCHING KATA GAMBAR
        // =====================================================
        // Masih memakai bank soal lokal: kamus backend belum punya gambar per kata.

        composable("matching_kata_gambar") {

            MatchingKataGambarScreen(
                darkTheme = darkTheme,

                onBackClick = {
                    navController.popBackStack()
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // HISTORY (GET /history)
        // =====================================================

        composable("history") {

            var attempt by remember { mutableIntStateOf(0) }
            var items by remember { mutableStateOf<List<HistoryItem>>(emptyList()) }
            var isLoading by remember { mutableStateOf(true) }
            var error by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(attempt) {
                isLoading = true
                error = null

                when (val result = repository.history(page = 1, limit = 100)) {
                    is ApiResult.Success -> {
                        items = withContext(Dispatchers.IO) {
                            result.data.items.map { dto ->
                                dto.toHistoryItem(scanThumbnailUri(context, dto.id))
                            }
                        }
                    }

                    is ApiResult.Failure -> error = result.message
                }

                isLoading = false
            }

            HistoryScreen(
                darkTheme = darkTheme,
                items = items,
                isLoading = isLoading,
                errorMessage = error,

                onRetry = {
                    attempt++
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onHistoryItemClick = { item ->

                    selectedHistory = item

                    navController.navigate("history_detail")
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    // Sudah di halaman History.
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                },

                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // =====================================================
        // HISTORY DETAIL
        // =====================================================

        composable("history_detail") {

            val item = selectedHistory

            HistoryDetailScreen(
                darkTheme = darkTheme,

                arabic = item?.arabicText ?: "",
                transliteration = item?.transliteration ?: "",
                translation = item?.translation ?: "",
                date = item?.date ?: "",

                onBackClick = {
                    navController.popBackStack()
                },

                onListenClick = {
                    speaker.speak(item?.arabicText.orEmpty())
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // PROFILE
        // =====================================================

        composable("profile") {

            var isLoggingOut by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                loadSummary()
            }

            ProfileScreen(
                darkTheme = darkTheme,

                onDarkThemeChange = { isDark ->
                    onDarkThemeChange(isDark)
                },

                userName = currentUser?.displayName.orEmpty(),
                email = currentUser?.email.orEmpty(),
                summary = summary,
                isLoggingOut = isLoggingOut,

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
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
                    appScope.launch {
                        isLoggingOut = true

                        // Sesi lokal tetap dihapus walau server gagal dihubungi.
                        repository.logout()

                        currentUser = null
                        summary = LearningSummary.Empty
                        navController.navigateClearingStack("login")
                    }
                }
            )
        }


        // =====================================================
        // EDIT PROFILE (PUT /auth/profile)
        // =====================================================

        composable("edit_profile") {

            val scope = rememberCoroutineScope()

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            EditProfileScreen(
                darkTheme = darkTheme,

                initialName = currentUser?.fullName.orEmpty(),
                initialEmail = currentUser?.email.orEmpty(),
                isLoading = isLoading,
                errorMessage = error,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { name, _ ->
                    scope.launch {
                        isLoading = true
                        error = null

                        when (val result = repository.updateProfile(name)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                toast("Profil berhasil diperbarui.")
                                navController.popBackStack()
                            }

                            is ApiResult.Failure -> error = result.message
                        }

                        isLoading = false
                    }
                },

                onChangePhotoClick = {
                    toast("Foto profil belum didukung server.")
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // CHANGE PASSWORD (POST /auth/change-password)
        // =====================================================

        composable("change_password") {

            val scope = rememberCoroutineScope()

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            ChangePasswordScreen(
                darkTheme = darkTheme,
                isLoading = isLoading,
                errorMessage = error,

                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { oldPassword, newPassword, _ ->
                    scope.launch {
                        isLoading = true
                        error = null

                        when (val result = repository.changePassword(oldPassword, newPassword)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                toast("Password berhasil diubah. Perangkat lain otomatis keluar.")
                                navController.popBackStack()
                            }

                            is ApiResult.Failure -> error = result.message
                        }

                        isLoading = false
                    }
                },

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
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
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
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
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onQuizClick = {
                    navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                },

                onContactClick = {
                    toast("Kontak dukungan belum tersedia.")
                }
            )
        }
    }
}
