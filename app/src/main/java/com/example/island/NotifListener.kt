package com.example.island

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName || !IslandPrefs.active(this)) return

        val n = sbn.notification
        val extras = n.extras
        val messageText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        val messaging = try {
            Notification.MessagingStyle.Message.getMessagesFromBundleArray(
                extras.getParcelableArray(Notification.EXTRA_MESSAGES)
            )?.lastOrNull()
        } catch (_: Exception) { null }

        val sender = messaging?.sender?.name?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()

        val conversation = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
        val displaySender = conversation?.takeIf { it.isNotBlank() } ?: sender

        val appName = try {
            val appInfo = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            sbn.packageName
        }

        val text = messageText.ifBlank {
            messaging?.text?.toString().orEmpty()
        }.ifBlank { "Новое уведомление" }

        val appIcon = try {
            packageManager.getApplicationIcon(sbn.packageName)
        } catch (_: Exception) { null }

        IslandController.show(
            applicationContext,
            appName,
            displaySender.ifBlank { appName },
            text,
            sbn.packageName,
            appIcon
        )
    }
}
