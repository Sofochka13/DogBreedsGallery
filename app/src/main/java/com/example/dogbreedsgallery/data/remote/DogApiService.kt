package com.example.dogbreedsgallery.data.remote

import com.example.dogbreedsgallery.data.BreedDto
import com.example.dogbreedsgallery.data.BreedImageDto
import retrofit2.http.GET
import retrofit2.http.Query

interface DogApiService {

    // Получить список всех пород
    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    // Получить фотографии конкретной породы
    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<BreedImageDto>
}