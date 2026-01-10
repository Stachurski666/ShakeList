package com.example.shake_list.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.model.Task

@Database(
    entities = [Category::class, Task::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun taskDao(): TaskDao
}
