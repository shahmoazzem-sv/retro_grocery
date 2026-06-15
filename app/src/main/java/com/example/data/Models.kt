package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val price: Double,
    val date: String, // format: "YYYY-MM-DD"
    val monthKey: String, // format: "YYYY-MM"
    val yearKey: String // format: "YYYY"
)

@Entity(tableName = "todo_tasks")
data class TodoTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskText: String,
    val date: String, // format: "YYYY-MM-DD"
    val monthKey: String, // format: "YYYY-MM"
    val isCompleted: Boolean = false
)
