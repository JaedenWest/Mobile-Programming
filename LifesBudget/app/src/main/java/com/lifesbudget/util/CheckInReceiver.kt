package com.lifesbudget.util
//Jaeden West
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.RequiresPermission
import com.lifesbudget.MainActivity
//runs when the 30 day check in alarm goes off and it shows a notification
class CheckInReceiver : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        val vehicleId = intent.getIntExtra("vehicleId", 0)
        val vehicleName = intent.getStringExtra("vehicleName") ?: "vehicle"
        Log.d("CheckInReceiver", "Check-in alarm for vehicle $vehicleId")

        NotificationUtils.showSimpleNotification(
            context,
            vehicleId,
            "Mileage check-in",
            "It's been a month since you added your $vehicleName. Tap to check your miles.",
            MainActivity::class.java
        )
    }
}