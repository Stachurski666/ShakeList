package com.example.shake_list.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val categoryId: Int,
    val content: String,
    val active: Boolean = true,
    val doneAt: Long? = null
)