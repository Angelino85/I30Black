package com.i30black.launcher

import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaListenerService : NotificationListenerService() {

    companion object {
        const val ACTION_NAV_UPDATE = "com.i30black.launcher.NAV_UPDATE"
        private val NAV_PACKAGES = setOf(
            "com.google.android.apps.maps",
            "com.waze"
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName in NAV_PACKAGES) {
            val extras = sbn.notification?.extras ?: return
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            val sub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
            if (title.isNotEmpty() || text.isNotEmpty()) {
                sendNavBroadcast(true, sbn.packageName, title, text, sub)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName in NAV_PACKAGES) {
            sendNavBroadcast(false, sbn.packageName, "", "", "")
        }
    }

    private fun sendNavBroadcast(active: Boolean, pkg: String, title: String, text: String, sub: String) {
        val intent = Intent(ACTION_NAV_UPDATE).apply {
            setPackage(packageName)
            putExtra("active", active)
            putExtra("pkg", pkg)
            putExtra("title", title)
            putExtra("text", text)
            putExtra("sub", sub)
        }
        sendBroadcast(intent)
    }
}
