package com.lifesbudget
//Jaeden West
import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.auth.AuthRepositoryImpl
import com.lifesbudget.data.local.LifesBudgetDatabase
import com.lifesbudget.data.local.MaintenanceDao
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.ServiceRecordDao
import com.lifesbudget.data.local.ServiceRecordRepository
import com.lifesbudget.data.local.VehicleDao
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.data.remote.NhtsaApi
import com.lifesbudget.data.remote.VehicleInfoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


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

    //pulls maintenance dao from database
    @Provides
    fun provideMaintenanceDao(database: LifesBudgetDatabase): MaintenanceDao {
        return database.maintenanceDao()
    }

    //creates the maintenance repository wrapping
    @Provides
    @Singleton
    fun provideMaintenanceRepository(maintenanceDao: MaintenanceDao): MaintenanceRepository {
        return MaintenanceRepository(maintenanceDao)
    }

    @Provides
    fun provideServiceRecordDao(database: LifesBudgetDatabase): ServiceRecordDao {
        return database.serviceRecordDao()
    }

    @Provides
    @Singleton
    fun providesServiceRecordRepository(serviceRecordDao: ServiceRecordDao): ServiceRecordRepository {
        return ServiceRecordRepository(serviceRecordDao)
    }

    //online data(NHTSA API)

    @Provides
    @Singleton
    fun provideNhtsaApi(): NhtsaApi {
        return Retrofit.Builder()
            .baseUrl(NhtsaApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NhtsaApi::class.java)
    }

    @Provides
    @Singleton
    fun provideVehicleInfoRepository(nhtsaApi: NhtsaApi): VehicleInfoRepository {
        return VehicleInfoRepository(nhtsaApi)
    }
}
