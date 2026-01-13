package com.example.shake_list.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.model.Task

// Konfiguracja bazy Room: jakie encje (tabele) zawiera oraz wersja schematu.
@Database(
    entities = [Category::class, Task::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Dostęp do operacji na kategoriach.
    abstract fun categoryDao(): CategoryDao

    // Dostęp do operacji na zadaniach.
    abstract fun taskDao(): TaskDao
}