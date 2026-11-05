package com.geocamera.allegedlyacamerawrapper.data.repository

import com.geocamera.allegedlyacamerawrapper.data.local.Photo
import com.geocamera.allegedlyacamerawrapper.data.local.PhotoDao
import kotlinx.coroutines.flow.Flow


class PhotoRepositoryImpl(
    private val photoDao: PhotoDao
) : PhotoRepository
{
    override fun getAllPhotos(): Flow<List<Photo>> = photoDao.getAllPhotos()

    override suspend fun addPhoto(photo: Photo) = photoDao.insert(photo)
}