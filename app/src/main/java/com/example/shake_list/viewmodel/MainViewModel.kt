package com.example.shake_list.viewmodel

import android.app.Application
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

    private val repository = TaskRepository(application)
    private val shakePreferences = ShakePreferences(application)

    // -----------------------
    // STATE FLOWS
    // -----------------------
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    private val _randomTask = MutableStateFlow<Task?>(null)
    val randomTask: StateFlow<Task?> = _randomTask

    private val _currentCategoryId = MutableStateFlow<Int?>(null)
    val currentCategoryId = _currentCategoryId

    private val _shakeThreshold = MutableStateFlow(shakePreferences.getShakeThreshold())
    val shakeThreshold: StateFlow<Float> = _shakeThreshold

    // -----------------------
    // CATEGORY FUNCTIONS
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
    // TASK FUNCTIONS
    // -----------------------
    fun loadTasks(categoryId: Int) {
        viewModelScope.launch {
            _tasks.value = repository.getTasksByCategory(categoryId)
        }
    }

    fun addTask(categoryId: Int, content: String) {
        viewModelScope.launch {
            repository.insertTask(Task(categoryId = categoryId, content = content))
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
    // RANDOM TASK FUNCTIONS
    // -----------------------
    fun pickRandomTask(categoryId: Int) {
        viewModelScope.launch {
            _randomTask.value = repository.getRandomTask(categoryId)
        }
    }

    fun markRandomTaskAsInactive(categoryId: Int) {
        viewModelScope.launch {
            _randomTask.value?.let {
                repository.markTaskAsInactive(it)
            }
            pickRandomTask(categoryId)
            loadTasks(categoryId)
        }
    }

    fun setCurrentCategory(id: Int) {
        _currentCategoryId.value = id
    }

    // -----------------------
    // SHAKE PREFERENCES
    // -----------------------
    fun setShakeThreshold(threshold: Float) {
        shakePreferences.setShakeThreshold(threshold)
        _shakeThreshold.value = threshold
    }
}