package com.lifesbudget.domain
//Jaeden West
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

//links each item to a vehicle, a way to find each specific vehicles data
@Entity(
    tableName = "maintenance_items", foreignKeys = [
        ForeignKey(
            entity = Vehicle::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    //this speeds up finding one job's history
    indices = [Index("vehicleId")]
)
data class MaintenanceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val vehicleId: Int,
    val name: String,
    //set interval to null if the job is not tracked by miles like batteries
    val intervalMiles: Int?,
    //set interval to null if the job is not tracked by time like brake pads
    val intervalMonths: Int?,
    val lastDoneMiles: Int,
    val lastDoneDate: Long,
    val lastNotifiedStatus: String? = null

)