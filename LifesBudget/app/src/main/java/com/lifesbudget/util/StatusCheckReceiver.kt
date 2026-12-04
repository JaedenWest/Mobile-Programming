package com.lifesbudget.util
//Jaeden West
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lifesbudget.MainActivity
import com.lifesbudget.data.auth.AuthRepository
import com.lifesbudget.data.local.MaintenanceRepository
import com.lifesbudget.data.local.VehicleRepository
import com.lifesbudget.domain.MaintenanceStatus
import com.lifesbudget.domain.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
//runs once a day from statusalarm
//this checks every job and will send a notification listing anything that turned yellow or red
@AndroidEntryPoint
class StatusCheckReceiver : BroadcastReceiver() {
//because receivers dont have a constructor hilt fills these right before onreceive runs
    @Inject
    lateinit var authRepository: AuthRepository
    @Inject
    lateinit var vehicleRepository: VehicleRepository
    @Inject
    lateinit var maintenanceRepository: MaintenanceRepository

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                checkStatuses(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun checkStatuses(context: Context) {
        val userId = authRepository.getCurrentUserId() ?: return
        val vehicles = vehicleRepository.getVehiclesByUser(userId).first()
        val overdue = mutableListOf<String>()
        val dueSoon = mutableListOf<String>()

        for (vehicle in vehicles) {
            val currentMiles = MaintenanceStatus.estimatedMiles(vehicle)
            val items = maintenanceRepository.getItemsForVehicle(vehicle.id).first()

            for (item in items) {
                val status = MaintenanceStatus.statusFor(item, currentMiles).status
                val lastNotified = item.lastNotifiedStatus?.let { Status.valueOf(it) }

                if (status == Status.GOOD) {
                    if (lastNotified != null) {
                        maintenanceRepository.updateItem(item.copy(lastNotifiedStatus = null))
                    }
                } else if (lastNotified == null || status.ordinal < lastNotified.ordinal) {
                    val line = "${vehicle.make} ${vehicle.model}: ${item.name}"
                    if (status == Status.OVERDUE) {
                        overdue.add("🔴 $line is overdue")
                    } else {
                        dueSoon.add("🟡 $line is due soon")
                    }
                    maintenanceRepository.updateItem(item.copy(lastNotifiedStatus = status.name))
                }
            }
        }

        val alerts = overdue + dueSoon
        val color = if (overdue.isNotEmpty()) 0xFFE53935.toInt() else 0xFFFFC107.toInt()

        if (alerts.isEmpty()) return

        val title =
            if (alerts.size == 1) "1 job needs attention" else "${alerts.size} jobs need attention"
        NotificationUtils.showListNotification(
            context,
            STATUS_NOTIFICATION_ID,
            title,
            alerts,
            MainActivity::class.java,
            color
        )
    }

    companion object {
        const val STATUS_NOTIFICATION_ID = 0
    }
}