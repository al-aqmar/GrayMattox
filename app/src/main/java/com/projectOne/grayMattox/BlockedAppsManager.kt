package com.projectOne.grayMattox

import android.content.Context

object BlockedAppsManager {

    private const val PREFS_NAME = "blocked_apps_prefs"
    private const val KEY_BLOCKED = "blocked_apps"

    fun getBlockedApps(context: Context): MutableSet<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_BLOCKED, emptySet())!!.toMutableSet()
    }

    fun saveBlockedApps(context: Context, blockedApps: Set<String>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putStringSet(KEY_BLOCKED, blockedApps)
            .apply()
    }

    fun blockApp(context: Context, packageName: String) {
        val current = getBlockedApps(context)
        current.add(packageName)
        saveBlockedApps(context, current)
    }

    fun unblockApp(context: Context, packageName: String) {
        val current = getBlockedApps(context)
        current.remove(packageName)
        saveBlockedApps(context, current)
    }

    fun isBlocked(context: Context, packageName: String): Boolean {
        return getBlockedApps(context).contains(packageName)
    }
}