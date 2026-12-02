package com.todolist.data.auth

import android.content.Context
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
//defines the login actions the app needs
interface AuthRepository {
    val currentUserId: Flow<String?>
    //returns the logged in userid or null
    fun getCurrentUserId(): String?
    //logs in with an account
    suspend fun login(email: String, pass: String): Result<FirebaseUser?>
    //signs up for an account
    suspend fun signUp(email: String, pass: String): Result<FirebaseUser?>
    //logs out of the account
    suspend fun logout(context: Context)
}
