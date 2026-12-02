package com.todolist

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
//the apps application class , starts hilt so it can provide dependencies
@HiltAndroidApp
class TodoListApplication : Application()
