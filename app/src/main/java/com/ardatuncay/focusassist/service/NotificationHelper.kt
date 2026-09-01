package com.ardatuncay.focusassist.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.ardatuncay.focusassist.MainActivity
import com.ardatuncay.focusassist.R

object NotificationHelper {

    const val FOCUS_STATUS_NOTIFICATION_ID = 1001
    const val NUDGE_NOTIFICATION_ID = 1002

    // minSdk 26 = Build.VERSION_CODES.O, bu yüzden bildirim kanalları her zaman mevcut; SDK_INT kontrolüne gerek yok.
    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)

        // Düşük öncelikli, şeffaf: "Odak modu aktif" kalıcı bildirimi. Kullanıcıyı rahatsız etmez.
        val focusChannel = NotificationChannel(
            context.getString(R.string.notification_channel_focus_id),
            context.getString(R.string.notification_channel_focus_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notification_channel_focus_desc)
            setShowBadge(false)
        }

        // Normal öncelik: dikkat dağınıklığı nazik hatırlatması, kullanıcının görmesi gerekir.
        val nudgeChannel = NotificationChannel(
            context.getString(R.string.notification_channel_nudge_id),
            context.getString(R.string.notification_channel_nudge_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_nudge_desc)
        }

        manager.createNotificationChannel(focusChannel)
        manager.createNotificationChannel(nudgeChannel)
    }

    fun buildFocusStatusNotification(context: Context): android.app.Notification {
        val openAppIntent = android.content.Intent(context, MainActivity::class.java)
        val pendingIntent = android.app.PendingIntent.getActivity(
            context, 0, openAppIntent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(context, context.getString(R.string.notification_channel_focus_id))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(context.getString(R.string.notification_focus_active_title))
            .setContentText(context.getString(R.string.notification_focus_active_text))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showNudgeNotification(context: Context, distractingAppLabel: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(context, context.getString(R.string.notification_channel_nudge_id))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notification_nudge_title))
            .setContentText(context.getString(R.string.notification_nudge_text, distractingAppLabel))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        manager.notify(NUDGE_NOTIFICATION_ID, notification)
    }
}
