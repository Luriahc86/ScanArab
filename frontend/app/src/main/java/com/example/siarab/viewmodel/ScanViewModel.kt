package com.example.siarab.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.example.siarab.data.ApiResult
import com.example.siarab.data.remote.RecognizeData
import com.example.siarab.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// =============================================================
// SCAN -> PREVIEW -> PROCESSING -> RESULT
// =============================================================

sealed class ScanState {

    data object Idle : ScanState()

    data object Processing : ScanState()

    data class Success(
        val result: RecognizeData
    ) : ScanState()

    data class Failed(
        val errorCode: String,
        val message: String
    ) : ScanState() {

        // 422 NO_ARABIC_TEXT / 400 INVALID_IMAGE / 413 IMAGE_TOO_LARGE:
        // foto perlu diambil ulang. Error lain (503/504/429/jaringan):
        // foto yang sama boleh dicoba lagi.
        val needsNewPhoto: Boolean
            get() = errorCode in setOf("NO_ARABIC_TEXT", "INVALID_IMAGE", "IMAGE_TOO_LARGE")
    }
}

class ScanViewModel(application: Application) : BaseViewModel(application) {

    private val _photoUri = MutableStateFlow<Uri?>(null)
    val photoUri: StateFlow<Uri?> = _photoUri.asStateFlow()

    private val _state = MutableStateFlow<ScanState>(ScanState.Idle)
    val state: StateFlow<ScanState> = _state.asStateFlow()

    private var recognizeJob: Job? = null

    fun setPhoto(uri: Uri) {
        _photoUri.value = uri
        _state.value = ScanState.Idle
    }

    fun recognize() {
        val uri = _photoUri.value ?: return
        val context = getApplication<Application>()

        recognizeJob?.cancel()
        _state.value = ScanState.Processing

        recognizeJob = viewModelScope.launch {
            val image = try {
                withContext(Dispatchers.IO) { ImageUtils.readForUpload(context, uri) }
            } catch (e: Exception) {
                _state.value = ScanState.Failed("INVALID_IMAGE", "Foto tidak bisa dibaca. Coba ambil ulang.")
                return@launch
            }

            when (val result = repository.recognize(image.bytes, image.mimeType, image.fileName)) {

                is ApiResult.Success -> {
                    val data = result.data
                    if (data == null) {
                        _state.value = ScanState.Failed("UNKNOWN_ERROR", "Respons server kosong. Coba lagi.")
                        return@launch
                    }

                    // Simpan thumbnail lokal untuk layar Riwayat.
                    data.scanId?.let { scanId ->
                        withContext(Dispatchers.IO) {
                            runCatching { ImageUtils.saveThumbnail(context, uri, scanId) }
                        }
                    }

                    _state.value = ScanState.Success(result = data)
                }

                is ApiResult.Failure ->
                    _state.value = ScanState.Failed(result.errorCode, result.message)
            }
        }
    }

    fun cancel() {
        recognizeJob?.cancel()
        _state.value = ScanState.Idle
    }

    fun consumeFailure() {
        if (_state.value is ScanState.Failed) _state.value = ScanState.Idle
    }
}
