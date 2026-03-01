package com.example.nextrace.presentation.assets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Assignment
import com.example.nextrace.domain.model.Audit
import com.example.nextrace.domain.repository.AssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AssetDetailUiState {
    object Loading : AssetDetailUiState()
    data class Success(val asset: Asset) : AssetDetailUiState()
    data class Error(val message: String) : AssetDetailUiState()
}

@HiltViewModel
class AssetDetailViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val assetId: String = checkNotNull(savedStateHandle["assetId"])

    private val _uiState = MutableStateFlow<AssetDetailUiState>(AssetDetailUiState.Loading)
    val uiState: StateFlow<AssetDetailUiState> = _uiState

    val assignments: StateFlow<List<Assignment>> = assetRepository
        .getAssignmentsByAsset(assetId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audits: StateFlow<List<Audit>> = assetRepository
        .getAuditsByAsset(assetId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadAsset()
    }

    private fun loadAsset() {
        viewModelScope.launch {
            _uiState.value = AssetDetailUiState.Loading
            val asset = assetRepository.getAssetById(assetId)
            _uiState.value = if (asset != null) AssetDetailUiState.Success(asset)
            else AssetDetailUiState.Error("Asset not found")
        }
    }

    fun deleteAsset(onDeleted: () -> Unit) {
        viewModelScope.launch {
            assetRepository.deleteAsset(assetId)
            onDeleted()
        }
    }
}

