package com.example.siarab.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.siarab.data.ApiResult
import com.example.siarab.data.remote.QuizSummaryOut
import com.example.siarab.data.remote.StatsOut
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// =============================================================
// STATISTIK (Home, Statistik, Profil) & RINGKASAN KUIS
// =============================================================

class StatsViewModel(application: Application) : BaseViewModel(application) {

    private val _stats = MutableStateFlow<StatsOut?>(null)
    val stats: StateFlow<StatsOut?> = _stats.asStateFlow()

    private val _quizSummary = MutableStateFlow<QuizSummaryOut?>(null)
    val quizSummary: StateFlow<QuizSummaryOut?> = _quizSummary.asStateFlow()

    fun loadStats() {
        viewModelScope.launch {
            when (val result = repository.stats()) {
                is ApiResult.Success -> _stats.value = result.data
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    fun loadQuizSummary() {
        viewModelScope.launch {
            when (val result = repository.quizSummary()) {
                is ApiResult.Success -> _quizSummary.value = result.data
                is ApiResult.Failure -> showFailure(result)
            }
        }
    }

    /** Data milik user sebelumnya dibuang saat logout / token kedaluwarsa. */
    fun clear() {
        _stats.value = null
        _quizSummary.value = null
    }
}
