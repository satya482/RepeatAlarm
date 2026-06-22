package com.satya.repeatalarm.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AlarmTemplate {
    EYE_REST, HYDRATION, POSTURE, STRETCH, LOWER_BACK, POMODORO_WORK, POMODORO_BREAK
}

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val intervalMinutes: Int,
    val soundUri: String? = null,
    val vibrate: Boolean = true,
    val isEnabled: Boolean = true,
    val nextFireEpochMs: Long = 0L,
    val template: AlarmTemplate? = null,
    val dismissCountToday: Int = 0,
    val dismissCountDate: String = "",
    val pomodoroWorkCycle: Int = 0,
    // Scheduling window
    val activeDaysBitmask: Int = 0,       // 0 = every day; bit0=Sun,bit1=Mon,...,bit6=Sat
    val windowEnabled: Boolean = false,
    val windowStartMinute: Int = 9 * 60,  // 540  = 09:00
    val windowEndMinute: Int = 17 * 60,   // 1020 = 17:00
)
