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

    // Загрузить данные породы и её изображения
    fun loadBreedDetails(breed: BreedEntity) {
        viewModelScope.launch {
            _uiState.value = DetailsUiState(breed = breed, isLoading = true)

            // Загружаем изображения породы из сети
            try {
                val images = repository.getBreedImages(breed.id)
                _uiState.value = DetailsUiState(
                    breed = breed,
                    images = images,
                    isLoading = false
                )
            } catch (e: Exception) {
                // Если не удалось загрузить изображения — показываем только основное фото
                _uiState.value = DetailsUiState(
                    breed = breed,
                    images = emptyList(),
                    isLoading = false
                )
            }
        }
    }

    // Переключить статус "избранное"
    fun toggleFavorite(breed: BreedEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(breed)
        }
    }
}