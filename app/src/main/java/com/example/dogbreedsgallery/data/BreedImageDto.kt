package com.example.dogbreedsgallery.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BreedImageDto(
    val id: String,
    val url: String,
    val width: Int,
    val height: Int
)