package com.example.dogbreedsgallery.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Главный экран — список пород
@Serializable
data object HomeKey : NavKey

// Экран деталей породы
@Serializable
data class BreedDetailsKey(val breedId: Int) : NavKey

// Экран избранного
@Serializable
data object FavoritesKey : NavKey