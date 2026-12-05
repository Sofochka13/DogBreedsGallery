package com.example.dogbreedsgallery.ui.details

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    breedId: Int,
    onBack: () -> Unit = {},
    viewModel: DetailsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(breedId) {
        viewModel.loadBreedDetails(breedId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.breed?.name ?: "Детали породы") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.breed == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Порода не найдена", style = MaterialTheme.typography.bodyLarge)
                }
            }

            else -> {
                val breed = uiState.breed!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    // Галерея фото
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

                    Text(
                        text = breed.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.size(12.dp))

                    if (!breed.origin.isNullOrBlank()) {
                        Text("Происхождение: ${breed.origin}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.size(8.dp))
                    }

                    if (breed.lifeSpan.isNotBlank()) {
                        Text("Продолжительность жизни: ${breed.lifeSpan}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.size(8.dp))
                    }

                    if (breed.temperament.isNotBlank()) {
                        Text("Темперамент:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(breed.temperament, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.size(12.dp))
                    }

                    if (!breed.description.isNullOrBlank()) {
                        Text("Описание:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(breed.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.size(16.dp))
                    }

                    Button(
                        onClick = { viewModel.toggleFavorite(breed) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (breed.isFavorite)
                                Color.LightGray
                            else
                                MaterialTheme.colorScheme.primary,
                            contentColor = if (breed.isFavorite)
                                Color.DarkGray
                            else
                                MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = if (breed.isFavorite) "В избранном ✓" else "В избранное"
                        )
                    }
                }
            }
        }
    }
}