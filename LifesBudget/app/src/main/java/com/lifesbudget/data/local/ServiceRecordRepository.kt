package com.lifesbudget.data.local
//Jaeden West
import android.util.Log
import com.lifesbudget.domain.ServiceRecord
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ServiceRecordRepository @Inject constructor(
    private val serviceRecordDao: ServiceRecordDao
) {
    fun getRecordsForItem(itemId: Int): Flow<List<ServiceRecord>> {
        return serviceRecordDao.getRecordsForItem(itemId)
    }

    suspend fun insertRecord(serviceRecord: ServiceRecord): Long {
        Log.d(
            "ServiceRecordRepository",
            "Record Inserted: item ${serviceRecord.itemId} at ${serviceRecord.miles} mi"
        )
        return serviceRecordDao.insertRecord(serviceRecord)
    }

    suspend fun updateRecord(serviceRecord: ServiceRecord) {
        serviceRecordDao.updateRecord(serviceRecord)
    }

    suspend fun deleteRecord(serviceRecord: ServiceRecord) {
        serviceRecordDao.deleteRecord(serviceRecord)
    }

    fun getTireRecordsForVehicle(vehicleId: Int): Flow<List<ServiceRecord>> {
        return serviceRecordDao.getTireRecordsForVehicle(vehicleId)
    }
}
