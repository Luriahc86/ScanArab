package com.example.siarab.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.siarab.data.ApiResult
import com.example.siarab.data.remote.HistoryItemOut
import com.example.siarab.ui.history.HistoryItem
import com.example.siarab.util.ImageUtils
import com.example.siarab.util.formatScanDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// =============================================================
// RIWAYAT SCAN
// =============================================================

class HistoryViewModel(application: Application) : BaseViewModel(application) {

    private val _items = MutableStateFlow<List<HistoryItem>>(emptyList())
    val items: StateFlow<List<HistoryItem>> = _items.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _detail = MutableStateFlow<HistoryItem?>(null)
    val detail: StateFlow<HistoryItem?> = _detail.asStateFlow()

    private var query: String = ""
    private var currentPage = 0
    private var totalPages = 1
    private var loadJob: Job? = null

    /** Muat ulang dari halaman pertama (dipanggil saat layar dibuka). */
    fun refresh() {
        // Kolom pencarian kosong lagi saat layar dibuka.
        query = ""
        loadPage(page = 1, delayMillis = 0)
    }

    /** Pencarian dikirim ke backend (?search=) setelah user berhenti mengetik. */
    fun search(newQuery: String) {
        if (newQuery == query) return
        query = newQuery
        loadPage(page = 1, delayMillis = 400)
    }

    /** Halaman berikutnya, dipanggil saat daftar di-scroll sampai bawah. */
    fun loadMore() {
        if (_isLoading.value || currentPage >= totalPages) return
        loadPage(page = currentPage + 1, delayMillis = 0)
    }

    private fun loadPage(page: Int, delayMillis: Long) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (delayMillis > 0) delay(delayMillis)

            _isLoading.value = true
            val result = repository.history(page = page, limit = PAGE_SIZE, search = query)
            _isLoading.value = false

            when (result) {
                is ApiResult.Success -> {
                    val newItems = result.data?.items.orEmpty().map { it.toUi() }
                    _items.value = if (page == 1) newItems else _items.value + newItems
                    currentPage = page
                    totalPages = result.data?.pagination?.totalPages ?: page
                }
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    fun loadDetail(id: Int) {
        // Tampilkan dulu data dari daftar (kalau ada) supaya tidak kosong.
        _detail.value = _items.value.firstOrNull { it.id == id }

        viewModelScope.launch {
            when (val result = repository.historyDetail(id)) {
                is ApiResult.Success -> _detail.value = result.data?.toUi()
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    private fun HistoryItemOut.toUi(): HistoryItem = HistoryItem(
        id = id,
        // vocab null = terjemahan gagal saat scan, kata tidak masuk kamus.
        arabicText = vocab?.harakat ?: vocab?.wordRaw ?: "Kata tidak dikenali",
        translation = vocab?.translation?.takeIf { it.isNotBlank() } ?: "-",
        transliteration = vocab?.phoneticTransliteration ?: "",
        date = formatScanDate(scannedAt),
        imageUri = ImageUtils.thumbnailUri(getApplication(), id)
    )

    private companion object {
        const val PAGE_SIZE = 20
    }
}
