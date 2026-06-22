package com.satya.repeatalarm.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.scheduler.AlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlarmRepository.get(app)
    val alarms = repo.allAlarms.asLiveData()

    fun toggleEnabled(alarm: AlarmEntity) = viewModelScope.launch(Dispatchers.IO) {
        val nowEnabled = !alarm.isEnabled
        val updated = alarm.copy(
            isEnabled = nowEnabled,
            nextFireEpochMs = if (nowEnabled)
                System.currentTimeMillis() + alarm.intervalMinutes * 60_000L
            else alarm.nextFireEpochMs
        )
        repo.update(updated)
        if (updated.isEnabled) AlarmScheduler.schedule(getApplication(), updated)
        else AlarmScheduler.cancel(getApplication(), alarm.id)
    }

    fun delete(alarm: AlarmEntity) = viewModelScope.launch(Dispatchers.IO) {
        AlarmScheduler.cancel(getApplication(), alarm.id)
        repo.delete(alarm)
    }
}
