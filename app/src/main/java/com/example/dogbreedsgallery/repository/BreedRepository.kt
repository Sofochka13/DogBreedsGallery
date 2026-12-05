package com.example.dogbreedsgallery.repository

import com.example.dogbreedsgallery.data.BreedEntity
import com.example.dogbreedsgallery.data.BreedMapper.toEntity
import com.example.dogbreedsgallery.data.local.BreedDao
import com.example.dogbreedsgallery.data.remote.DogApiService
import kotlinx.coroutines.flow.Flow

class BreedRepository(
    private val breedDao: BreedDao,
    private val apiService: DogApiService
) {

    // 1. Получить все породы (из локальной БД, реактивно через Flow)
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
            // Данные из БД всё равно будут показаны (офлайн-режим)
            android.util.Log.e("Repository", "Ошибка загрузки пород: ${e.message}")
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

    // Реактивно наблюдать породу по ID (для экрана деталей)
    fun getBreedByIdFlow(breedId: Int): Flow<BreedEntity?> {
        return breedDao.getBreedById(breedId)
    }
}