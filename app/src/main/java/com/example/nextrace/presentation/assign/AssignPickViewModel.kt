package com.example.nextrace.presentation.assign

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nextrace.domain.model.Asset
import com.example.nextrace.domain.repository.AssetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class AssignPickViewModel @Inject constructor(
    private val assetRepository: AssetRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val assets: StateFlow<List<Asset>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) assetRepository.getAllAssets()
            else assetRepository.searchAssets(query)
        }
        .map { list -> list.filter { !it.isDamaged } }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(q: String) {
        _searchQuery.value = q
    }
}


