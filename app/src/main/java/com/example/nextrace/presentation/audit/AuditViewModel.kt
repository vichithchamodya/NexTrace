package com.example.nextrace.presentation.audit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.model.Audit
import com.example.nextrace.domain.repository.AssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

sealed class AuditUiState {
    object Idle : AuditUiState()
    object Scanning : AuditUiState()
    data class AssetFound(val asset: Asset) : AuditUiState()
    object AssetNotFound : AuditUiState()
    object Loading : AuditUiState()
    object Saved : AuditUiState()
    data class Error(val message: String) : AuditUiState()
}

@HiltViewModel
class AuditViewModel @Inject constructor(
    private val assetRepository: AssetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuditUiState>(AuditUiState.Idle)
    val uiState: StateFlow<AuditUiState> = _uiState

    val scannedBarcode = MutableStateFlow("")
    val verifiedSite = MutableStateFlow("")

    fun onBarcodeScanned(barcode: String) {
        scannedBarcode.value = barcode
        viewModelScope.launch {
            val list = assetRepository.getAllAssets().first()
            val asset = list.find { it.qrBarcode == barcode || it.serialNumber == barcode }
            _uiState.value = if (asset != null) AuditUiState.AssetFound(asset)
            else AuditUiState.AssetNotFound
        }
    }

    fun verifyAsset(assetId: String) {
        viewModelScope.launch {
            if (verifiedSite.value.isBlank()) {
                _uiState.value = AuditUiState.Error("Please enter the site location")
                return@launch
            }
            _uiState.value = AuditUiState.Loading
            try {
                assetRepository.addAudit(
                    Audit(
                        auditId = UUID.randomUUID().toString(),
                        assetId = assetId,
                        verifiedAt = System.currentTimeMillis(),
                        verifiedSite = verifiedSite.value.trim(),
                        isSynced = false
                    )
                )
                _uiState.value = AuditUiState.Saved
            } catch (e: Exception) {
                _uiState.value = AuditUiState.Error(e.message ?: "Failed to save audit")
            }
        }
    }

    fun reset() {
        _uiState.value = AuditUiState.Idle
        scannedBarcode.value = ""
        verifiedSite.value = ""
    }
}



