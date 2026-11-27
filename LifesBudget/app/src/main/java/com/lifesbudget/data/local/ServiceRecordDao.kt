package com.lifesbudget.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.lifesbudget.domain.ServiceRecord
import kotlinx.coroutines.flow.Flow


@Dao
interface ServiceRecordDao {

    //one jobs history
    @Query("SELECT * FROM service_records WHERE itemId = :itemId ORDER BY date DESC")
    fun getRecordsForItem(itemId: Int): Flow<List<ServiceRecord>>

    @Insert
    suspend fun insertRecord(serviceRecord: ServiceRecord): Long

    @Update
    suspend fun updateRecord(serviceRecord: ServiceRecord)

    @Delete
    suspend fun deleteRecord(serviceRecord: ServiceRecord)
}
