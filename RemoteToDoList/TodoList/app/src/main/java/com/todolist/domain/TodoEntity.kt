package com.todolist.domain

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

//local room id
@Entity(tableName = "todo_items",
    indices = [Index(value = ["remoteId"], unique = true)])
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String = "",
    val isCompleted: Boolean = false,
    val dueDate: Long = 0L,
    val quantity: Int = 1,
    val userId: String = "",
    val remoteId: String = ""
)
