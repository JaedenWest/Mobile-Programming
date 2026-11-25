package com.lifesbudget.data.local

import android.util.Log
import com.lifesbudget.domain.MaintenanceItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class MaintenanceRepository @Inject constructor(
    private val maintenanceDao: MaintenanceDao
){

    fun getItemsForUser(userId: String): Flow<List<MaintenanceItem>> {
        return maintenanceDao.getItemsForUser(userId)
    }
    fun getItemsForVehicle(vehicleId: Int): Flow<List<MaintenanceItem>> {
        return maintenanceDao.getItemsForVehicle(vehicleId)
    }

    suspend fun getItemById(id: Int): MaintenanceItem? {
        return maintenanceDao.getItemById(id)
    }
    suspend fun insertItem(maintenanceItem: MaintenanceItem): Long {
        Log.d(
            "MaintenanceRepository", "Item Inserted: " +
                    "${maintenanceItem.name} for vehicle ${maintenanceItem.vehicleId}"
        )
        return maintenanceDao.insertItem(maintenanceItem)
    }
    suspend fun insertItems(maintenanceItems: List<MaintenanceItem>) {
        Log.d("MaintenanceRepository", "Items Inserted: " +
                "${maintenanceItems.size} jobs - " + maintenanceItems.joinToString {it.name}
        )
        maintenanceDao.insertItems(maintenanceItems)
    }

    suspend fun updateItem(maintenanceItem: MaintenanceItem) {
        maintenanceDao.updateItem(maintenanceItem)
    }
    suspend fun deleteItem(maintenanceItem: MaintenanceItem) {
        maintenanceDao.deleteItem(maintenanceItem)
    }
}
