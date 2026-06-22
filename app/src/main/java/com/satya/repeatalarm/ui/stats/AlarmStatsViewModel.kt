package com.satya.repeatalarm.ui.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.liveData
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.data.db.AlarmLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class AlarmStatsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlarmRepository.get(app)
    private val tz = ZoneId.of("Asia/Kolkata")

    fun getAlarm(id: Int) = liveData(Dispatchers.IO) { emit(repo.getById(id)) }

    fun getLogs(alarmId: Int): Flow<List<AlarmLog>> = repo.recentLogs(alarmId)

    fun getStats(alarmId: Int) = liveData(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val today = LocalDate.now(tz)
        val startOfToday = today.atStartOfDay(tz).toInstant().toEpochMilli()
        val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(tz).toInstant().toEpochMilli()

        val allFires = repo.totalFireCount(alarmId)
        val allDismisses = repo.totalDismissCount(alarmId)

        emit(
            AlarmStats(
                todayFires = repo.fireCount(alarmId, startOfToday),
                todayDismisses = repo.dismissCount(alarmId, startOfToday),
                todaySnoozes = repo.snoozeCount(alarmId, startOfToday),
                weekFires = repo.fireCount(alarmId, startOfWeek),
                weekDismisses = repo.dismissCount(alarmId, startOfWeek),
                weekSnoozes = repo.snoozeCount(alarmId, startOfWeek),
                allTimeFires = allFires,
                allTimeDismisses = allDismisses,
                dismissRatePct = if (allFires == 0) 0 else allDismisses * 100 / allFires,
                currentStreakDays = computeStreak(alarmId)
            )
        )
    }

    private suspend fun computeStreak(alarmId: Int): Int {
        val dismissed = repo.allDismissed(alarmId)
        val dates = dismissed
            .map { Instant.ofEpochMilli(it.firedAtEpochMs).atZone(tz).toLocalDate() }
            .distinct()
            .sortedDescending()

        if (dates.isEmpty()) return 0
        var streak = 0
        var expected = LocalDate.now(tz)
        for (date in dates) {
            if (date == expected) {
                streak++
                expected = expected.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }
}
