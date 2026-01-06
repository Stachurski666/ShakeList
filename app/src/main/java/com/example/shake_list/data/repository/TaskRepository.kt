package com.example.shake_list.data.repository

import android.content.Context
import com.example.shake_list.data.db.DatabaseModule
import com.example.shake_list.data.db.CategoryDao
import com.example.shake_list.data.db.TaskDao
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.model.Task

class TaskRepository(context: Context) {

    private val database = DatabaseModule.getDatabase(context)
    private val categoryDao: CategoryDao = database.categoryDao()
    private val taskDao: TaskDao = database.taskDao()

    // -----------------------
    // CATEGORY FUNCTIONS
    // -----------------------
    suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    suspend fun getAllCategories(): List<Category> {
        return categoryDao.getAllCategories()
    }

    // -----------------------
    // TASK FUNCTIONS
    // -----------------------
    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun getTasksByCategory(categoryId: Int): List<Task> {
        return taskDao.getTasksByCategory(categoryId)
    }

    suspend fun getActiveTasks(categoryId: Int): List<Task> {
        return taskDao.getActiveTasks(categoryId)
    }

    // -----------------------
    // RANDOM TASK FUNCTION
    // -----------------------
    suspend fun getRandomTask(categoryId: Int): Task? {
        val activeTasks = taskDao.getActiveTasks(categoryId)
        if (activeTasks.isEmpty()) return null
        return activeTasks.random()
    }

    // -----------------------
    // MARK TASK AS INACTIVE
    // -----------------------
    suspend fun markTaskAsInactive(task: Task) {
        val updatedTask = task.copy(active = false)
        taskDao.insertTask(updatedTask) // REPLACE strategy w Room nadpisze starą wersję
    }

    suspend fun setTaskActive(task: Task, isActive: Boolean) {
        val updatedTask = task.copy(active = isActive)
        taskDao.updateTask(updatedTask)
    }



}