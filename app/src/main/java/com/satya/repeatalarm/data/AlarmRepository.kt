package com.satya.repeatalarm.data

import android.content.Context
import com.satya.repeatalarm.data.db.AlarmDatabase
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.data.db.AlarmLog
import kotlinx.coroutines.flow.Flow

class AlarmRepository private constructor(private val db: AlarmDatabase) {

    private val dao = db.alarmDao()
    private val logDao = db.alarmLogDao()

    val allAlarms: Flow<List<AlarmEntity>> = dao.getAllFlow()

    suspend fun getById(id: Int): AlarmEntity? = dao.getById(id)
    suspend fun getAllEnabled(): List<AlarmEntity> = dao.getAllEnabled()
    suspend fun save(alarm: AlarmEntity): Long = dao.insert(alarm)
    suspend fun update(alarm: AlarmEntity) = dao.update(alarm)
    suspend fun delete(alarm: AlarmEntity) {
        logDao.deleteForAlarm(alarm.id)
        dao.delete(alarm)
    }
    suspend fun deleteById(id: Int) {
        logDao.deleteForAlarm(id)
        dao.deleteById(id)
    }

    // Logs
    suspend fun logAction(log: AlarmLog) = logDao.insert(log)
    fun recentLogs(alarmId: Int): Flow<List<AlarmLog>> = logDao.recentLogs(alarmId)
    suspend fun allDismissed(alarmId: Int) = logDao.allDismissed(alarmId)
    suspend fun fireCount(alarmId: Int, since: Long) = logDao.fireCount(alarmId, since)
    suspend fun totalFireCount(alarmId: Int) = logDao.totalFireCount(alarmId)
    suspend fun dismissCount(alarmId: Int, since: Long) = logDao.dismissCount(alarmId, since)
    suspend fun totalDismissCount(alarmId: Int) = logDao.totalDismissCount(alarmId)
    suspend fun snoozeCount(alarmId: Int, since: Long) = logDao.snoozeCount(alarmId, since)

    companion object {
        @Volatile private var INSTANCE: AlarmRepository? = null

        fun get(context: Context): AlarmRepository = INSTANCE ?: synchronized(this) {
            INSTANCE ?: AlarmRepository(AlarmDatabase.get(context)).also { INSTANCE = it }
        }
    }
}
