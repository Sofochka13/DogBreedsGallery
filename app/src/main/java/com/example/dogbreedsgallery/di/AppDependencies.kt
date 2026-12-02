package com.example.dogbreedsgallery.di

import android.content.Context
import com.example.dogbreedsgallery.data.local.AppDatabase
import com.example.dogbreedsgallery.data.local.BreedDao
import com.example.dogbreedsgallery.data.remote.DogApiService
import com.example.dogbreedsgallery.data.remote.RetrofitClient
import com.example.dogbreedsgallery.repository.BreedRepository

object AppDependencies {

    // Инициализация — вызывается один раз при запуске приложения
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // Контекст приложения (нужен для Room)
    private var appContext: Context? = null

    // База данных Room (создаётся один раз)
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext ?: throw IllegalStateException("AppDependencies not initialized"))
    }

    // DAO для работы с породами
    val breedDao: BreedDao by lazy {
        database.breedDao()
    }

    // API-сервис Retrofit (для запросов к TheDogAPI)
    val apiService: DogApiService by lazy {
        RetrofitClient.apiService
    }

    // Репозиторий — единая точка доступа к данным
    val breedRepository: BreedRepository by lazy {
        BreedRepository(breedDao, apiService)
    }
}