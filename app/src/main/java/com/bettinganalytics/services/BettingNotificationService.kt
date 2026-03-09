package com.bettinganalytics.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.bettinganalytics.MainActivity
import com.bettinganalytics.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class BettingNotificationService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Handle notification data
        remoteMessage.notification?.let {
            sendNotification(
                title = it.title ?: "Nowy Typ",
                message = it.body ?: "Nowy typ został dodany"
            )
        }

        // Handle data payload
        remoteMessage.data.let {
            if (it.isNotEmpty()) {
                val tipType = it["tipType"] ?: "Unknown"
                val confidence = it["confidence"] ?: "N/A"
                val ev = it["ev"] ?: "N/A"

                sendNotification(
                    title = "Nowy Typ: $tipType",
                    message = "Pewność: $confidence% | EV: $ev%"
                )
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to backend if needed
        sendTokenToBackend(token)
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Betting Tips",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notyfikacje o nowych tipach bukmacherskich"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open app
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Build notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        // Send notification
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun sendTokenToBackend(token: String) {
        // TODO: Send FCM token to backend for push notifications
        // This would be used to send tips notifications to the user
    }

    companion object {
        private const val CHANNEL_ID = "betting_tips_channel"
        private const val NOTIFICATION_ID = 1
    }
}
