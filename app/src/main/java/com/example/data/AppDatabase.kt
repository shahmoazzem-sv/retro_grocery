package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items ORDER BY date DESC, id DESC")
    fun getAllGroceries(): Flow<List<GroceryItem>>

    @Query("SELECT * FROM grocery_items WHERE monthKey = :monthKey ORDER BY date DESC, id DESC")
    fun getGroceriesByMonth(monthKey: String): Flow<List<GroceryItem>>

    @Query("SELECT * FROM grocery_items WHERE yearKey = :yearKey ORDER BY date DESC, id DESC")
    fun getGroceriesByYear(yearKey: String): Flow<List<GroceryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrocery(item: GroceryItem): Long

    @Query("DELETE FROM grocery_items WHERE id = :id")
    suspend fun deleteGroceryById(id: Int)

    @Query("DELETE FROM grocery_items")
    suspend fun deleteAllGroceries()
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_tasks ORDER BY date DESC, id DESC")
    fun getAllTasks(): Flow<List<TodoTask>>

    @Query("SELECT * FROM todo_tasks WHERE date = :date ORDER BY id DESC")
    fun getTasksByDate(date: String): Flow<List<TodoTask>>

    @Query("SELECT * FROM todo_tasks WHERE monthKey = :monthKey ORDER BY date DESC, id DESC")
    fun getTasksByMonth(monthKey: String): Flow<List<TodoTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TodoTask): Long

    @Query("DELETE FROM todo_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Query("UPDATE todo_tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateTaskCompletion(id: Int, isCompleted: Boolean)

    @Query("DELETE FROM todo_tasks")
    suspend fun deleteAllTasks()
}

@Database(entities = [GroceryItem::class, TodoTask::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groceryDao(): GroceryDao
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "retro_grocer_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
