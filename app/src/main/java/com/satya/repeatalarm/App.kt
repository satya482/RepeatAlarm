package com.satya.repeatalarm

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.satya.repeatalarm.settings.AppSettings

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppSettings.applyTheme(AppSettings.getTheme(this))
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM, "Alarm", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Repeat alarm notifications"
            // Sound and vibration handled by AlarmRingActivity, not this channel
            setSound(null, null)
            enableVibration(false)
        }
        val serviceChannel = NotificationChannel(
            CHANNEL_SERVICE, "Alarm Service", NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background alarm service"
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannels(listOf(alarmChannel, serviceChannel))
    }

    companion object {
        const val CHANNEL_ALARM = "repeat_alarm"
        const val CHANNEL_SERVICE = "repeat_alarm_service"
    }
}
