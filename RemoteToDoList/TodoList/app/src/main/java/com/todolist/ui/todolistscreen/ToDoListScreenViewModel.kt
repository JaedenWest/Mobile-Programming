package com.todolist.ui.todolistscreen

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todolist.data.auth.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import com.todolist.data.local.TodoListRepository
import com.todolist.domain.TodoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.util.UUID

@HiltViewModel
class ToDoListScreenViewModel @Inject constructor(
    private val repository: TodoListRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId: String = authRepository.getCurrentUserId() ?: ""

    val todoListItems: StateFlow<List<TodoEntity>> = repository.getTodoList(userId)
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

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
