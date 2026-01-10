package com.example.shake_list.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val categoryId: Int,
    val content: String,

    // true = może być losowane, false = wykonane / wyłączone z losowania
    val active: Boolean = true,

    // timestamp wykonania (ms), null jeśli nigdy nie oznaczone jako wykonane
    val doneAt: Long? = null
)
