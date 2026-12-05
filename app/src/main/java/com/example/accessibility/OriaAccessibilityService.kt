package com.example.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Opt-in system bridge for explicit Oria actions such as Quick Settings,
 * notifications, recents, back and lock screen. It never reads window content.
 */
class OriaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    companion object {
        @Volatile
        private var instance: OriaAccessibilityService? = null

        const val ACTION_QUICK_SETTINGS = "quick_settings"
        const val ACTION_NOTIFICATIONS = "notifications"
        const val ACTION_RECENTS = "recents"
        const val ACTION_BACK = "back"
        const val ACTION_HOME = "home"
        const val ACTION_LOCK_SCREEN = "lock_screen"

        fun perform(action: String): Boolean {
            val service = instance ?: return false
            val globalAction = when (action) {
                ACTION_QUICK_SETTINGS -> GLOBAL_ACTION_QUICK_SETTINGS
                ACTION_NOTIFICATIONS -> GLOBAL_ACTION_NOTIFICATIONS
                ACTION_RECENTS -> GLOBAL_ACTION_RECENTS
                ACTION_BACK -> GLOBAL_ACTION_BACK
                ACTION_HOME -> GLOBAL_ACTION_HOME
                ACTION_LOCK_SCREEN -> if (android.os.Build.VERSION.SDK_INT >= 28) GLOBAL_ACTION_LOCK_SCREEN else return false
                else -> return false
            }
            return service.performGlobalAction(globalAction)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }
}
