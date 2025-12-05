package com.example.architectures_sample.util

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "task_management_prefs",
        Context.MODE_PRIVATE
    )
    
    fun hasSeenOnboarding(): Boolean {
        return prefs.getBoolean("has_seen_onboarding", false)
    }
    
    fun setHasSeenOnboarding(hasSeen: Boolean) {
        prefs.edit().putBoolean("has_seen_onboarding", hasSeen).apply()
    }
    
    fun isDarkTheme(): Boolean {
        return prefs.getBoolean("dark_theme", false)
    }
    
    fun setDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean("dark_theme", isDark).apply()
    }
    
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }
}


