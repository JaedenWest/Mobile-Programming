package com.lifesbudget.data.local

//this will have the SQL queries for getting data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.lifesbudget.domain.MaintenanceItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {

    //every vehicle that belongs to the user, newest year first
    //Flow is the list updates whenever vehicle is edited or added


    @Query(
        "SELECT maintenance_items.* FROM maintenance_items " +
        "JOIN vehicles ON maintenance_items.vehicleId = vehicles.id " +
        "WHERE vehicles.userId = :userId"
    )
    fun getItemsForUser(userId: String): Flow<List<MaintenanceItem>>

    @Query("SELECT * FROM maintenance_items WHERE vehicleId = :vehicleId ORDER BY name")
    fun getItemsForVehicle(vehicleId: Int): Flow<List<MaintenanceItem>>

    //one job, kept up to date (the job screen redraws when it's marked done)
    @Query("SELECT * FROM maintenance_items WHERE id = :id")
    fun getItemFlow(id: Int): Flow<MaintenanceItem?>

    @Query("SELECT * FROM maintenance_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Int): MaintenanceItem?

    @Insert
    suspend fun insertItem(maintenanceItem: MaintenanceItem): Long

    @Insert
    suspend fun insertItems(maintenanceItems: List<MaintenanceItem>)

    @Update
    suspend fun updateItem(maintenanceItem: MaintenanceItem)

    @Delete
    suspend fun deleteItem(maintenanceItem: MaintenanceItem)
}
