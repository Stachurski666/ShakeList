package com.example.shake_list.data.repository


import com.example.shake_list.data.model.Category
import com.example.shake_list.data.db.CategoryDao

class CategoryRepository(private val dao: CategoryDao) {

    suspend fun addCategory(category: Category) {
        dao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        dao.deleteCategory(category)
    }

    suspend fun getAllCategories(): List<Category> {
        return dao.getAllCategories()
    }
}
