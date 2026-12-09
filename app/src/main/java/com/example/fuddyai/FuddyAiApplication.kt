package com.example.fuddyai

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Initializes Firebase and installs the variant-appropriate App Check provider before any AI calls.
 */
class FuddyAiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        AppCheckInitializer.install()
    }
}
