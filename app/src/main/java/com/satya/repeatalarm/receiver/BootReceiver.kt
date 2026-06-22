package com.satya.repeatalarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.scheduler.AlarmScheduler
import com.satya.repeatalarm.scheduler.WindowScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.LOCKED_BOOT_COMPLETED"
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AlarmRepository.get(context)
                val now = System.currentTimeMillis()
                repo.getAllEnabled().forEach { alarm ->
                    val nextMs = if (alarm.nextFireEpochMs <= now)
                        WindowScheduler.computeNextFireMs(alarm, now)
                    else
                        alarm.nextFireEpochMs
                    val updated = alarm.copy(nextFireEpochMs = nextMs)
                    repo.update(updated)
                    AlarmScheduler.schedule(context, updated)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
