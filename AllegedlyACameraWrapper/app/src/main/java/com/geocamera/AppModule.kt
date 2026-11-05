package com.geocamera

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.geocamera.allegedlyacamerawrapper.data.local.PhotoDao
import com.geocamera.allegedlyacamerawrapper.data.local.PhotoDatabase
import com.geocamera.allegedlyacamerawrapper.data.repository.PhotoRepository
import com.geocamera.allegedlyacamerawrapper.data.repository.PhotoRepositoryImpl
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    //creates the apps single room database
    @Provides
    @Singleton
    fun providePhotoDatabase(@ApplicationContext context: Context) : PhotoDatabase{
        return Room.databaseBuilder(
            context,
            PhotoDatabase::class.java,
            "photo_database"
        ).build()
    }
    //pulls the info from the database
    @Provides
    fun providePhotoDao(database: PhotoDatabase) : PhotoDao{
        return database.photoDao()
    }
    //creates the repository
    @Provides
    @Singleton
    fun providePhotoRepository(photoDao : PhotoDao) : PhotoRepository {
        return PhotoRepositoryImpl(photoDao)
    }
}