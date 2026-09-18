package com.black7i77.dexterbot.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.black7i77.dexterbot.MainActivity

object NotificationHelper {
    private const val CHANNEL_ID = "dexter_automations"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Dexter automations", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Notifications created by your Dexter Bot workflows"
                }
            )
        }
    }

    fun notify(context: Context, title: String, text: String, settingsIntent: Intent? = null) {
        ensureChannel(context)
        val launchIntent = settingsIntent ?: Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() and 0x7fffffff).toInt(),
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        context.getSystemService(NotificationManager::class.java).notify((System.currentTimeMillis() and 0x7fffffff).toInt(), notification)
    }
}
