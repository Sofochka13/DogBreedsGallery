package com.example.dogbreedsgallery.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.BreedEntity
import com.example.dogbreedsgallery.data.BreedImageDto
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.repository.BreedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DetailsUiState(
    val breed: BreedEntity? = null,
    val images: List<BreedImageDto> = emptyList(),
    val isLoading: Boolean = true
)

class DetailsViewModel : ViewModel() {

    private val repository = AppDependencies.breedRepository

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState

    fun loadBreedDetails(breedId: Int) {

        viewModelScope.launch {
            repository.getBreedByIdFlow(breedId).collect { breed ->
                _uiState.value = _uiState.value.copy(breed = breed)
            }
        }

        // 2. Один раз загружаем фотографии из сети.
        viewModelScope.launch {
            try {
                val images = repository.getBreedImages(breedId)
                _uiState.value = _uiState.value.copy(images = images, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleFavorite(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed)
            // БД изменилась -> getBreedByIdFlow эмитит новый breed -> UI перерисуется сам
        }
    }
}