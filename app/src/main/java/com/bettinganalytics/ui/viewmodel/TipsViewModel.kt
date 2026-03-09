package com.bettinganalytics.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bettinganalytics.data.models.PerformanceStats
import com.bettinganalytics.data.models.TipUIModel
import com.bettinganalytics.data.repository.TipsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TipsUiState(
    val isLoading: Boolean = false,
    val todaysTips: List<TipUIModel> = emptyList(),
    val highConfidenceTips: List<TipUIModel> = emptyList(),
    val previousTips: List<TipUIModel> = emptyList(),
    val performanceStats: PerformanceStats? = null,
    val error: String? = null,
    val selectedFilter: String = "all" // all, high_confidence, by_type
)

class TipsViewModel(private val repository: TipsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TipsUiState())
    val uiState: StateFlow<TipsUiState> = _uiState.asStateFlow()

    init {
        loadTodaysTips()
        loadPerformanceStats()
    }

    fun loadTodaysTips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getTodaysTips()
            result.onSuccess { tips ->
                _uiState.value = _uiState.value.copy(
                    todaysTips = tips,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Błąd podczas ładowania tipów"
                )
            }
        }
    }

    fun loadHighConfidenceTips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getHighConfidenceTips()
            result.onSuccess { tips ->
                _uiState.value = _uiState.value.copy(
                    highConfidenceTips = tips,
                    isLoading = false,
                    selectedFilter = "high_confidence"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Błąd podczas ładowania tipów"
                )
            }
        }
    }

    fun loadPreviousTips() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getPreviousTips()
            result.onSuccess { tips ->
                _uiState.value = _uiState.value.copy(
                    previousTips = tips,
                    isLoading = false,
                    selectedFilter = "history"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Błąd podczas ładowania historii"
                )
            }
        }
    }

    fun loadPerformanceStats() {
        viewModelScope.launch {
            val result = repository.getPerformanceStats()
            result.onSuccess { stats ->
                _uiState.value = _uiState.value.copy(performanceStats = stats)
            }
        }
    }

    fun filterTipsByType(tipType: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.getTipsByType(tipType)
            result.onSuccess { tips ->
                _uiState.value = _uiState.value.copy(
                    todaysTips = tips,
                    isLoading = false,
                    selectedFilter = tipType
                )
            }
        }
    }

    fun filterTipsByStatus(status: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.getTipsByStatus(status)
            result.onSuccess { tips ->
                _uiState.value = _uiState.value.copy(
                    previousTips = tips,
                    isLoading = false
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun refreshAll() {
        loadTodaysTips()
        loadPerformanceStats()
    }
}
