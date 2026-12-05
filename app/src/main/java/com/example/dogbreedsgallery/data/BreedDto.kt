package com.example.dogbreedsgallery.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = "",
    val origin: String? = null,
    @Json(name = "life_span")
    val lifeSpan: String? = "",
    val description: String? = null,
    @Json(name = "reference_image_id")
    val referenceImageId: String? = null
)

