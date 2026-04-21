package com.shinki.store

import android.app.Application
import com.shinki.store.data.AppDatabase
import com.shinki.store.data.DatabaseSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShinkiApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch(Dispatchers.IO) {
            DatabaseSeeder.seedIfEmpty(database)
        }
    }
}
