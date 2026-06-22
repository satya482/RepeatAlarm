package com.satya.repeatalarm.scheduler

import com.satya.repeatalarm.data.db.AlarmEntity
import java.util.Calendar
import java.util.TimeZone

object WindowScheduler {
    private val IST = TimeZone.getTimeZone("Asia/Kolkata")

    /**
     * Computes the next ms to fire, respecting activeDaysBitmask and window.
     * bit 0 = Sunday (Calendar.SUNDAY = 1), bit 1 = Monday, ..., bit 6 = Saturday.
     * activeDaysBitmask == 0 means no day restriction.
     */
    fun computeNextFireMs(alarm: AlarmEntity, fromMs: Long = System.currentTimeMillis()): Long {
        val noDays = alarm.activeDaysBitmask == 0
        val noWindow = !alarm.windowEnabled
        var candidateMs = fromMs + alarm.intervalMinutes * 60_000L

        if (noDays && noWindow) return candidateMs

        val cal = Calendar.getInstance(IST)
        for (attempt in 0 until 8 * 24) {
            cal.timeInMillis = candidateMs
            val dayBit = 1 shl (cal.get(Calendar.DAY_OF_WEEK) - 1)
            val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

            val dayOk = noDays || (alarm.activeDaysBitmask and dayBit) != 0
            val timeOk = noWindow ||
                    (minuteOfDay >= alarm.windowStartMinute && minuteOfDay < alarm.windowEndMinute)

            if (dayOk && timeOk) return candidateMs

            if (!dayOk || (!noWindow && minuteOfDay >= alarm.windowEndMinute)) {
                // Advance to window-start (or midnight) of next day
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val startH = if (noWindow) 0 else alarm.windowStartMinute / 60
                val startM = if (noWindow) 0 else alarm.windowStartMinute % 60
                cal.set(Calendar.HOUR_OF_DAY, startH)
                cal.set(Calendar.MINUTE, startM)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            } else {
                // Before window — snap to window start today
                cal.set(Calendar.HOUR_OF_DAY, alarm.windowStartMinute / 60)
                cal.set(Calendar.MINUTE, alarm.windowStartMinute % 60)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
            candidateMs = cal.timeInMillis
        }
        return candidateMs
    }

    fun isInActiveWindow(alarm: AlarmEntity): Boolean {
        val cal = Calendar.getInstance(IST)
        val dayBit = 1 shl (cal.get(Calendar.DAY_OF_WEEK) - 1)
        val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val dayOk = alarm.activeDaysBitmask == 0 || (alarm.activeDaysBitmask and dayBit) != 0
        val timeOk = !alarm.windowEnabled ||
                (minuteOfDay >= alarm.windowStartMinute && minuteOfDay < alarm.windowEndMinute)
        return dayOk && timeOk
    }

    /** Human-readable summary: "Mon–Fri", "Weekends", "Every day", "Mon, Wed, Fri" */
    fun formatDays(mask: Int): String {
        if (mask == 0) return "Every day"
        val WEEKDAYS = 0b0111110  // Mon–Fri
        val WEEKENDS = 0b1000001  // Sat+Sun
        if (mask == WEEKDAYS) return "Mon–Fri"
        if (mask == WEEKENDS) return "Weekends"
        if (mask == 0b1111111) return "Every day"
        val names = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        return (0..6).filter { (mask shr it) and 1 == 1 }.joinToString(", ") { names[it] }
    }

    fun formatMinutes(minuteOfDay: Int): String {
        val h = minuteOfDay / 60
        val m = minuteOfDay % 60
        val ampm = if (h < 12) "AM" else "PM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "%d:%02d %s".format(h12, m, ampm)
    }
}
