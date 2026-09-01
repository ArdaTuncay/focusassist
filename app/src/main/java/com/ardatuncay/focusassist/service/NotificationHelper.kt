package com.ardatuncay.focusassist.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.ardatuncay.focusassist.MainActivity
import com.ardatuncay.focusassist.R

object NotificationHelper {

    const val FOCUS_STATUS_NOTIFICATION_ID = 1001
    const val NUDGE_NOTIFICATION_ID = 1002
    const val BREAK_OVER_NOTIFICATION_ID = 1003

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
        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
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

    /**
     * Faz 3 nazik müdahale bildirimi. [title]/[text] [com.ardatuncay.focusassist.domain.intervention.InterventionMessages]
     * tarafından üretiliyor (tona göre değişir). "Göreve dön" aksiyonu Odak sekmesini açıyor.
     */
    fun showNudgeNotification(context: Context, title: String, text: String) {
        val manager = context.getSystemService(NotificationManager::class.java)

        val returnToFocusIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_FOCUS, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, RETURN_TO_FOCUS_REQUEST_CODE, returnToFocusIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, context.getString(R.string.notification_channel_nudge_id))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(0, context.getString(R.string.notification_nudge_return_action), pendingIntent)
            .build()
        manager.notify(NUDGE_NOTIFICATION_ID, notification)
    }

    /**
     * Faz 4: mola bittiğinde gösterilen, nazik/nötr bir bildirim (agresif alarm DEĞİL — sessiz,
     * IMPORTANCE_DEFAULT, tek seferlik). roadmap.md Faz 4 gereksinimi.
     */
    fun showBreakOverNotification(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_FOCUS, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, BREAK_OVER_REQUEST_CODE, openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, context.getString(R.string.notification_channel_nudge_id))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(context.getString(R.string.notification_break_over_title))
            .setContentText(context.getString(R.string.notification_break_over_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        manager.notify(BREAK_OVER_NOTIFICATION_ID, notification)
    }

    private const val RETURN_TO_FOCUS_REQUEST_CODE = 2001
    private const val BREAK_OVER_REQUEST_CODE = 2002
}
