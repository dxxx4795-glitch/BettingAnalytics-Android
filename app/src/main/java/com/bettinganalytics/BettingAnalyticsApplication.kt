package com.bettinganalytics

import android.app.Application
import com.bettinganalytics.di.appModule
import com.google.firebase.FirebaseApp
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class BettingAnalyticsApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Initialize Koin
        startKoin {
            androidLogger()
            androidContext(this@BettingAnalyticsApplication)
            modules(appModule)
        }
    }
}
