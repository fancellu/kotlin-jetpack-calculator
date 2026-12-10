package com.felstar.calculator

import android.app.Application

class CalculatorApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Apply the theme before any activity is created, avoiding a light-to-dark recreate on launch.
        ThemePrefs.applySaved(this)
    }
}
