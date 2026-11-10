package com.lifesbudget

import com.google.firebase.auth.FirebaseAuth
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.auth.AuthRepositoryImpl
import com.lifesbudget.data.local.LifesBudgetDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.content.Context
import androidx.room.Room
import com.lifesbudget.data.local.VehicleDao
import com.lifesbudget.data.local.VehicleRepository
import dagger.hilt.android.qualifiers.ApplicationContext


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

    //local Data
    @Provides
    @Singleton
    fun provideLifesBudgetDatabase(
        @ApplicationContext context: Context
    ): LifesBudgetDatabase {
        return Room.databaseBuilder(
            context,
            LifesBudgetDatabase::class.java,
            "lifesbudget_database"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    //pulls vehicle dao from database
    @Provides
    fun provideVehicleDao(database: LifesBudgetDatabase): VehicleDao {
        return database.vehicleDao()
    }

    //creates the vehicles repository wrapping
    @Provides
    @Singleton
    fun provideVehicleRepository(vehicleDao: VehicleDao): VehicleRepository {
        return VehicleRepository(vehicleDao)
    }
}
