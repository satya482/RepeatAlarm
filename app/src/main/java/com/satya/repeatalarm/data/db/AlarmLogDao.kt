package com.satya.repeatalarm.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmLogDao {
    @Insert
    suspend fun insert(log: AlarmLog): Long

    @Query("SELECT * FROM alarm_logs WHERE alarmId = :id ORDER BY firedAtEpochMs DESC LIMIT 200")
    fun recentLogs(id: Int): Flow<List<AlarmLog>>

    @Query("SELECT * FROM alarm_logs WHERE alarmId = :id AND action = 'DISMISSED' ORDER BY firedAtEpochMs DESC")
    suspend fun allDismissed(id: Int): List<AlarmLog>

    @Query("SELECT COUNT(*) FROM alarm_logs WHERE alarmId = :id AND firedAtEpochMs >= :since AND action IN ('DISMISSED', 'SNOOZED')")
    suspend fun fireCount(id: Int, since: Long): Int

    @Query("SELECT COUNT(*) FROM alarm_logs WHERE alarmId = :id AND action IN ('DISMISSED', 'SNOOZED')")
    suspend fun totalFireCount(id: Int): Int

    @Query("SELECT COUNT(*) FROM alarm_logs WHERE alarmId = :id AND firedAtEpochMs >= :since AND action = 'DISMISSED'")
    suspend fun dismissCount(id: Int, since: Long): Int

    @Query("SELECT COUNT(*) FROM alarm_logs WHERE alarmId = :id AND action = 'DISMISSED'")
    suspend fun totalDismissCount(id: Int): Int

    @Query("SELECT COUNT(*) FROM alarm_logs WHERE alarmId = :id AND firedAtEpochMs >= :since AND action = 'SNOOZED'")
    suspend fun snoozeCount(id: Int, since: Long): Int

    @Query("DELETE FROM alarm_logs WHERE alarmId = :id")
    suspend fun deleteForAlarm(id: Int)
}
