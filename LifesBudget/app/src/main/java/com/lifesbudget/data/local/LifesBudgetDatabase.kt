package com.lifesbudget.data.local
//Jaeden West

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lifesbudget.domain.MaintenanceItem
import com.lifesbudget.domain.ServiceRecord
import com.lifesbudget.domain.Vehicle

//this is the apps Room database, it will list the tables and allow access

@Database(
    entities = [Vehicle::class, MaintenanceItem::class, ServiceRecord::class],
    version = 5,
    exportSchema = false
)
abstract class LifesBudgetDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao

    abstract fun maintenanceDao(): MaintenanceDao

    abstract fun serviceRecordDao(): ServiceRecordDao
}
