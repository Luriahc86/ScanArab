package com.example.siarab.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.*
import com.example.siarab.ui.components.ErrorMessage
import kotlinx.coroutines.delay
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

import com.example.siarab.data.ApiResult
import com.example.siarab.data.QuizAnswerBody
import com.example.siarab.ui.quiz.scoreGuestMultipleChoice
import com.example.siarab.ui.quiz.scoreGuestMatching
import com.example.siarab.data.ServiceLocator
import com.example.siarab.data.StoredUser
import com.example.siarab.data.loadImageForUpload
import com.example.siarab.data.map
import com.example.siarab.data.saveScanThumbnail
import com.example.siarab.data.scanThumbnailUri

import com.example.siarab.ui.auth.ForgotPasswordScreen
import com.example.siarab.ui.auth.LoginScreen
import com.example.siarab.ui.auth.RegisterScreen
import com.example.siarab.ui.auth.ResetPasswordScreen
import com.example.siarab.ui.auth.SessionCheckScreen
import com.example.siarab.ui.admin.*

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
import com.example.siarab.ui.scan.GalleryCropScreen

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

@Composable
internal fun StartupGate(
    repository: com.example.siarab.data.ScanArabRepository,
    darkTheme: Boolean,
    splashFinished: Boolean,
    sessionReady: Boolean,
    onSplashFinished: () -> Unit,
    onSessionReady: (StoredUser?) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (!sessionReady) SessionCheckScreen(repository, onSessionReady)
        if (!splashFinished) SplashScreen(darkTheme, onSplashFinished)
    }
}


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
// APP NAVIGATION
// =============================================================

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {

    val context = LocalContext.current
    val repository = remember { ServiceLocator.repository }
    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var startupRoute by remember { mutableStateOf<String?>(null) }
    if (!splashFinished || startupRoute == null) {
        StartupGate(repository, darkTheme, splashFinished, startupRoute != null,
            onSplashFinished = { splashFinished = true },
            onSessionReady = { user ->
                startupRoute = if (user == null) "login" else if (user.isAdmin) "admin" else "home"
            })
        return
    }
    val navController = rememberNavController()
    // Restaurasi Activity wajib melewati pemeriksaan sesi dan peran lagi.
    LaunchedEffect(Unit) { navController.navigateClearingStack(startupRoute!!) }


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
    var galleryPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var guestMode by rememberSaveable { mutableStateOf(false) }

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
    var matchingLatest by remember { mutableStateOf<com.example.siarab.data.MatchingLatestStatsDto?>(null) }

    var summaryLoading by remember {
        mutableStateOf(true)
    }

    var summaryError by remember {
        mutableStateOf<String?>(null)
    }

    val summaryMutex = remember { Mutex() }
    suspend fun loadSummary() = summaryMutex.withLock {
        summaryLoading = true
        summaryError = null

        try {
            when (val stats = repository.stats()) {
                is ApiResult.Success -> summary = stats.data.toSummary(null, todayIso(java.util.SimpleTimeZone(com.example.siarab.BuildConfig.STATS_UTC_OFFSET * 3600000, "Server")))
                is ApiResult.Failure -> summaryError = stats.message
            }
        } finally { summaryLoading = false }
    }

    // Token ditolak server (kedaluwarsa / password diganti di HP lain).
    LaunchedEffect(Unit) {
        repository.sessionExpired.collect {
            currentUser = null
            summary = LearningSummary.Empty
            scanResult = null
            toast("Sesi login sudah berakhir. Silakan login kembali.")
            navController.navigateClearingStack("login")
        }
    }

    InstantNavHost(
        navController = navController,
        startDestination = startupRoute!!
    ) {

        // =====================================================
        // SPLASH (animasi logo + cek login tersimpan)
        // =====================================================

        // =====================================================
        // LOGIN
        // =====================================================

        composable("login") {

            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) { guestMode = false }

            var isLoading by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }

            LoginScreen(
                darkTheme = darkTheme,
                isLoading = isLoading,
                errorMessage = error,

                onLoginClick = { identifier, password ->
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoading) return@launch
                        isLoading = true
                        error = null

                        when (val result = repository.login(identifier, password)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                navController.navigateClearingStack(if (result.data.isAdmin) "admin" else "home")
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
                },
                onGuestClick = {
                    guestMode = true
                    navController.navigate("scan")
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
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoading) return@launch
                        isLoading = true
                        error = null

                        when (val result = repository.register(name, email, password)) {
                            is ApiResult.Success -> {
                                currentUser = result.data
                                navController.navigateClearingStack(if (result.data.isAdmin) "admin" else "home")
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
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoading) return@launch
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

            ResetPasswordScreen(
                email = resetEmail,
                repository = repository,
                onBack = { navController.popBackStack() },
                onSuccess = {
                    toast("Kata sandi berhasil direset. Silakan login.")
                    navController.navigateClearingStack("login")
                }
            )
        }

        composable("admin") {
            var busy by remember { mutableStateOf(false) }
            AdminHomeScreen(
                name = currentUser?.displayName.orEmpty(), busy = busy,
                onQuestions = { navController.navigate("admin_questions") },
                onAccounts = { navController.navigate("admin_accounts") },
                onLogout = {
                    if (!busy) {
                        busy = true
                        appScope.launch {
                            val result = repository.logout()
                            if (result is ApiResult.Failure) toast("Sesi lokal dihapus. Logout server belum terkonfirmasi: ${result.message}")
                            currentUser = null
                            summary = LearningSummary.Empty
                            navController.navigateClearingStack("login")
                        }
                    }
                }
            )
        }
        composable("admin_accounts") {
            AdminAccountsScreen(repository, onBack = { navController.popBackStack() })
        }
        composable("admin_questions") {
            AdminQuestionsScreen(repository, onBack = { navController.popBackStack() })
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
                isLoading = summaryLoading,
                errorMessage = summaryError,
                onRetry = { appScope.launch { loadSummary() } },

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
                darkTheme = darkTheme,
                guestMode = guestMode,

                onBackClick = {
                    guestMode = false
                    navController.popBackStack()
                },

                onCaptureClick = { uri ->

                    capturedPhotoUri = uri

                    navController.navigate("preview")
                },

                onGallerySelected = { uri ->
                    galleryPhotoUri = uri
                    navController.navigate("gallery_crop")
                },

                onGalleryClick = {},

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onQuizClick = {
                    if (guestMode) navController.navigate("quiz") else navController.navigateTab("quiz")
                },

                onProfileClick = {
                    navController.navigateTab("profile")
                }
            )
        }


        // =====================================================
        // GALLERY CROP
        // =====================================================

        composable("gallery_crop") {
            GalleryCropScreen(
                photoUri = galleryPhotoUri,
                onBackClick = { navController.popBackStack() },
                onCropped = { uri ->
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

                when (val result = repository.recognize(imageBytes, guestMode = guestMode)) {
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
                darkTheme = darkTheme,
                isMock = result?.isMock ?: false,
                arabic = result?.arabic.orEmpty(),
                transliteration = result?.transliteration.orEmpty(),
                translation = result?.translation.orEmpty(),
                confidencePercent = result?.confidencePercent ?: 0,
                savedToHistory = result?.savedToHistory ?: false,
                guestMode = guestMode,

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

            var quizLoading by remember { mutableStateOf(true) }
            var quizError by remember { mutableStateOf<String?>(null) }
            var attempt by remember { mutableIntStateOf(0) }
            LaunchedEffect(attempt) {
                if (guestMode) { quizLoading = false; return@LaunchedEffect }
                quizLoading = true
                quizError = null
                try {
                    when (val result = repository.quizSummary()) {
                        is ApiResult.Success -> {
                            recentQuizCorrect = result.data.multipleChoiceRecent?.correct ?: 0
                            recentQuizAnswered = result.data.multipleChoiceRecent?.answered ?: 0
                            matchingLatest = result.data.matchingLatest
                        }
                        is ApiResult.Failure -> quizError = result.message
                    }
                } finally { quizLoading = false }
            }

            QuizScreen(
                darkTheme = darkTheme,
                guestMode = guestMode,
                isLoading = quizLoading,
                errorMessage = quizError,
                onRetry = { attempt++ },
                recentCorrect = recentQuizCorrect,
                recentAnswered = recentQuizAnswered,
                matchingScore = matchingLatest?.score,
                matchingCorrect = matchingLatest?.correct ?: 0,
                matchingAttempts = matchingLatest?.total ?: 0,

                onHomeClick = {
                    navController.navigateTab("home")
                },

                onHistoryClick = {
                    navController.navigateTab("history")
                },

                onTakePhotoClick = {
                    if (guestMode) navController.popBackStack() else navController.navigateTab("scan")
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
                guestMode = guestMode,

                loadQuestions = {
                    (if (guestMode) repository.guestQuizQuestions(limit = 10) else repository.quizQuestions(limit = 10))
                        .map { questions -> questions.map { it.toPilihanGanda() } }
                },

                onQuizFinished = { answers, requestKey ->
                    val body = answers.mapNotNull { (question, selected) ->
                        question.wordId?.let { wordId ->
                            QuizAnswerBody(wordId, question.questionType, selected)
                        }
                    }

                    if (guestMode && answers.isNotEmpty()) {
                        ApiResult.Success(scoreGuestMultipleChoice(answers))
                    } else if (body.size != answers.size || body.isEmpty()) {
                        ApiResult.Failure("INVALID_ANSWERS", "Data soal tidak lengkap. Hasil belum disimpan.")
                    } else {
                        repository.submitQuiz(body, requestKey)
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

        composable("matching_kata_gambar") {

            MatchingKataGambarScreen(
                darkTheme = darkTheme,
                guestMode = guestMode,
                loadQuestions = { if (guestMode) repository.guestMatchingQuiz() else repository.matchingQuiz() },
                submitAnswers = { answers, requestKey ->
                    if (guestMode) {
                        if (answers.isEmpty()) ApiResult.Failure("INVALID_ANSWERS", "Belum ada jawaban.")
                        else {
                            ApiResult.Success(scoreGuestMatching(answers))
                        }
                    } else repository.submitMatching(answers, requestKey)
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
        // HISTORY (GET /history)
        // =====================================================

        composable("history") {

            var attempt by remember { mutableIntStateOf(0) }
            var page by remember { mutableIntStateOf(1) }
            var totalPages by remember { mutableIntStateOf(1) }
            var search by remember { mutableStateOf("") }
            var items by remember { mutableStateOf<List<HistoryItem>>(emptyList()) }
            var isLoading by remember { mutableStateOf(true) }
            var error by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(attempt, page, search) {
                isLoading = true
                error = null
                try {
                    if (search.isNotBlank()) delay(300)
                    when (val result = repository.history(page = page, limit = 20, search = search)) {
                        is ApiResult.Success -> {
                            val loaded = withContext(Dispatchers.IO) {
                                result.data.items.map { dto -> dto.toHistoryItem(scanThumbnailUri(context, dto.id)) }
                            }
                            items = if (page == 1) loaded else (items + loaded).distinctBy { it.id }
                            totalPages = result.data.pagination.totalPages
                        }
                        is ApiResult.Failure -> error = result.message
                    }
                } finally { isLoading = false }
            }

            HistoryScreen(
                darkTheme = darkTheme,
                items = items,
                hasMore = page < totalPages,
                onLoadMore = { if (!isLoading) { isLoading = true; page++ } },
                onSearch = {
                    if (search != it) {
                        search = it
                        page = 1
                        items = emptyList()
                        totalPages = 1
                    }
                },
                isLoading = isLoading,
                errorMessage = error,

                onRetry = {
                    attempt++
                },

                onTakePhotoClick = {
                    navController.navigateTab("scan")
                },

                onHistoryItemClick = { item ->

                    navController.navigate("history_detail/${item.id}")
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

        composable("history_detail/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toIntOrNull()
            var item by remember(id) { mutableStateOf<HistoryItem?>(null) }
            var attempt by remember { mutableIntStateOf(0) }
            var loading by remember { mutableStateOf(true) }
            var deleting by remember { mutableStateOf(false) }
            var confirm by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()
            LaunchedEffect(id, attempt) {
                loading = true
                error = null
                try {
                    if (id == null) error = "Riwayat tidak ditemukan."
                    else when (val result = repository.historyDetail(id)) {
                        is ApiResult.Success -> item = result.data.toHistoryItem()
                        is ApiResult.Failure -> error = result.message
                    }
                } finally { loading = false }
            }
            if (loading || item == null) {
                AdminPage("Detail Riwayat", onBack = { navController.popBackStack() }) {
                    if (loading) com.example.siarab.ui.components.InlineLoading()
                    ErrorMessage(error)
                    if (!loading) TextButton(onClick = { attempt++ }) { Text("Coba lagi") }
                }
            } else {
                HistoryDetailScreen(
                    darkTheme = darkTheme,
                    arabic = item!!.arabicText,
                    transliteration = item!!.transliteration,
                    translation = item!!.translation,
                    date = item!!.date,
                    deleting = deleting,
                    errorMessage = error,
                    onDelete = { if (!deleting) confirm = true },
                    onBackClick = { if (!deleting) navController.popBackStack() },
                    onListenClick = { speaker.speak(item!!.arabicText) },
                    onHomeClick = { navController.navigateTab("home") },
                    onHistoryClick = { navController.navigateTab("history") },
                    onTakePhotoClick = { navController.navigateTab("scan") },
                    onQuizClick = { navController.navigateTab("quiz") },
                    onProfileClick = { navController.navigateTab("profile") }
                )
            }
            if (confirm) AlertDialog(
                onDismissRequest = { if (!deleting) confirm = false },
                title = { Text("Hapus riwayat ini?") },
                text = { Text("Riwayat yang dihapus tidak dapat dikembalikan.") },
                confirmButton = {
                    TextButton(enabled = !deleting, onClick = {
                        if (!deleting && id != null) {
                            deleting = true
                            error = null
                            scope.launch {
                                try {
                                    when (val result = repository.deleteHistory(id)) {
                                        is ApiResult.Success -> {
                                            toast("Riwayat berhasil dihapus.")
                                            navController.navigateTab("history")
                                        }
                                        is ApiResult.Failure -> error = result.message
                                    }
                                    confirm = false
                                } finally { deleting = false }
                            }
                        }
                    }) { Text(if (deleting) "Menghapus..." else "Hapus") }
                }, dismissButton = { TextButton(enabled = !deleting, onClick = { confirm = false }) { Text("Batal") } })
        }


        // =====================================================
        // PROFILE
        // =====================================================

        composable("profile") {

            var isLoggingOut by remember { mutableStateOf(false) }

            var profileError by remember { mutableStateOf<String?>(null) }
            var profileAttempt by remember { mutableIntStateOf(0) }
            LaunchedEffect(profileAttempt) {
                profileError = null
                when (val result = repository.refreshProfile()) {
                    is ApiResult.Success -> {
                        currentUser = result.data
                        if (result.data.isAdmin) navController.navigateClearingStack("admin")
                    }
                    is ApiResult.Failure -> profileError = result.message
                }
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
                summaryLoading = summaryLoading,
                summaryError = profileError ?: summaryError,
                onRetry = { profileAttempt++ },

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
                    appScope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoggingOut) return@launch
                        isLoggingOut = true

                        // Sesi lokal tetap dihapus walau server gagal dihubungi.
                        val result = repository.logout()
                        if (result is ApiResult.Failure) toast("Sesi lokal dihapus. Logout server belum terkonfirmasi: ${result.message}")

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
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoading) return@launch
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
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        if (isLoading) return@launch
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
                }
            )
        }
    }
}
