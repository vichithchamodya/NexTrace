package com.example.nextrace.presentation.assets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.repository.AssetRepository
import com.example.nextrace.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AssetListUiState {
    object Loading : AssetListUiState()
    object Empty : AssetListUiState()
    data class Success(val assets: List<Asset>) : AssetListUiState()
    data class Error(val message: String) : AssetListUiState()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class AssetListViewModel @Inject constructor(
    private val assetRepository: AssetRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val uiState: StateFlow<AssetListUiState> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) assetRepository.getAllAssets()
            else assetRepository.searchAssets(query)
        }
        .map { assets ->
            if (assets.isEmpty()) AssetListUiState.Empty
            else AssetListUiState.Success(assets)
        }
        .catch { emit(AssetListUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AssetListUiState.Loading)

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun deleteAsset(assetId: String) {
        viewModelScope.launch {
            assetRepository.deleteAsset(assetId)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun sync() {
        viewModelScope.launch {
            try { assetRepository.syncToFirestore() } catch (_: Exception) {}
        }
    }
}


