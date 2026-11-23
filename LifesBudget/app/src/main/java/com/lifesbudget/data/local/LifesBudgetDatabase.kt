package com.lifesbudget.data.local


import androidx.room.Database
import androidx.room.RoomDatabase
import com.lifesbudget.domain.Vehicle
import com.lifesbudget.domain.MaintenanceItem

//this is the apps Room database, it will list the tables and allow access

@Database(entities = [Vehicle::class, MaintenanceItem::class], version = 2, exportSchema = false)
abstract class LifesBudgetDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao

    abstract fun maintenanceDao(): MaintenanceDao
}
