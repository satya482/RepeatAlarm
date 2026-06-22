package com.satya.repeatalarm.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class LogAction { DISMISSED, SNOOZED, SKIPPED_WINDOW }

@Entity(
    tableName = "alarm_logs",
    indices = [Index(value = ["alarmId"])]
)
data class AlarmLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alarmId: Int,
    val template: AlarmTemplate? = null,
    val firedAtEpochMs: Long,
    val action: LogAction,
    val snoozeMinutes: Int = 0
)
