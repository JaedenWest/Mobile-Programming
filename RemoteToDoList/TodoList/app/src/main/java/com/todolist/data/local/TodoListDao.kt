package com.todolist.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.todolist.domain.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoListDao {

    @Query("SELECT * FROM todo_items WHERE userId = :userId ORDER BY isCompleted ASC, dueDate ASC, id DESC")
    fun getAllTodoListItems(userId: String): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getItemById(id: Int): TodoEntity?

    @Query("SELECT * FROM todo_items WHERE id = :id")
    fun getItemByIdFlow(id: Int): Flow<TodoEntity?>


    @Query("SELECT * FROM todo_items WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getItemByRemoteId(remoteId: String): TodoEntity?

    @Query("DELETE FROM todo_items WHERE remoteId = :remoteId")
    suspend fun deleteByRemoteId(remoteId: String)

    @Query("SELECT * FROM todo_items WHERE isCompleted = 0 ORDER BY dueDate ASC, id DESC")
    fun getIncompleteTodoListItems(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todo_items WHERE userId = :userId AND isCompleted = 1")
    suspend fun getCompletedItems(userId: String): List<TodoEntity>

    @Query("DELETE FROM todo_items WHERE userId = :userId AND isCompleted = 1")
    suspend fun deleteCompletedItems(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodoItem(item: TodoEntity): Long

    @Update
    suspend fun updateTodoItem(item: TodoEntity)

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteTodoItem(id: Int)

}

@Database(entities = [TodoEntity::class], version = 3, exportSchema = false)
abstract class TodoListDatabase: RoomDatabase(){
    abstract fun todoListDao(): TodoListDao
}
