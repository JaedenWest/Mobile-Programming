package com.lifesbudget.data.local
//Jaeden West
//this will have the SQL queries for getting data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lifesbudget.domain.Vehicle
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    //every vehicle that belongs to the user, newest year first
    //Flow is the list updates whenever vehicle is edited or added

    @Query("SELECT * FROM vehicles WHERE userId = :userId ORDER BY year DESC")
    fun getVehiclesByUser(userId: String): Flow<List<Vehicle>>

    //one vehicle, kept up to date (its odometer can change when a job is marked done)
    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun getVehicleFlow(id: Int): Flow<Vehicle?>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getVehicleById(id: Int): Vehicle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: Vehicle): Long

    @Update
    suspend fun updateVehicle(vehicle: Vehicle)

    @Delete
    suspend fun deleteVehicle(vehicle: Vehicle)
}