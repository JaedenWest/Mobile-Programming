package com.geocamera.allegedlyacamerawrapper.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

//dao tells room to generate a real class that implements this
//interface is functions with no bodies
@Dao
interface PhotoDao {

    //for room to know it should take a photo and add it in
    // because the photo class is marked as an entity
    @Insert
    //suspend makes it do a coroutine so it doesn't freeze
    suspend fun insert(photo: Photo)
    //SQL select is get every column, from photos table, and do newest photos first
    @Query("SELECT * FROM photos ORDER BY timestamp DESC")
    fun getAllPhotos(): Flow<List<Photo>>
}