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

    // -----------------------
    // RESTORE (ACTIVE = 1) + clear doneAt
    // -----------------------
    @Query("UPDATE tasks SET active = 1, doneAt = NULL WHERE id = :taskId")
    suspend fun markTaskAsActive(taskId: Int)

    @Query("UPDATE tasks SET active = 1, doneAt = NULL WHERE categoryId = :categoryId")
    suspend fun restoreAllTasks(categoryId: Int)

    // -----------------------
    // NOTIFICATIONS SUPPORT
    // -----------------------
    @Query("SELECT COUNT(*) FROM tasks WHERE doneAt IS NOT NULL AND doneAt BETWEEN :startOfDayMs AND :endOfDayMs")
    suspend fun countDoneTasksInRange(startOfDayMs: Long, endOfDayMs: Long): Int
}
