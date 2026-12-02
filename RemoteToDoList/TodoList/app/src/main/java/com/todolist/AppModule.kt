package com.todolist

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.todolist.data.auth.AuthRepository
import com.todolist.data.auth.AuthRepositoryImpl
import com.todolist.data.local.TodoListDao
import com.todolist.data.local.TodoListDatabase
import com.todolist.data.local.TodoListRepository
import com.todolist.data.remote.TodoRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Provides the Singleton instance of the Room TodoListDatabase.
    @Provides
    @Singleton
    fun provideTodoListDatabase(
        @ApplicationContext context: Context
    ): TodoListDatabase {
        return Room.databaseBuilder(
            context,
            TodoListDatabase::class.java,
            "todolist_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
//provides the single firebase auth instance used for loggin in
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }
//tells hilt to use authrepositoryimpl whenever an authrepository is requested
    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl
//provides the single firebasefirestore instance
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    /** Provides the TodoListDao instance from the database. */
    @Provides
    fun provideTodoListDao(database: TodoListDatabase): TodoListDao {
        return database.todoListDao()
    }

    /** Provides the Singleton TodoListRepository wrapping the DAO. */
    @Provides
    @Singleton
    fun provideTodoListRepository(todoListDao: TodoListDao, remoteDataSource: TodoRemoteDataSource): TodoListRepository {
        return TodoListRepository(todoListDao, remoteDataSource)
    }
}
