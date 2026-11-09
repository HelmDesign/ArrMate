package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.repository.ArrRepository
import com.example.data.repository.InstanceRepository

class ArrMateApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val instanceRepository: InstanceRepository by lazy {
        InstanceRepository(database.instanceDao())
    }

    val arrRepository: ArrRepository by lazy {
        ArrRepository()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: ArrMateApp
            private set
    }
}
