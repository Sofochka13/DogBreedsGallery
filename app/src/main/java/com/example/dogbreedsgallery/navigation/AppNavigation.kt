package com.example.dogbreedsgallery.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.ui.details.DetailsScreen
import com.example.dogbreedsgallery.ui.favorites.FavoritesScreen
import com.example.dogbreedsgallery.ui.home.HomeScreen

@Composable
fun AppNavigation() {
    // Стек возврата, начинающийся с главного экрана
    val backStack = rememberNavBackStack(HomeKey)

    // Обработчик перехода ВПЕРЁД
    val onNavigation: (NavKey) -> Unit = { key ->
        backStack.add(key)
    }

    // Обработчик возврата НАЗАД
    val onBack: (Int) -> Unit = { count ->
        repeat(count) {
            backStack.removeLastOrNull()
        }
    }

    // NavDisplay — отрисовывает текущий экран на основе стека
    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            // Главный экран
            entry<HomeKey> {
                HomeScreen(onNavigation = onNavigation)
            }

            // Экран деталей породы
            entry<BreedDetailsKey> { key ->
                DetailsScreen(
                    breedId = key.breedId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            // Экран избранного
            entry<FavoritesKey> {
                FavoritesScreen(
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}