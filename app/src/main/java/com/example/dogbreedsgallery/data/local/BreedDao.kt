package com.example.dogbreedsgallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dogbreedsgallery.data.BreedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {

    // Получить все породы
    @Query("SELECT * FROM breeds ORDER BY name ASC")
    fun getAllBreeds(): Flow<List<BreedEntity>>

    // Получить породу по ID
    @Query("SELECT * FROM breeds WHERE id = :breedId")
    fun getBreedById(breedId: Int): Flow<BreedEntity?>

    // Получить породу по ID (однократно, через suspend)
    @Query("SELECT * FROM breeds WHERE id = :breedId")
    suspend fun getBreedByIdOnce(breedId: Int): BreedEntity?

    // Получить избранные породы
    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteBreeds(): Flow<List<BreedEntity>>

    // Поиск пород по названию
    @Query("SELECT * FROM breeds WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchBreeds(query: String): Flow<List<BreedEntity>>

    // Вставить список пород (при первой загрузке из сети)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreeds(breeds: List<BreedEntity>)

    // Обновить породу (например, при добавлении в избранное)
    @Update
    suspend fun updateBreed(breed: BreedEntity)

    // Удалить все породы (для очистки кэша)
    @Query("DELETE FROM breeds")
    suspend fun deleteAllBreeds()

}