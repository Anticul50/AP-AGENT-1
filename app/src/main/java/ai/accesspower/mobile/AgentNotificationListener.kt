package ai.accesspower.mobile

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

// Local, on-demand view of active notifications. No history, message bodies or network calls.
class AgentNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() { current = this }
    override fun onListenerDisconnected() { if (current === this) current = null }
    override fun onDestroy() { if (current === this) current = null; super.onDestroy() }

    private fun eligible(sbn: StatusBarNotification): Boolean {
        val n = sbn.notification
        return sbn.packageName != packageName && !sbn.isOngoing &&
            n.flags and Notification.FLAG_GROUP_SUMMARY == 0 &&
            n.flags and Notification.FLAG_FOREGROUND_SERVICE == 0 &&
            n.visibility == Notification.VISIBILITY_PUBLIC
    }

    private fun summary(): String = runCatching {
        val counts = activeNotifications.orEmpty().filter(::eligible).groupingBy { it.packageName }.eachCount()
        counts.entries.sortedByDescending { it.value }.take(20).joinToString("\n") { (pkg, count) ->
            val label = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
            "$label: $count"
        }.ifBlank { "Nicio notificare publică activă eligibilă." }
    }.getOrDefault("Notificările nu sunt disponibile.")

    companion object {
        @Volatile private var current: AgentNotificationListener? = null
        fun read(): String = current?.summary() ?: "Activează accesul la notificări din Setări AP."
    }
}
