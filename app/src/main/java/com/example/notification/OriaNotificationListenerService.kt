package com.example.notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.model.NotificationItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Opt-in bridge for reading and dismissing posted notifications in Oria UI. */
class OriaNotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) = Unit
    override fun onNotificationRemoved(sbn: StatusBarNotification) = Unit

    companion object {
        @Volatile
        private var instance: OriaNotificationListenerService? = null

        fun snapshot(): List<NotificationItem> = instance?.activeNotifications
            ?.mapNotNull { sbn ->
                val extras = sbn.notification.extras ?: return@mapNotNull null
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val message = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                if (title.isBlank() && message.isBlank()) return@mapNotNull null
                val appName = runCatching {
                    val appInfo = instance!!.packageManager.getApplicationInfo(sbn.packageName, 0)
                    instance!!.packageManager.getApplicationLabel(appInfo).toString()
                }.getOrDefault(sbn.packageName)
                NotificationItem(
                    id = "system:${sbn.key}",
                    title = title.ifBlank { appName },
                    message = message,
                    appName = appName,
                    packageName = sbn.packageName,
                    time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sbn.postTime)),
                    isPriority = sbn.notification.priority >= 1,
                    category = sbn.notification.category ?: "System"
                )
            }
            .orEmpty()
            .take(50)

        fun dismiss(key: String): Boolean = runCatching {
            instance?.cancelNotification(key.removePrefix("system:"))
            true
        }.getOrDefault(false)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
        super.onListenerDisconnected()
    }
}
