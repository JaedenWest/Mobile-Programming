package com.lifesbudget.util
//Jaeden West
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
//android clears all alarms on restart this resets the daily check
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Phone restarted, rescheduling daily check")
            StatusAlarm.schedule(context)
        }
    }
}