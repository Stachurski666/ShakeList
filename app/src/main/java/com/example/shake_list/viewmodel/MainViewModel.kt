package com.example.shake_list.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shake_list.data.model.Category
import com.example.shake_list.data.model.Task
import com.example.shake_list.data.repository.TaskRepository
import com.example.shake_list.preferences.ShakePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application.applicationContext)
    private val preferences = ShakePreferences(application.applicationContext)

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    private val _randomTask = MutableStateFlow<Task?>(null)
    val randomTask: StateFlow<Task?> = _randomTask

    // -----------------------
    // SHAKE SETTINGS
    // -----------------------
    val shakeThreshold = mutableFloatStateOf(preferences.getShakeThreshold())

    fun updateShakeThreshold(value: Float) {
        shakeThreshold.value = value
        preferences.setShakeThreshold(value)
    }

    // -----------------------
    // LANGUAGE SETTINGS (PL/EN) - LocaleHelper in MainActivity
    // -----------------------
    val appLanguageTag = mutableStateOf(normalizeLang(preferences.getAppLanguageTag()))

    private fun normalizeLang(tag: String): String =
        if (tag.lowercase() == "en") "en" else "pl"

    fun updateAppLanguage(tag: String) {
        val normalized = normalizeLang(tag)
        if (appLanguageTag.value == normalized) return

        appLanguageTag.value = normalized
        preferences.setAppLanguageTag(normalized)
        // Nie wywołujemy AppCompatDelegate - to robi MainActivity przez attachBaseContext + recreate()
    }

    // -----------------------
    // NOTIFICATIONS SETTINGS
    // -----------------------
    val notificationsEnabled = mutableStateOf(preferences.getNotificationsEnabled())
    val notificationHour = mutableIntStateOf(preferences.getNotificationHour())
    val notificationMinute = mutableIntStateOf(preferences.getNotificationMinute())

    fun setNotificationsEnabled(enabled: Boolean) {
        notificationsEnabled.value = enabled
        preferences.setNotificationsEnabled(enabled)
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        notificationHour.value = hour.coerceIn(0, 23)
        notificationMinute.value = minute.coerceIn(0, 59)
        preferences.setNotificationTime(notificationHour.value, notificationMinute.value)
    }

    // -----------------------
    // CATEGORIES
    // -----------------------
    fun loadCategories() {
        viewModelScope.launch {
            _categories.value = repository.getAllCategories()
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name))
            loadCategories()
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            loadCategories()
        }
    }

    // -----------------------
    // TASKS
    // -----------------------
    fun loadTasks(categoryId: Int) {
        viewModelScope.launch {
            _tasks.value = repository.getTasksByCategory(categoryId)
        }
    }

    fun addTask(categoryId: Int, content: String) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    categoryId = categoryId,
                    content = content,
                    active = true,
                    doneAt = null
                )
            )
            loadTasks(categoryId)
        }
    }

    fun deleteTask(categoryId: Int, task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            loadTasks(categoryId)
        }
    }

    // -----------------------
    // RANDOM / DONE
    // -----------------------
    fun pickRandomTask(categoryId: Int) {
        viewModelScope.launch {
            _randomTask.value = repository.getRandomTask(categoryId)
        }
    }

    fun markTaskAsDone(categoryId: Int, task: Task) {
        viewModelScope.launch {
            repository.markTaskAsInactive(task)
            loadTasks(categoryId)
        }
    }

    // -----------------------
    // RESTORE
    // -----------------------
    fun restoreTask(categoryId: Int, taskId: Int) {
        viewModelScope.launch {
            repository.markTaskAsActive(taskId)
            loadTasks(categoryId)
        }
    }

    fun restoreAllTasks(categoryId: Int) {
        viewModelScope.launch {
            repository.restoreAllTasks(categoryId)
            loadTasks(categoryId)
        }
    }
}
