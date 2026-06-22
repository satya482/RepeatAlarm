package com.satya.repeatalarm.ui.create

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.satya.repeatalarm.data.AlarmRepository
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.data.db.AlarmTemplate
import com.satya.repeatalarm.scheduler.AlarmScheduler
import com.satya.repeatalarm.scheduler.WindowScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CreateEditAlarmViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AlarmRepository.get(app)

    suspend fun getById(id: Int): AlarmEntity? = withContext(Dispatchers.IO) { repo.getById(id) }

    fun save(alarm: AlarmEntity, isNew: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        val fireAt = WindowScheduler.computeNextFireMs(alarm)
        val toSave = alarm.copy(nextFireEpochMs = fireAt, isEnabled = true)
        if (isNew) {
            val newId = repo.save(toSave).toInt()
            AlarmScheduler.schedule(getApplication(), toSave.copy(id = newId))
        } else {
            repo.update(toSave)
            AlarmScheduler.schedule(getApplication(), toSave)
        }
    }

    val templates: List<Pair<AlarmTemplate?, String>> = listOf(
        null to "Custom",
        AlarmTemplate.EYE_REST to "👁️ Eye Rest",
        AlarmTemplate.HYDRATION to "💧 Hydration",
        AlarmTemplate.POSTURE to "🪑 Posture Check",
        AlarmTemplate.STRETCH to "🧘 Stretch",
        AlarmTemplate.LOWER_BACK to "🔙 Lower Back",
        AlarmTemplate.POMODORO_WORK to "🍅 Pomodoro",
    )

    fun defaultIntervalFor(template: AlarmTemplate?): Int = when (template) {
        AlarmTemplate.EYE_REST -> 20
        AlarmTemplate.HYDRATION -> 45
        AlarmTemplate.POSTURE -> 30
        AlarmTemplate.STRETCH -> 60
        AlarmTemplate.LOWER_BACK -> 45
        AlarmTemplate.POMODORO_WORK -> 25
        AlarmTemplate.POMODORO_BREAK -> 5
        null -> 30
    }

    fun defaultLabelFor(template: AlarmTemplate?): String = when (template) {
        AlarmTemplate.EYE_REST -> "Eye Rest"
        AlarmTemplate.HYDRATION -> "Drink Water"
        AlarmTemplate.POSTURE -> "Posture Check"
        AlarmTemplate.STRETCH -> "Stretch Break"
        AlarmTemplate.LOWER_BACK -> "Lower Back Stretch"
        AlarmTemplate.POMODORO_WORK -> "Focus Session"
        AlarmTemplate.POMODORO_BREAK -> "Short Break"
        null -> ""
    }

    // Preset day bitmasks
    val dayPresets = listOf(
        0b0111110 to "Weekdays",          // Mon–Fri
        0b1000001 to "Weekends",          // Sat+Sun
        0b1111111 to "Every day",
        0          to "No restriction"
    )

    // Preset time windows (startMinute, endMinute, label)
    val windowPresets = listOf(
        Triple(9 * 60, 17 * 60, "Working hours (9am–5pm)"),
        Triple(9 * 60, 18 * 60, "Extended work (9am–6pm)"),
        Triple(8 * 60, 20 * 60, "Waking hours (8am–8pm)"),
        Triple(10 * 60, 16 * 60, "Core hours (10am–4pm)"),
    )
}
