package com.example.shake_list.data.db

import androidx.room.*
import com.example.shake_list.data.model.Category

// DAO dla tabeli kategorii: podstawowe operacje CRUD i pobranie listy kategorii.
@Dao
interface CategoryDao {

    // Dodanie lub aktualizacja kategorii (REPLACE nadpisze rekord przy konflikcie).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    // Usunięcie wybranej kategorii.
    @Delete
    suspend fun deleteCategory(category: Category)

    // Pobranie wszystkich kategorii posortowanych alfabetycznie.
    @Query("SELECT * FROM categories ORDER BY name ASC")
    suspend fun getAllCategories(): List<Category>
}