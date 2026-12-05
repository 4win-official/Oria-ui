package com.example.data.model

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

object SystemCapabilities {
    fun accessibilityEnabled(context: Context): Boolean = enabledServices(
        context,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ).contains(ComponentName(context, "com.example.accessibility.OriaAccessibilityService").flattenToString())

    fun notificationListenerEnabled(context: Context): Boolean = enabledServices(
        context,
        Settings.Secure.ENABLED_NOTIFICATION_LISTENERS
    ).contains("${context.packageName}/com.example.notification.OriaNotificationListenerService")

    fun overlayEnabled(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun writeSettingsEnabled(context: Context): Boolean = Settings.System.canWrite(context)

    fun notificationPolicyEnabled(context: Context): Boolean =
        context.getSystemService(android.app.NotificationManager::class.java)
            ?.isNotificationPolicyAccessGranted == true

    private fun enabledServices(context: Context, setting: String): Set<String> =
        Settings.Secure.getString(context.contentResolver, setting)
            ?.split(':')
            ?.filter(String::isNotBlank)
            ?.toSet()
            ?: emptySet()
}
