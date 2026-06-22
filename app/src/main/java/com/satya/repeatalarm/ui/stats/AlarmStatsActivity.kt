package com.satya.repeatalarm.ui.stats

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import com.satya.repeatalarm.databinding.ActivityAlarmStatsBinding
import kotlinx.coroutines.launch

class AlarmStatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmStatsBinding
    private val vm: AlarmStatsViewModel by viewModels()
    private val adapter = LogAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlarmStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        if (alarmId < 0) { finish(); return }

        binding.recyclerLogs.adapter = adapter

        vm.getAlarm(alarmId).observe(this) { alarm ->
            alarm ?: return@observe
            supportActionBar?.title = alarm.label
            binding.tvSubtitle.text = buildString {
                append("Every ${formatInterval(alarm.intervalMinutes)}")
                if (alarm.activeDaysBitmask != 0) {
                    append(" · ${com.satya.repeatalarm.scheduler.WindowScheduler.formatDays(alarm.activeDaysBitmask)}")
                }
                if (alarm.windowEnabled) {
                    append(" · ${com.satya.repeatalarm.scheduler.WindowScheduler.formatMinutes(alarm.windowStartMinute)}")
                    append("–${com.satya.repeatalarm.scheduler.WindowScheduler.formatMinutes(alarm.windowEndMinute)}")
                }
            }
        }

        vm.getStats(alarmId).observe(this) { stats ->
            binding.tvTodayFires.text = stats.todayFires.toString()
            binding.tvTodayDismiss.text = stats.todayDismisses.toString()
            binding.tvTodaySnooze.text = stats.todaySnoozes.toString()
            binding.tvWeekFires.text = stats.weekFires.toString()
            binding.tvWeekDismiss.text = stats.weekDismisses.toString()
            binding.tvWeekSnooze.text = stats.weekSnoozes.toString()
            binding.tvAllFires.text = stats.allTimeFires.toString()
            binding.tvDismissRate.text = "${stats.dismissRatePct}%"
            binding.tvStreak.text = "${stats.currentStreakDays} day${if (stats.currentStreakDays != 1) "s" else ""}"
        }

        vm.getLogs(alarmId).asLiveData().observe(this) { logs ->
            adapter.submitList(logs)
            binding.tvNoLogs.visibility =
                if (logs.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun formatInterval(minutes: Int) = when {
        minutes < 60 -> "$minutes min"
        minutes % 60 == 0 -> "${minutes / 60} hr"
        else -> "${minutes / 60} hr ${minutes % 60} min"
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
    }
}
