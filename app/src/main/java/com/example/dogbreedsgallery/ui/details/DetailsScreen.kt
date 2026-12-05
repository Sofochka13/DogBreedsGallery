package com.example.dogbreedsgallery.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@Composable
fun DetailsScreen(
    breedId: Int,
    viewModel: DetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Загружаем данные породы по ID при первом открытии экрана
    LaunchedEffect(breedId) {
        viewModel.loadBreedById(breedId)
    }

    when {
        uiState.isLoading -> {
            // Индикатор загрузки
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.breed == null -> {
            // Порода не найдена в БД
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Порода не найдена",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        else -> {
            // Основной контент — порода загружена
            val breed = uiState.breed!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Галерея изображений
                if (uiState.images.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { uiState.images.size })

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) { page ->
                        AsyncImage(
                            model = uiState.images[page].url,
                            contentDescription = "Фото породы ${breed.name}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.size(16.dp))
                } else if (breed.imageUrl.isNotEmpty()) {
                    // Если галерея пуста — показываем основное фото
                    AsyncImage(
                        model = breed.imageUrl,
                        contentDescription = "Фото породы ${breed.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.size(16.dp))
                }

                // Название породы
                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.size(12.dp))

                // Происхождение
                if (!breed.origin.isNullOrBlank()) {
                    Text(
                        text = "Происхождение: ${breed.origin}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                }

                // Продолжительность жизни
                if (breed.lifeSpan.isNotBlank()) {
                    Text(
                        text = "Продолжительность жизни: ${breed.lifeSpan}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                }

                // Темперамент
                if (breed.temperament.isNotBlank()) {
                    Text(
                        text = "Темперамент:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = breed.temperament,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.size(12.dp))
                }

                // Описание
                if (!breed.description.isNullOrBlank()) {
                    Text(
                        text = "Описание:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = breed.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                }

                // Кнопка "В избранное"
                Button(
                    onClick = { viewModel.toggleFavorite(breed) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (breed.isFavorite) "Убрать из избранного" else "В избранное"
                    )
                }
            }
        }
    }
}