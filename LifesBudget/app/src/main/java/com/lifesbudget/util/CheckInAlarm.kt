package com.lifesbudget.util
//Jaeden West
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.lifesbudget.domain.MaintenanceStatus
//one time reminder after 30 days to get the most updated odometer
object CheckInAlarm {

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private const val DELAY_MS = MaintenanceStatus.CHECK_IN_DAYS * DAY_MS

    fun schedule(context: Context, vehicleId: Int, vehicleName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + DELAY_MS,
            pendingIntent(context, vehicleId, vehicleName)
        )
    }

    fun cancel(context: Context, vehicleId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, vehicleId, ""))
    }

    private fun pendingIntent(
        context: Context,
        vehicleId: Int,
        vehicleName: String
    ): PendingIntent {
        val intent = Intent(context, CheckInReceiver::class.java).apply {
            putExtra("vehicleId", vehicleId)
            putExtra("vehicleName", vehicleName)
        }
        return PendingIntent.getBroadcast(
            context,
            vehicleId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}