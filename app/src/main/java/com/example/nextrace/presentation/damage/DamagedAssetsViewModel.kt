package com.example.nextrace.presentation.damage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus
import com.example.nextrace.domain.repository.DamageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DamagedAssetsUiState {
    object Loading : DamagedAssetsUiState()
    object Empty : DamagedAssetsUiState()
    data class Success(val reports: List<DamageReport>) : DamagedAssetsUiState()
    data class Error(val message: String) : DamagedAssetsUiState()
}

@HiltViewModel
class DamagedAssetsViewModel @Inject constructor(
    private val damageRepository: DamageRepository
) : ViewModel() {

    val uiState: StateFlow<DamagedAssetsUiState> = damageRepository
        .getActiveDamageReports()
        .map { reports ->
            if (reports.isEmpty()) DamagedAssetsUiState.Empty
            else DamagedAssetsUiState.Success(reports)
        }
        .catch { emit(DamagedAssetsUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DamagedAssetsUiState.Loading)

    val damagedCount: StateFlow<Int> = damageRepository
        .getActiveDamageReports()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun markUnderRepair(reportId: String) {
        viewModelScope.launch {
            damageRepository.updateStatus(reportId, DamageStatus.UNDER_REPAIR)
        }
    }

    fun markRemoved(reportId: String) {
        viewModelScope.launch {
            damageRepository.updateStatus(reportId, DamageStatus.REMOVED)
        }
    }

    fun markRestored(reportId: String, assetId: String) {
        viewModelScope.launch {
            damageRepository.restoreAsset(reportId, assetId)
        }
    }
}

