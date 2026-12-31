package com.arista.app

import android.app.Application
import com.arista.app.data.ScanRepository
import com.arista.app.data.local.ScanDatabase
import com.arista.app.util.LanguageManager

class AristaApp : Application() {

    val database: ScanDatabase by lazy { ScanDatabase.getInstance(this) }
    val repository: ScanRepository by lazy { ScanRepository(this, database.scanDao()) }

    override fun onCreate() {
        super.onCreate()
        LanguageManager.applyInitialLocaleIfNeeded(this)
    }
}
