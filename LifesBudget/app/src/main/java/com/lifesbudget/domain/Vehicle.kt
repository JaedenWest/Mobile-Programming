package com.lifesbudget.domain
//Jaeden West
//this is for the vehicles table,
// it's going to tie the userid with each car to the owner

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val year: Int,
    val make: String,
    val model: String,
    val bodyType: String,
    val odometer: Int,
    val odometerDate: Long,
    val milesPerMonth: Int,
    val addedDate: Long = System.currentTimeMillis(),
    val checkInDone: Boolean = false
)