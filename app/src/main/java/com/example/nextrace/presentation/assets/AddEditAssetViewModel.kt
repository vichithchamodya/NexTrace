package com.example.nextrace.presentation.assets

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.repository.AssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import javax.inject.Inject

sealed class AddEditUiState {
    object Idle : AddEditUiState()
    object Loading : AddEditUiState()
    object Saved : AddEditUiState()
    data class Error(val message: String) : AddEditUiState()
}

@HiltViewModel
class AddEditAssetViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val editingAssetId: String? = savedStateHandle["assetId"]

    val name = MutableStateFlow("")
    val category = MutableStateFlow("")
    val serialNumber = MutableStateFlow("")
    val siteLocation = MutableStateFlow("")
    val photoPath = MutableStateFlow<String?>(null)
    val qrBarcode = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow<AddEditUiState>(AddEditUiState.Idle)
    val uiState: StateFlow<AddEditUiState> = _uiState

    private val _photoUri = MutableStateFlow<Uri?>(null)
    val photoUri: StateFlow<Uri?> = _photoUri

    init {
        editingAssetId?.let { loadAsset(it) }
    }

    private fun loadAsset(id: String) {
        viewModelScope.launch {
            val asset = assetRepository.getAssetById(id) ?: return@launch
            name.value = asset.name
            category.value = asset.category
            serialNumber.value = asset.serialNumber
            siteLocation.value = asset.siteLocation
            photoPath.value = asset.photoPath
            qrBarcode.value = asset.qrBarcode
        }
    }

    fun createPhotoUri(): Uri {
        val imageFile = File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES),
            "asset_${UUID.randomUUID()}.jpg"
        )
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        _photoUri.value = uri
        photoPath.value = imageFile.absolutePath
        return uri
    }

    fun onBarcodeScanned(value: String) {
        qrBarcode.value = value
    }

    fun saveAsset() {
        viewModelScope.launch {
            _uiState.value = AddEditUiState.Loading
            try {
                val now = System.currentTimeMillis()
                if (editingAssetId == null) {
                    assetRepository.addAsset(
                        Asset(
                            assetId = UUID.randomUUID().toString(),
                            name = name.value.trim(),
                            category = category.value.trim(),
                            serialNumber = serialNumber.value.trim(),
                            siteLocation = siteLocation.value.trim(),
                            createdAt = now,
                            updatedAt = now,
                            photoPath = photoPath.value,
                            qrBarcode = qrBarcode.value,
                            isSynced = false
                        )
                    )
                } else {
                    val existing = assetRepository.getAssetById(editingAssetId) ?: return@launch
                    assetRepository.updateAsset(
                        existing.copy(
                            name = name.value.trim(),
                            category = category.value.trim(),
                            serialNumber = serialNumber.value.trim(),
                            siteLocation = siteLocation.value.trim(),
                            updatedAt = now,
                            photoPath = photoPath.value,
                            qrBarcode = qrBarcode.value,
                            isSynced = false
                        )
                    )
                }
                _uiState.value = AddEditUiState.Saved
            } catch (e: Exception) {
                _uiState.value = AddEditUiState.Error(e.message ?: "Failed to save asset")
            }
        }
    }

    fun resetState() {
        _uiState.value = AddEditUiState.Idle
    }
}

