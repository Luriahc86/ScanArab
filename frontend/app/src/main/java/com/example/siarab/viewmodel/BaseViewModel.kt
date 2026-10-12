package com.example.siarab.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.siarab.data.ApiResult
import com.example.siarab.data.SiarabRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// =============================================================
// BASE VIEW MODEL
// =============================================================
// messages = pesan singkat (sukses / error dari backend) yang
// ditampilkan sebagai Toast oleh AppNavigation.

abstract class BaseViewModel(application: Application) : AndroidViewModel(application) {

    protected val repository = SiarabRepository.getInstance(application)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    protected fun showMessage(message: String) {
        _messages.tryEmit(message)
    }

    /** Pesan error backend. Token kedaluwarsa sudah ditangani AppNavigation (sekali saja). */
    protected fun showFailure(failure: ApiResult.Failure) {
        if (failure.errorCode == "TOKEN_INVALID" || failure.errorCode == "AUTH_REQUIRED") return
        showMessage(failure.message)
    }
}
