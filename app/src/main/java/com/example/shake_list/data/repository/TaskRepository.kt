package com.example.shake_list.data.repository

import android.content.Context
import com.example.shake_list.data.db.CategoryDao
import com.example.shake_list.data.db.DatabaseModule
import com.example.shake_list.data.db.TaskDao
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.model.Task
import java.util.Calendar

// Warstwa repozytorium, która łączy logikę aplikacji z bazą (DAO) i udostępnia proste metody dla ViewModelu
class TaskRepository(context: Context) {

    private val database = DatabaseModule.getDatabase(context)
    private val categoryDao: CategoryDao = database.categoryDao()
    private val taskDao: TaskDao = database.taskDao()

    //Kategorie
    suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    suspend fun getAllCategories(): List<Category> {
        return categoryDao.getAllCategories()
    }

    //Zadania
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

    // Losowanie losowego zadania tylko z aktywnych
    suspend fun getRandomTask(categoryId: Int): Task? {
        val activeTasks = taskDao.getActiveTasks(categoryId)
        if (activeTasks.isEmpty()) return null
        return activeTasks.random()
    }

    // Oznaczenie zadania jako wykonane: - wyłącza je z losowania i zapisuje czas wykonania.
    suspend fun markTaskAsInactive(task: Task) {
        val updatedTask = task.copy(
            active = false,
            doneAt = System.currentTimeMillis()
        )
        taskDao.insertTask(updatedTask)
    }

    // Przywrócenie zadania do losowania (ustawiane w DAO: active=1 i czyszczenie doneAt).
    suspend fun markTaskAsActive(taskId: Int) {
        taskDao.markTaskAsActive(taskId)
    }

    // Przywrócenie wszystkich zadań w danej kategorii do losowania.
    suspend fun restoreAllTasks(categoryId: Int) {
        taskDao.restoreAllTasks(categoryId)
    }

    // Sprawdzenie do powiadomień: czy dzisiaj wykonano jakiekolwiek zadanie (na podstawie doneAt).
    suspend fun wasAnythingDoneToday(): Boolean {
        val cal = Calendar.getInstance()

        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis

        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis

        return taskDao.countDoneTasksInRange(start, end) > 0
    }
}