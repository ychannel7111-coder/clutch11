package com.example.utils

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object MatchNotificationHelper {
    private const val CHANNEL_ID = "clutch11_alerts"
    private const val CHANNEL_NAME = "Match & Room Alerts"
    private const val CHANNEL_DESC = "Notifications when new BGMI matches go live, countdown reminders, or rewards update."

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showAlert(context: Context, notificationId: Int, title: String, message: String) {
        showCountdownAlert(context, notificationId, title, message, null)
    }

    fun showCountdownAlert(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        targetStartMillis: Long?
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        val pendingIntent = PendingIntent.getActivity(context, notificationId, intent, pendingFlags)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (targetStartMillis != null && targetStartMillis > System.currentTimeMillis()) {
            builder
                .setWhen(targetStartMillis)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify.
        }
    }

    fun scheduleCountdownAlarms(
        context: Context,
        matchId: String,
        matchTitle: String,
        matchMap: String,
        targetStartMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()
        if (targetStartMillis <= now) return

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

        listOf(20, 15).forEach { milestoneMin ->
            val triggerAt = targetStartMillis - milestoneMin * 60_000L
            if (triggerAt > now + 5_000L) {
                val alarmIntent = Intent(context, MatchCountdownReceiver::class.java).apply {
                    putExtra(MatchCountdownReceiver.EXTRA_MATCH_ID, matchId)
                    putExtra(MatchCountdownReceiver.EXTRA_MATCH_TITLE, matchTitle)
                    putExtra(MatchCountdownReceiver.EXTRA_MATCH_MAP, matchMap)
                    putExtra(MatchCountdownReceiver.EXTRA_START_MILLIS, targetStartMillis)
                    putExtra(MatchCountdownReceiver.EXTRA_MILESTONE_MIN, milestoneMin)
                }
                val reqCode = ("alarm_${milestoneMin}_$matchId").hashCode()
                val pi = PendingIntent.getBroadcast(context, reqCode, alarmIntent, flags)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            }
        }
    }

    fun showRoomNotification(
        context: Context,
        matchId: String,
        matchTitle: String,
        roomId: String,
        roomPass: String
    ) {
        if (roomId.isBlank() && roomPass.isBlank()) return
        val idText = roomId.ifBlank { "Pending" }
        val passText = roomPass.ifBlank { "Pending" }
        showAlert(
            context = context,
            notificationId = ("room_$matchId").hashCode(),
            title = "BGMI Room • $matchTitle",
            message = "Room ID: $idText  |  Pass: $passText"
        )
    }
}

