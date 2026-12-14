package com.j2assistant.app

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.j2assistant.app.personality.PersonalityModule
import com.j2assistant.app.tools.ToolRegistry
import com.j2assistant.app.tools.builtins.DeviceControlsTool
import com.j2assistant.app.tools.builtins.QuickNotesTool
import com.j2assistant.app.tools.builtins.SensorsTool
import com.j2assistant.app.tools.builtins.WeatherTool

class J2Application : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "Initializing J-2 Neural Engine...")

        // 1. Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            
            // 2. Initialize Firebase App Check for secure API calls
            val firebaseAppCheck = FirebaseAppCheck.getInstance()
            firebaseAppCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
            Log.i(TAG, "Firebase and App Check secured successfully.")
        } catch (e: Exception) {
            Log.w(TAG, "Firebase initialization warning: ${e.message}")
        }

        // 3. Initialize Personality Module
        PersonalityModule.init(this)

        // 4. Register Modular Built-in Tools
        ToolRegistry.registerTool(DeviceControlsTool(this))
        ToolRegistry.registerTool(SensorsTool(this))
        ToolRegistry.registerTool(WeatherTool())
        ToolRegistry.registerTool(QuickNotesTool(this))
        Log.i(TAG, "J-2 Core Subroutines loaded. Active tools: ${ToolRegistry.getAllTools().size}")
    }

    companion object {
        private const val TAG = "J2Application"
    }
}
