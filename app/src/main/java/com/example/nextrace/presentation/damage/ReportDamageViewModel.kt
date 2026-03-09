package com.example.nextrace.presentation.damage

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.DamageReport
import com.example.nextrace.domain.model.DamageStatus
import com.example.nextrace.domain.repository.AssetRepository
import com.example.nextrace.domain.repository.DamageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

sealed class ReportDamageUiState {
    object Idle : ReportDamageUiState()
    object Loading : ReportDamageUiState()
    object Saved : ReportDamageUiState()
    data class Error(val message: String) : ReportDamageUiState()
}

@HiltViewModel
class ReportDamageViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    private val damageRepository: DamageRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val assetId: String = checkNotNull(savedStateHandle["assetId"])

    val description = MutableStateFlow("")
    val assetName = MutableStateFlow("")
    private var assetPhotoPath: String? = null

    private val _uiState = MutableStateFlow<ReportDamageUiState>(ReportDamageUiState.Idle)
    val uiState: StateFlow<ReportDamageUiState> = _uiState

    init {
        viewModelScope.launch {
            val asset = assetRepository.getAssetById(assetId)
            assetName.value = asset?.name ?: "Unknown Asset"
            assetPhotoPath = asset?.photoPath
        }
    }

    fun submit() {
        viewModelScope.launch {
            if (description.value.isBlank()) {
                _uiState.value = ReportDamageUiState.Error("Please describe the damage")
                return@launch
            }
            _uiState.value = ReportDamageUiState.Loading
            try {
                damageRepository.reportDamage(
                    DamageReport(
                        reportId = UUID.randomUUID().toString(),
                        assetId = assetId,
                        assetName = assetName.value,
                        description = description.value.trim(),
                        status = DamageStatus.PENDING,
                        reportedAt = System.currentTimeMillis(),
                        photoPath = assetPhotoPath
                    )
                )
                _uiState.value = ReportDamageUiState.Saved
            } catch (e: Exception) {
                _uiState.value = ReportDamageUiState.Error(e.message ?: "Failed to report damage")
            }
        }
    }

    fun resetState() { _uiState.value = ReportDamageUiState.Idle }
}

