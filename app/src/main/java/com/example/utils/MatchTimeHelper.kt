package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object MatchTimeHelper {

    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    fun formatIstOffsetTime(offsetMinutes: Int): String {
        val cal = Calendar.getInstance(istZone).apply {
            add(Calendar.MINUTE, offsetMinutes)
        }
        val today = Calendar.getInstance(istZone)
        val dayLabel = if (cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
            cal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
        ) {
            "Today"
        } else {
            "Tomorrow"
        }
        val fmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = istZone }
        return "$dayLabel • ${fmt.format(cal.time)} IST"
    }

    /**
     * Parses human-readable IST match time strings like:
     * "Tonight • 9:00 PM IST", "Today • 8:35 PM IST", "Tomorrow • 7:30 PM", "21:15".
     */
    fun parseMatchStartMillis(dateTime: String, nowMs: Long = System.currentTimeMillis()): Long? {
        val raw = dateTime.trim()
        if (raw.isBlank()) return null

        val lower = raw.lowercase(Locale.US)
        val amPmMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)", RegexOption.IGNORE_CASE).find(raw)
        val twentyFourMatch = Regex("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b").find(raw)

        val hour24: Int
        val minute: Int
        if (amPmMatch != null) {
            val h = amPmMatch.groupValues[1].toIntOrNull() ?: return null
            if (h !in 1..12) return null
            val m = amPmMatch.groupValues[2].toIntOrNull() ?: 0
            if (m !in 0..59) return null
            val mer = amPmMatch.groupValues[3].lowercase(Locale.US)
            hour24 = when {
                mer == "am" && h == 12 -> 0
                mer == "pm" && h != 12 -> h + 12
                else -> h
            }
            minute = m
        } else if (twentyFourMatch != null) {
            val h = twentyFourMatch.groupValues[1].toIntOrNull() ?: return null
            val m = twentyFourMatch.groupValues[2].toIntOrNull() ?: return null
            hour24 = h
            minute = m
        } else {
            return null
        }

        val cal = Calendar.getInstance(istZone).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (lower.contains("tomorrow") || lower.contains("kal")) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        } else if (cal.timeInMillis < nowMs - 4 * 60 * 60 * 1000L && !lower.contains("today") && !lower.contains("tonight")) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        return cal.timeInMillis
    }

    fun formatCountdown(targetMillis: Long?, nowMs: Long = System.currentTimeMillis()): String? {
        if (targetMillis == null) return null
        val diffMs = targetMillis - nowMs
        if (diffMs <= 0L) {
            return if (diffMs > -120_000L) "Starting now!" else null
        }
        val totalSec = diffMs / 1000L
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return when {
            hours >= 24L -> null
            hours > 0L -> "${hours}h ${mins}m left"
            else -> "%dm %02ds left".format(Locale.US, mins, secs)
        }
    }

    fun minutesUntil(targetMillis: Long?, nowMs: Long = System.currentTimeMillis()): Long? {
        if (targetMillis == null) return null
        val diffMs = targetMillis - nowMs
        if (diffMs <= 0L) return null
        return ((diffMs + 59_999L) / 60_000L)
    }
}
