package com.todolist.ui.todoitemscreen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todolist.data.local.TodoListRepository
import com.todolist.domain.TodoEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
//loads one item for the detail screen and saves or deletes it
@HiltViewModel
class TodoDetailScreenViewModel @Inject constructor(
    private val repository: TodoListRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
//the id of the item being edited
    private val itemId: Int = checkNotNull(savedStateHandle["itemId"])
//the item being edited
    private val _uiState = MutableStateFlow<TodoEntity?>(null)
    val uiState: StateFlow<TodoEntity?> = _uiState.asStateFlow()
//loads the item when the screen opens
    init {
        loadItem()
    }

    private fun loadItem() {
        viewModelScope.launch {
            _uiState.value = repository.getItemById(itemId)
        }
    }

    fun updateTodoItemInRepository(todoItem: TodoEntity, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateTodoItem(todoItem)
            onComplete()
        }
    }

    fun deleteItem(id: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteItem(id)
            onComplete()
        }
    }
}
