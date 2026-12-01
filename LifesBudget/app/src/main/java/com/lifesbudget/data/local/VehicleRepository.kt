package com.lifesbudget.data.local
//Jaeden West
//this is the doorway for the viewmodels

import android.util.Log
import com.lifesbudget.domain.Vehicle
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class VehicleRepository @Inject constructor(
    private val vehicleDao: VehicleDao
) {
    fun getVehiclesByUser(userId: String): Flow<List<Vehicle>> {
        return vehicleDao.getVehiclesByUser(userId)
    }

    suspend fun getVehicleById(id: Int): Vehicle? {
        return vehicleDao.getVehicleById(id)
    }

    fun getVehicleFlow(id: Int): Flow<Vehicle?> {
        return vehicleDao.getVehicleFlow(id)
    }

    suspend fun insertVehicle(vehicle: Vehicle): Long {
        Log.d(
            "VehicleRepository", "Vehicle Inserted: " +
                    "${vehicle.year} ${vehicle.make} ${vehicle.model} "
        )
        return vehicleDao.insertVehicle(vehicle)
    }

    suspend fun updateVehicle(vehicle: Vehicle) {
        vehicleDao.updateVehicle(vehicle)
    }

    suspend fun deleteVehicle(vehicle: Vehicle) {
        vehicleDao.deleteVehicle(vehicle)
    }
}