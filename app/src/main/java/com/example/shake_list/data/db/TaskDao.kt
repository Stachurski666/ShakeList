package com.example.shake_list.data.db

import androidx.room.*
import com.example.shake_list.data.model.Task
@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId")
    suspend fun getTasksByCategory(categoryId: Int): List<Task>

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId AND active = 1")
    suspend fun getActiveTasks(categoryId: Int): List<Task>

    @Update
    suspend fun updateTask(task: Task)

}