package com.satya.repeatalarm.ui.ring

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.data.db.AlarmLog
import com.satya.repeatalarm.data.db.AlarmTemplate
import com.satya.repeatalarm.data.db.LogAction
import com.satya.repeatalarm.databinding.ActivityAlarmRingBinding
import com.satya.repeatalarm.receiver.AlarmReceiver
import com.satya.repeatalarm.scheduler.AlarmScheduler
import com.satya.repeatalarm.service.AlarmService
import com.satya.repeatalarm.ui.base.BaseActivity
import com.satya.repeatalarm.ui.main.AlarmAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

class AlarmRingActivity : BaseActivity() {

    private lateinit var binding: ActivityAlarmRingBinding
    private var alarmId: Int = -1

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wakeScreen()
        binding = ActivityAlarmRingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        alarmId = intent.getIntExtra(AlarmReceiver.EXTRA_ALARM_ID, -1)

        lifecycleScope.launch {
            val alarm = withContext(Dispatchers.IO) {
                AlarmRepository.get(applicationContext).getById(alarmId)
            } ?: return@launch

            binding.tvLabel.text = alarm.label
            binding.tvInterval.text = AlarmAdapter.formatInterval(alarm.intervalMinutes)

            if (alarm.template == AlarmTemplate.STRETCH || alarm.template == AlarmTemplate.LOWER_BACK) {
                val tip = StretchTips.random()
                binding.tvStretchName.text = tip.name
                binding.tvStretchCue.text = tip.cue
                binding.tvStretchDuration.text = tip.duration
                binding.cardStretch.visibility = View.VISIBLE
            }

            val todayStr = LocalDate.now(ZoneId.of("Asia/Kolkata")).toString()
            val count = if (alarm.dismissCountDate == todayStr) alarm.dismissCountToday else 0
            binding.tvDismissCount.text = "Dismissed today: $count×"

            // Start sound and vibration only after UI is shown
            startAlarm(alarm)
        }

        binding.btnDismiss.setOnClickListener { dismiss() }
        binding.btnSnooze1.setOnClickListener { snooze(1) }
        binding.btnSnooze2.setOnClickListener { snooze(2) }
        binding.btnSnooze5.setOnClickListener { snooze(5) }
    }

    private fun startAlarm(alarm: AlarmEntity) {
        val uri = alarm.soundUri?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        playSound(uri)
        if (alarm.vibrate) vibrate()
    }

    private fun playSound(uri: Uri) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {}
    }

    private fun vibrate() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 600, 400, 600, 800)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
    }

    private fun dismiss() {
        val now = System.currentTimeMillis()
        lifecycleScope.launch(Dispatchers.IO) {
            val repo = AlarmRepository.get(applicationContext)
            val alarm = repo.getById(alarmId) ?: return@launch
            val todayStr = LocalDate.now(ZoneId.of("Asia/Kolkata")).toString()
            val count = if (alarm.dismissCountDate == todayStr) alarm.dismissCountToday + 1 else 1
            repo.update(alarm.copy(dismissCountToday = count, dismissCountDate = todayStr))
            repo.logAction(
                AlarmLog(alarmId = alarmId, template = alarm.template, firedAtEpochMs = now, action = LogAction.DISMISSED)
            )
        }
        stopAlarm()
        stopService(Intent(this, AlarmService::class.java))
        finish()
    }

    private fun snooze(minutes: Int) {
        val now = System.currentTimeMillis()
        lifecycleScope.launch(Dispatchers.IO) {
            val repo = AlarmRepository.get(applicationContext)
            val alarm = repo.getById(alarmId) ?: return@launch
            repo.logAction(
                AlarmLog(alarmId = alarmId, template = alarm.template, firedAtEpochMs = now, action = LogAction.SNOOZED, snoozeMinutes = minutes)
            )
        }
        AlarmScheduler.scheduleSnooze(this, alarmId, minutes)
        stopAlarm()
        stopService(Intent(this, AlarmService::class.java))
        finish()
    }

    private fun wakeScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Blocked — must tap Dismiss
    }
}
