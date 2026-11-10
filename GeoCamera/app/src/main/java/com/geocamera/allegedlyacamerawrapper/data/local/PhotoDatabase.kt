package com.geocamera.allegedlyacamerawrapper.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

//holds the photos table and gives access to its dao


@Database(entities = [Photo::class], version = 1, exportSchema = false)
abstract class PhotoDatabase : RoomDatabase() {
    //return the dao for reading and writing photos in
    abstract fun photoDao(): PhotoDao
}
