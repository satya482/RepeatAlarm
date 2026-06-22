package com.satya.repeatalarm.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.databinding.ItemAlarmBinding
import com.satya.repeatalarm.scheduler.WindowScheduler
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AlarmAdapter(
    private val onToggle: (AlarmEntity) -> Unit,
    private val onEdit: (AlarmEntity) -> Unit,
    private val onDelete: (AlarmEntity) -> Unit,
    private val onStats: (AlarmEntity) -> Unit,
) : ListAdapter<AlarmEntity, AlarmAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemAlarmBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(alarm: AlarmEntity) {
            b.tvLabel.text = alarm.label
            b.tvInterval.text = formatInterval(alarm.intervalMinutes)
            b.tvDismissCount.text = "Today: ${alarm.dismissCountToday}×"

            val scheduleSummary = buildString {
                if (alarm.isEnabled) {
                    append("Next: ${formatTime(alarm.nextFireEpochMs)}")
                    if (alarm.activeDaysBitmask != 0) {
                        append(" · ${WindowScheduler.formatDays(alarm.activeDaysBitmask)}")
                    }
                    if (alarm.windowEnabled) {
                        append(" · ${WindowScheduler.formatMinutes(alarm.windowStartMinute)}")
                        append("–${WindowScheduler.formatMinutes(alarm.windowEndMinute)}")
                    }
                } else {
                    append("Paused")
                }
            }
            b.tvNextFire.text = scheduleSummary

            b.switchEnabled.setOnCheckedChangeListener(null)
            b.switchEnabled.isChecked = alarm.isEnabled
            b.switchEnabled.setOnCheckedChangeListener { _, _ -> onToggle(alarm) }

            b.root.setOnClickListener { onEdit(alarm) }
            b.btnDelete.setOnClickListener { onDelete(alarm) }
            b.btnStats.setOnClickListener { onStats(alarm) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<AlarmEntity>() {
            override fun areItemsTheSame(a: AlarmEntity, b: AlarmEntity) = a.id == b.id
            override fun areContentsTheSame(a: AlarmEntity, b: AlarmEntity) = a == b
        }

        fun formatInterval(minutes: Int): String = when {
            minutes < 60 -> "Every $minutes min"
            minutes % 60 == 0 -> "Every ${minutes / 60} hr"
            else -> "Every ${minutes / 60} hr ${minutes % 60} min"
        }

        private val FMT = DateTimeFormatter.ofPattern("h:mm a")

        fun formatTime(epochMs: Long): String = runCatching {
            Instant.ofEpochMilli(epochMs).atZone(ZoneId.of("Asia/Kolkata")).format(FMT)
        }.getOrDefault("--:--")
    }
}
