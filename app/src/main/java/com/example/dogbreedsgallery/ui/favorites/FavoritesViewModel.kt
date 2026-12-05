package com.example.dogbreedsgallery.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedEntity
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.repository.BreedRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {

    private val repository = AppDependencies.breedRepository

    // Список избранных пород
    val favoriteBreeds: StateFlow<List<BreedEntity>> = repository.getFavoriteBreeds()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Убрать породу из избранного
    fun removeFromFavorites(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed)
        }
    }
}