package com.lifesbudget.domain
//Jaeden West
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

//each record belongs to one job, if the job gets deleted its history is deleted too
@Entity(
    tableName = "service_records", foreignKeys = [

        ForeignKey(
            entity = MaintenanceItem::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    //this speeds up finding all the items for the vehicle
    indices = [Index("itemId")]
)
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: Int,
    val miles: Int,
    val date: Long,
    val cost: Double?
)

