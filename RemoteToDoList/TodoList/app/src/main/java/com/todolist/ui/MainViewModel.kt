package com.todolist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todolist.data.auth.AuthRepository
import com.todolist.data.local.TodoListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

//viewmodel that tracks who is logged in
@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val todoListRepository: TodoListRepository
) : ViewModel() {

    val currentUserId: StateFlow<String?> = authRepository.currentUserId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = authRepository.getCurrentUserId()
        )

    init {
        viewModelScope.launch {
            authRepository.currentUserId.collectLatest { userId ->
                if(userId != null) {
                    todoListRepository.syncFromRemote(userId)
                }
            }
        }
    }
}