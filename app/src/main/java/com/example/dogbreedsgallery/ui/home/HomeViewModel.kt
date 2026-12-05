package com.example.dogbreedsgallery.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedEntity
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.repository.BreedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LoadState {
    LOADING,
    SUCCESS,
    ERROR
}

data class HomeUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val searchQuery: String = "",
    val loadState: LoadState = LoadState.LOADING
)

class HomeViewModel : ViewModel() {

    private val repository = AppDependencies.breedRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _loadState = MutableStateFlow(LoadState.LOADING)

    private val breedsFlow = repository.getAllBreeds()

    val uiState: StateFlow<HomeUiState> = combine(
        breedsFlow,
        _searchQuery
    ) { breeds, query ->
        HomeUiState(
            breeds = if (query.isBlank()) {
                breeds
            } else {
                breeds.filter { it.name.contains(query, ignoreCase = true) }
            },
            searchQuery = query,
            loadState = _loadState.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    // Автоматическая загрузка данных при первом запуске
    init {
        loadBreeds()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun loadBreeds() {
        viewModelScope.launch {
            _loadState.value = LoadState.LOADING
            repository.loadBreedsFromNetwork()
            _loadState.value = LoadState.SUCCESS
        }
    }

    fun toggleFavorite(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed)
        }
    }
}