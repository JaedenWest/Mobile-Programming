package com.lifesbudget
//Jaeden West
import android.app.Application
import com.lifesbudget.util.NotificationUtils
import com.lifesbudget.util.StatusAlarm
import dagger.hilt.android.HiltAndroidApp

// Tells Hilt to start up when the app launches so it can hand out our
// repositories and database to every screen
@HiltAndroidApp
class LifesBudgetApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationUtils.createNotificationChannel(this)
        StatusAlarm.schedule(this)
    }
}