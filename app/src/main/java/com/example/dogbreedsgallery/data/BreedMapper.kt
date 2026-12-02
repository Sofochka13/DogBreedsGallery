package com.example.dogbreedsgallery.data

object BreedMapper {

    private const val IMAGE_BASE_URL = "https://cdn2.thedogapi.com/images/"
    private const val IMAGE_EXTENSION = ".jpg"

    fun BreedDto.toEntity(imageUrl: String = ""): BreedEntity {
        return BreedEntity(
            id = id,
            name = name,
            temperament = temperament ?: "",
            origin = origin,
            lifeSpan = lifeSpan ?: "",
            description = description,
            imageUrl = imageUrl.ifEmpty {
                referenceImageId?.let { "$IMAGE_BASE_URL$it$IMAGE_EXTENSION" } ?: ""
            },
            isFavorite = false
        )
    }
}