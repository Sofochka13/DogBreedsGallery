package com.example.dogbreedsgallery.repository

import com.example.dogbreedsgallery.data.BreedEntity
import com.example.dogbreedsgallery.data.BreedMapper.toEntity
import com.example.dogbreedsgallery.data.local.AppDatabase
import com.example.dogbreedsgallery.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class BreedRepository {

    // Получаем DAO из базы данных
    private val breedDao = AppDatabase.getInstance(
    ).breedDao()

    // Получаем API-сервис из Retrofit
    private val apiService = RetrofitClient.apiService

    // 1. Получить все породы (из локальной БД)
    fun getAllBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getAllBreeds()
    }

    // 2. Загрузить породы из сети и сохранить в БД
    suspend fun loadBreedsFromNetwork() {
        try {
            // Запрашиваем список пород из API
            val breedDtos = apiService.getBreeds()

            // Преобразуем DTO в Entity и сохраняем в БД
            val entities = breedDtos.map { it.toEntity() }
            breedDao.insertBreeds(entities)
        } catch (e: Exception) {
            // Если нет интернета — просто логируем ошибку
            // Данные из БД всё равно будут показаны
            android.util.Log.e("Repository", "Ошибка загрузки: ${e.message}")
        }
    }

    // 3. Поиск пород по названию
    fun searchBreeds(query: String): Flow<List<BreedEntity>> {
        return breedDao.searchBreeds(query)
    }

    // 4. Получить избранные породы
    fun getFavoriteBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getFavoriteBreeds()
    }

    // 5. Переключить статус "избранное" для породы
    suspend fun toggleFavorite(breed: BreedEntity) {
        val updatedBreed = breed.copy(isFavorite = !breed.isFavorite)
        breedDao.updateBreed(updatedBreed)
    }

    // 6. Получить изображения породы из сети
    suspend fun getBreedImages(breedId: Int) = apiService.getBreedImages(breedId)
}