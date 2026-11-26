package com.lifesbudget.domain

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

//each record belongs to one job, if the job gets deleted the history goes to
@Entity(tableName = "service_records", foreignKeys = [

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

