package com.satya.repeatalarm.ui.stats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.satya.repeatalarm.data.db.AlarmLog
import com.satya.repeatalarm.data.db.LogAction
import com.satya.repeatalarm.databinding.ItemLogEntryBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class LogAdapter : ListAdapter<AlarmLog, LogAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemLogEntryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(log: AlarmLog) {
            b.tvTime.text = formatTime(log.firedAtEpochMs)
            when (log.action) {
                LogAction.DISMISSED -> {
                    b.tvAction.text = "✓ Dismissed"
                    b.tvAction.setTextColor(b.root.context.getColor(android.R.color.holo_green_dark))
                }
                LogAction.SNOOZED -> {
                    b.tvAction.text = "💤 Snoozed +${log.snoozeMinutes} min"
                    b.tvAction.setTextColor(b.root.context.getColor(android.R.color.holo_orange_dark))
                }
                LogAction.SKIPPED_WINDOW -> {
                    b.tvAction.text = "⏭ Skipped (outside window)"
                    b.tvAction.setTextColor(b.root.context.getColor(android.R.color.darker_gray))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemLogEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<AlarmLog>() {
            override fun areItemsTheSame(a: AlarmLog, b: AlarmLog) = a.id == b.id
            override fun areContentsTheSame(a: AlarmLog, b: AlarmLog) = a == b
        }

        private val FMT = DateTimeFormatter.ofPattern("EEE d MMM, h:mm a")

        fun formatTime(epochMs: Long): String = runCatching {
            Instant.ofEpochMilli(epochMs).atZone(ZoneId.of("Asia/Kolkata")).format(FMT)
        }.getOrDefault("--")
    }
}
