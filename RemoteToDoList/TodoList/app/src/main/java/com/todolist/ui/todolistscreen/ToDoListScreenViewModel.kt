package com.todolist.ui.todolistscreen

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.todolist.data.auth.AuthRepository
import com.todolist.data.local.TodoListRepository
import com.todolist.domain.TodoEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
//holds the main list for the logged in user and handles actions
@HiltViewModel
class ToDoListScreenViewModel @Inject constructor(
    private val repository: TodoListRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId: String = authRepository.getCurrentUserId() ?: ""
    val todoListItems: LiveData<List<TodoEntity>> = repository.getTodoList(userId).asLiveData()

    fun insertTodoItemToRepository(title: String) {
        viewModelScope.launch {
            val todoItem = TodoEntity(
                id = 0,
                title = title,
                content = "",
                isCompleted = false,
                dueDate = 0L,
                userId = userId,
                remoteId = UUID. randomUUID().toString()
            )
            Log.d("ListScreenVM", "Item Inserted ${todoItem.title}")
            repository.insertTodoItem(todoItem)
        }
    }

    fun toggleTaskCompleted(todoItem: TodoEntity) {
        viewModelScope.launch {
            repository.updateTodoItem(todoItem.copy(isCompleted = !todoItem.isCompleted))
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.deleteCompletedItems(userId)
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            authRepository.logout(context)
        }
    }
}
