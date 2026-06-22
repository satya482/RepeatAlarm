package com.satya.repeatalarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.data.db.AlarmLog
import com.satya.repeatalarm.data.db.LogAction
import com.satya.repeatalarm.scheduler.AlarmScheduler
import com.satya.repeatalarm.scheduler.WindowScheduler
import com.satya.repeatalarm.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1).takeIf { it >= 0 } ?: return
        val isSnooze = intent.getBooleanExtra(EXTRA_IS_SNOOZE, false)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AlarmRepository.get(context)
                val alarm = repo.getById(alarmId) ?: return@launch

                if (!alarm.isEnabled && !isSnooze) return@launch

                if (!isSnooze) {
                    val now = System.currentTimeMillis()

                    if (!WindowScheduler.isInActiveWindow(alarm)) {
                        // Outside window/day — reschedule silently, log as skipped
                        val next = alarm.copy(nextFireEpochMs = WindowScheduler.computeNextFireMs(alarm, now))
                        repo.update(next)
                        AlarmScheduler.schedule(context, next)
                        repo.logAction(
                            AlarmLog(
                                alarmId = alarmId,
                                template = alarm.template,
                                firedAtEpochMs = now,
                                action = LogAction.SKIPPED_WINDOW
                            )
                        )
                        return@launch
                    }

                    val next = alarm.copy(nextFireEpochMs = WindowScheduler.computeNextFireMs(alarm, now))
                    repo.update(next)
                    AlarmScheduler.schedule(context, next)
                }

                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    putExtra(EXTRA_ALARM_ID, alarmId)
                }
                context.startForegroundService(serviceIntent)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_IS_SNOOZE = "is_snooze"
    }
}
