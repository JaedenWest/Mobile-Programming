package com.geocamera.allegedlyacamerawrapper.data.repository

import com.geocamera.allegedlyacamerawrapper.data.local.Photo
import kotlinx.coroutines.flow.Flow

//where the rest of the app goes to read or save photos

interface PhotoRepository {

    fun getAllPhotos(): Flow<List<Photo>>

    suspend fun addPhoto(photo: Photo)

}