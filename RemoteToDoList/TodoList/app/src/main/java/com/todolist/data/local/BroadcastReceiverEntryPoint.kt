package com.todolist.data.local

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

//lets the notification broadcast receiver get the repository from hilt
@EntryPoint
@InstallIn(SingletonComponent::class)
interface BroadcastReceiverEntryPoint {
    //returns the apps single todolistrepository
    fun getMyRepository(): TodoListRepository
}