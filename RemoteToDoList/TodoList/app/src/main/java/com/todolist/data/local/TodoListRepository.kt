package com.todolist.data.local

import android.util.Log
import com.todolist.data.remote.RemoteChange
import com.todolist.data.remote.TodoRemoteDataSource
import com.todolist.domain.TodoEntity
import kotlinx.coroutines.flow.Flow
//single source of data for the app
// every change is saved locally first and then pushed to firebase
class TodoListRepository(
    private val todoListDao: TodoListDao,
    private val remoteDataSource: TodoRemoteDataSource) {

    fun getTodoList(userId: String): Flow<List<TodoEntity>> = todoListDao.getAllTodoListItems(userId)
    /** Fetches a single task item by its unique ID. */
    suspend fun getItemById(id: Int): TodoEntity? = todoListDao.getItemById(id)

    /** Inserts a new task item into the database. */
    suspend fun insertTodoItem(item: TodoEntity) {
        todoListDao.insertTodoItem(item)
        remoteDataSource.uploadItem(item)
        Log.d("Repository", "Item Inserted: ${item.title}")
    }

    /** Updates an existing task item in the database. */
    suspend fun updateTodoItem(item: TodoEntity) {
        todoListDao.updateTodoItem(item)
        remoteDataSource.uploadItem(item)
    }

    /** Deletes a task item by its ID. */
    suspend fun deleteItem(id: Int) {
        val item = todoListDao.getItemById(id) ?: return
        todoListDao.deleteTodoItem(id)
        remoteDataSource.deleteItem(item.userId, item.remoteId)
    }

    /** Deletes all completed tasks from the database. */
    suspend fun deleteCompletedItems(userId: String) {
        val completed = todoListDao.getCompletedItems(userId)
        todoListDao.deleteCompletedItems(userId)
        completed.forEach { remoteDataSource.deleteItem(userId, it.remoteId)}
    }

    suspend fun syncFromRemote(userId: String) {
        remoteDataSource.listenToItems(userId).collect { changes ->
            changes.forEach { change ->
                when(change) {
                    is RemoteChange.Upsert -> {
                        val existing = todoListDao.getItemByRemoteId(change.item.remoteId)
                        if(existing == null) {
                            todoListDao.insertTodoItem(change.item)
                        } else {
                            val updated = change.item.copy(id = existing.id)
                            if(updated != existing) {
                                todoListDao.updateTodoItem(updated)
                            }
                        }
                    }
                    is RemoteChange.Removed -> todoListDao.deleteByRemoteId(change.remoteId)
                }
            }
        }
    }
}
