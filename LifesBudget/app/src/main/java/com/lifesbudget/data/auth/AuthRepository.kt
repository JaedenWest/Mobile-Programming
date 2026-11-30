//Jaeden West
package com.lifesbudget.data.auth

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

// The list of things the rest of the app can ask the login system to do.
// Screens only talk to this interface, never to Firebase directly.
interface AuthRepository {
    val currentUserId: Flow<String?>
    fun getCurrentUserId(): String?
    suspend fun login(email: String, pass: String): Result<FirebaseUser?>
    suspend fun signUp(email: String, pass: String): Result<FirebaseUser?>
    suspend fun logout()
}
