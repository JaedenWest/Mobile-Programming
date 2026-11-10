package com.lifesbudget

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Tells Hilt to start up when the app launches so it can hand out our
// repositories and database to every screen (same as GroceryListApplication)
@HiltAndroidApp
class LifesBudgetApplication : Application()
