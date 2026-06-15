package com.example.data

import kotlinx.coroutines.flow.Flow

class DataRepository(
    private val groceryDao: GroceryDao,
    private val todoDao: TodoDao
) {
    // Groceries
    val allGroceries: Flow<List<GroceryItem>> = groceryDao.getAllGroceries()

    fun getGroceriesByMonth(monthKey: String): Flow<List<GroceryItem>> {
        return groceryDao.getGroceriesByMonth(monthKey)
    }

    fun getGroceriesByYear(yearKey: String): Flow<List<GroceryItem>> {
        return groceryDao.getGroceriesByYear(yearKey)
    }

    suspend fun insertGrocery(item: GroceryItem): Long {
        return groceryDao.insertGrocery(item)
    }

    suspend fun deleteGroceryById(id: Int) {
        groceryDao.deleteGroceryById(id)
    }

    // Tasks
    val allTasks: Flow<List<TodoTask>> = todoDao.getAllTasks()

    fun getTasksByDate(date: String): Flow<List<TodoTask>> {
        return todoDao.getTasksByDate(date)
    }

    fun getTasksByMonth(monthKey: String): Flow<List<TodoTask>> {
        return todoDao.getTasksByMonth(monthKey)
    }

    suspend fun insertTask(task: TodoTask): Long {
        return todoDao.insertTask(task)
    }

    suspend fun deleteTaskById(id: Int) {
        todoDao.deleteTaskById(id)
    }

    suspend fun updateTaskCompletion(id: Int, isCompleted: Boolean) {
        todoDao.updateTaskCompletion(id, isCompleted)
    }
}
