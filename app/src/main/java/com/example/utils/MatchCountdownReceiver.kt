package com.example.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MatchCountdownReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val matchId = intent.getStringExtra(EXTRA_MATCH_ID).orEmpty()
        val matchTitle = intent.getStringExtra(EXTRA_MATCH_TITLE).orEmpty()
        val matchMap = intent.getStringExtra(EXTRA_MATCH_MAP).orEmpty()
        val targetStartMs = intent.getLongExtra(EXTRA_START_MILLIS, 0L)
        val milestoneMin = intent.getIntExtra(EXTRA_MILESTONE_MIN, 15)
        if (matchId.isBlank() || matchTitle.isBlank() || targetStartMs <= 0L) return

        val now = System.currentTimeMillis()
        val remMin = MatchTimeHelper.minutesUntil(targetStartMs, now) ?: return
        if (remMin > 25L) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sentKey = "cd_${milestoneMin}_$matchId"
        if (prefs.getBoolean(sentKey, false)) return
        prefs.edit().putBoolean(sentKey, true).apply()

        val title = if (remMin <= 15L) {
            "Sirf $remMin min baki hai • $matchTitle"
        } else {
            "$remMin min baki hai • $matchTitle"
        }
        val body = "Match $remMin minute mein chalu hone wala hai ($matchMap). Open ClutchZone to check slot & Room ID!"

        MatchNotificationHelper.showCountdownAlert(
            context = context,
            notificationId = ("cd_${milestoneMin}_$matchId").hashCode(),
            title = title,
            message = body,
            targetStartMillis = targetStartMs
        )
    }

    companion object {
        const val PREFS_NAME = "clutch11_countdown_alarms"
        const val EXTRA_MATCH_ID = "match_id"
        const val EXTRA_MATCH_TITLE = "match_title"
        const val EXTRA_MATCH_MAP = "match_map"
        const val EXTRA_START_MILLIS = "start_millis"
        const val EXTRA_MILESTONE_MIN = "milestone_min"
    }
}
