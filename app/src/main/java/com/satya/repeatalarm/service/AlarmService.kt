package com.satya.repeatalarm.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.satya.repeatalarm.App
import com.satya.repeatalarm.R
import com.satya.repeatalarm.receiver.AlarmReceiver
import com.satya.repeatalarm.ui.ring.AlarmRingActivity

class AlarmService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, -1) ?: -1
        startForeground(NOTIF_ID, buildNotification(alarmId))
        launchRingActivity(alarmId)
        return START_NOT_STICKY
    }

    private fun buildNotification(alarmId: Int): Notification {
        val ringIntent = Intent(this, AlarmRingActivity::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
        }
        val fullScreenPi = PendingIntent.getActivity(
            this, alarmId, ringIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, App.CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("Time to move!")
            .setContentText("Tap to view")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPi, true)
            .setAutoCancel(false)
            .setOngoing(true)
            .build()
    }

    private fun launchRingActivity(alarmId: Int) {
        startActivity(
            Intent(this, AlarmRingActivity::class.java).apply {
                putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
            }
        )
    }

    companion object {
        const val NOTIF_ID = 9001
    }
}
