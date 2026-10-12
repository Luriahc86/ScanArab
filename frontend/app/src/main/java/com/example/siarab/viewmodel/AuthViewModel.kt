package com.example.siarab.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.viewModelScope
import com.example.siarab.data.ApiResult
import com.example.siarab.data.remote.UserOut
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

// =============================================================
// AUTH & PROFIL
// =============================================================

class AuthViewModel(application: Application) : BaseViewModel(application) {

    private val _user = MutableStateFlow<UserOut?>(null)
    val user: StateFlow<UserOut?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val sessionExpired = repository.sessionExpired

    /** Membaca token tersimpan. true = sudah login sebelumnya. */
    suspend fun restoreSession(): Boolean {
        repository.loadSession()
        return repository.isLoggedIn
    }

    // ---------------------------------------------------------
    // LOGIN
    // ---------------------------------------------------------

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            showMessage("Email dan kata sandi wajib diisi.")
            return
        }

        launchLoading {
            when (val result = repository.login(email.trim(), password)) {
                is ApiResult.Success -> {
                    _user.value = result.data?.user
                    onSuccess()
                }
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    // ---------------------------------------------------------
    // REGISTER
    // ---------------------------------------------------------

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        val trimmedEmail = email.trim()

        val error = when {
            name.isBlank() || trimmedEmail.isBlank() || password.isBlank() ->
                "Semua kolom wajib diisi."
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() ->
                "Format email tidak valid."
            password.length < 8 -> "Kata sandi minimal 8 karakter."
            password != confirmPassword -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }

        if (error != null) {
            showMessage(error)
            return
        }

        launchLoading {
            // Backend mewajibkan username, sedangkan form tidak punya kolom
            // username: dibuat otomatis dari email (lihat CATATAN_UNTUK_BACKEND.md).
            val baseUsername = usernameFromEmail(trimmedEmail)

            var result = repository.register(name.trim(), trimmedEmail, baseUsername, password)

            if (result is ApiResult.Failure && result.errorCode == "USERNAME_TAKEN") {
                val retryUsername = "${baseUsername.take(45)}${Random.nextInt(1000, 9999)}"
                result = repository.register(name.trim(), trimmedEmail, retryUsername, password)
            }

            when (result) {
                is ApiResult.Success -> {
                    _user.value = result.data?.user
                    onSuccess()
                }
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    private fun usernameFromEmail(email: String): String {
        val base = email.substringBefore('@')
            .lowercase()
            .filter { it.isLetterOrDigit() || it == '.' || it == '_' }
            .take(50)

        return if (base.length >= 3) base else "${base}user".take(50)
    }

    // ---------------------------------------------------------
    // LUPA PASSWORD
    // ---------------------------------------------------------

    fun forgotPassword(email: String, onSuccess: (String) -> Unit) {
        val trimmedEmail = email.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            showMessage("Masukkan email yang valid.")
            return
        }

        launchLoading {
            when (val result = repository.forgotPassword(trimmedEmail)) {
                is ApiResult.Success -> onSuccess(trimmedEmail)
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    // ---------------------------------------------------------
    // PROFIL
    // ---------------------------------------------------------

    fun loadProfile() {
        viewModelScope.launch {
            when (val result = repository.me()) {
                is ApiResult.Success -> _user.value = result.data
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    fun updateProfile(name: String, onSuccess: () -> Unit) {
        if (name.isBlank()) {
            showMessage("Nama lengkap wajib diisi.")
            return
        }

        launchLoading {
            when (val result = repository.updateProfile(name.trim())) {
                is ApiResult.Success -> {
                    _user.value = result.data ?: _user.value
                    showMessage("Profil berhasil diperbarui.")
                    onSuccess()
                }
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    fun changePassword(
        oldPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (newPassword != confirmPassword) {
            showMessage("Konfirmasi password tidak cocok.")
            return
        }

        launchLoading {
            when (val result = repository.changePassword(oldPassword, newPassword)) {
                is ApiResult.Success -> {
                    showMessage("Password berhasil diubah.")
                    onSuccess()
                }
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    // ---------------------------------------------------------
    // LOGOUT
    // ---------------------------------------------------------

    fun logout(onDone: () -> Unit) {
        launchLoading {
            repository.logout()
            _user.value = null
            onDone()
        }
    }

    /** Dipanggil saat token kedaluwarsa (401) agar data user lama tidak tampil. */
    fun clearUser() {
        _user.value = null
    }

    private fun launchLoading(block: suspend () -> Unit) {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                block()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
