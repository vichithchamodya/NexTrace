package com.example.nextrace.presentation.assign

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.repository.AssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

sealed class AssignUiState {
    object Idle : AssignUiState()
    object Loading : AssignUiState()
    object Saved : AssignUiState()
    data class Error(val message: String) : AssignUiState()
}

@HiltViewModel
class AssignViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val assetId: String = checkNotNull(savedStateHandle["assetId"])

    private val _asset = MutableStateFlow<Asset?>(null)
    val asset: StateFlow<Asset?> = _asset

    val assignedTo = MutableStateFlow("")
    val projectName = MutableStateFlow("")

    private val _uiState = MutableStateFlow<AssignUiState>(AssignUiState.Idle)
    val uiState: StateFlow<AssignUiState> = _uiState

    init {
        viewModelScope.launch {
            _asset.value = assetRepository.getAssetById(assetId)
        }
    }

    fun assign() {
        viewModelScope.launch {
            if (assignedTo.value.isBlank()) {
                _uiState.value = AssignUiState.Error("Employee name is required")
                return@launch
            }
            _uiState.value = AssignUiState.Loading
            try {
                assetRepository.addAssignment(
                    Assignment(
                        assignmentId = UUID.randomUUID().toString(),
                        assetId = assetId,
                        assignedTo = assignedTo.value.trim(),
                        projectName = projectName.value.trim(),
                        assignedAt = System.currentTimeMillis(),
                        isSynced = false
                    )
                )
                _uiState.value = AssignUiState.Saved
            } catch (e: Exception) {
                _uiState.value = AssignUiState.Error(e.message ?: "Failed to assign")
            }
        }
    }

    fun resetState() {
        _uiState.value = AssignUiState.Idle
    }
}

