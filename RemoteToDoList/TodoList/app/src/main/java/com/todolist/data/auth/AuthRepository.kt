package com.todolist.data.auth

import android.content.Context
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUserId: Flow<String?>
    fun getCurrentUserId(): String?
    suspend fun login(email: String, pass: String): Result<FirebaseUser?>
    suspend fun signUp(email: String, pass: String): Result<FirebaseUser?>
    suspend fun logout(context: Context)
}
