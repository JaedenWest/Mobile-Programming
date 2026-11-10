package com.lifesbudget

import com.google.firebase.auth.FirebaseAuth
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.auth.AuthRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


// The Room database and vehicle repository will be added here in step 2.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // when something asks for an AuthRepository, give it the Firebase version
    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    // the single FirebaseAuth instance for the whole app
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }
}
