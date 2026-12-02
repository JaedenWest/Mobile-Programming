package com.todolist.data.remote

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.todolist.domain.TodoEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

sealed class RemoteChange {
    data class Upsert(val item: TodoEntity) : RemoteChange()
    data class Removed(val remoteId: String) : RemoteChange()
}

//handles the reads and writes to firestore for todo items
@Singleton
class TodoRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun getUserCollection(userId: String): CollectionReference {
        return firestore.collection("users").document(userId).collection("todo_items")
    }

    suspend fun uploadItem(item: TodoEntity) {
        if (item.userId.isBlank() || item.remoteId.isBlank()) return
        try {
            getUserCollection(item.userId).document(item.remoteId).set(item.toMap()).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteItem(userId: String, remoteId: String) {
        if (userId.isBlank() || remoteId.isBlank()) return
        try {
            getUserCollection(userId).document(remoteId).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun listenToItems(userId: String): Flow<List<RemoteChange>> = callbackFlow {
        val registration = getUserCollection(userId).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val changes = snapshot.documentChanges.map { change ->
                when (change.type) {
                    DocumentChange.Type.REMOVED -> RemoteChange.Removed(change.document.id)
                    else -> RemoteChange.Upsert(change.document.toTodoEntity(userId))
                }
            }
            trySend(changes)
        }
        awaitClose { registration.remove() }
    }

    private fun TodoEntity.toMap(): Map<String, Any> = mapOf(
        "title" to title,
        "content" to content,
        "isCompleted" to isCompleted,
        "dueDate" to dueDate,
        "quantity" to quantity,
        "userId" to userId
    )

    private fun DocumentSnapshot.toTodoEntity(userId: String): TodoEntity = TodoEntity(
        title = get("title") as? String ?: "",
        content = get("content") as? String ?: "",
        isCompleted = get("isCompleted") as? Boolean ?: false,
        dueDate = (get("dueDate") as? Number)?.toLong() ?: 0L,
        quantity = (get("quantity") as? Number)?.toInt() ?: 1,
        userId = userId,
        remoteId = id
    )
}