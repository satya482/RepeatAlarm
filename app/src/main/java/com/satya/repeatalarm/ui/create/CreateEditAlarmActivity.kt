package com.satya.repeatalarm.ui.create

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.satya.repeatalarm.data.db.AlarmEntity
import com.satya.repeatalarm.data.db.AlarmTemplate
import com.satya.repeatalarm.databinding.ActivityCreateEditAlarmBinding
import com.satya.repeatalarm.scheduler.WindowScheduler
import kotlinx.coroutines.launch

class CreateEditAlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEditAlarmBinding
    private val vm: CreateEditAlarmViewModel by viewModels()
    private var existingAlarm: AlarmEntity? = null
    private var selectedSoundUri: String? = null
    private var selectedTemplate: AlarmTemplate? = null
    private var activeDaysBitmask: Int = 0
    private var windowEnabled: Boolean = false
    private var windowStartMinute: Int = 9 * 60
    private var windowEndMinute: Int = 17 * 60

    // bit 0 = Sun, 1 = Mon, ... 6 = Sat
    private val dayLabels = listOf("S", "M", "T", "W", "T", "F", "S")
    private val dayChips = mutableListOf<Chip>()

    private val soundPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            selectedSoundUri = uri?.toString()
            binding.tvSoundName.text = uri?.let {
                RingtoneManager.getRingtone(this, it)?.getTitle(this)
            } ?: "Default"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEditAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        buildDayChips()
        setupWindowPresetDropdown()

        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        if (alarmId >= 0) {
            lifecycleScope.launch {
                existingAlarm = vm.getById(alarmId)
                existingAlarm?.let { populate(it) }
            }
        }

        setupTemplateChips()

        binding.btnPickSound.setOnClickListener {
            soundPicker.launch(
                Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    selectedSoundUri?.let {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(it))
                    }
                }
            )
        }

        binding.switchWindow.setOnCheckedChangeListener { _, checked ->
            windowEnabled = checked
            binding.layoutWindowTimes.visibility = if (checked) View.VISIBLE else View.GONE
        }

        binding.tvWindowStart.setOnClickListener { pickTime(isStart = true) }
        binding.tvWindowEnd.setOnClickListener { pickTime(isStart = false) }

        binding.btnSave.setOnClickListener { save() }

        updateWindowLabels()
    }

    private fun buildDayChips() {
        dayLabels.forEachIndexed { index, label ->
            val chip = Chip(this).apply {
                text = label
                isCheckable = true
                isCheckedIconVisible = false
                setOnCheckedChangeListener { _, _ -> updateDayMask() }
            }
            dayChips.add(chip)
            binding.chipGroupDays.addView(chip)
        }
        // Weekdays preset button
        binding.btnPresetWeekdays.setOnClickListener {
            setDayMask(0b0111110)
        }
        binding.btnPresetWeekends.setOnClickListener {
            setDayMask(0b1000001)
        }
        binding.btnPresetEveryDay.setOnClickListener {
            setDayMask(0)  // 0 = no restriction = every day
        }
    }

    private fun setDayMask(mask: Int) {
        activeDaysBitmask = mask
        dayChips.forEachIndexed { index, chip ->
            chip.setOnCheckedChangeListener(null)
            chip.isChecked = if (mask == 0) false else (mask shr index) and 1 == 1
            chip.setOnCheckedChangeListener { _, _ -> updateDayMask() }
        }
    }

    private fun updateDayMask() {
        activeDaysBitmask = dayChips.foldIndexed(0) { index, acc, chip ->
            if (chip.isChecked) acc or (1 shl index) else acc
        }
    }

    private fun setupWindowPresetDropdown() {
        val labels = vm.windowPresets.map { it.third }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, labels)
        binding.actvWindowPreset.setAdapter(adapter)
        binding.actvWindowPreset.setOnItemClickListener { _, _, position, _ ->
            val (start, end, _) = vm.windowPresets[position]
            windowStartMinute = start
            windowEndMinute = end
            updateWindowLabels()
        }
    }

    private fun pickTime(isStart: Boolean) {
        val current = if (isStart) windowStartMinute else windowEndMinute
        TimePickerDialog(this, { _, hour, minute ->
            if (isStart) windowStartMinute = hour * 60 + minute
            else windowEndMinute = hour * 60 + minute
            updateWindowLabels()
        }, current / 60, current % 60, false).show()
    }

    private fun updateWindowLabels() {
        binding.tvWindowStart.text = "Start: ${WindowScheduler.formatMinutes(windowStartMinute)}"
        binding.tvWindowEnd.text = "End: ${WindowScheduler.formatMinutes(windowEndMinute)}"
    }

    private fun setupTemplateChips() {
        vm.templates.forEach { (template, label) ->
            val chip = Chip(this).apply {
                text = label
                isCheckable = true
                setOnCheckedChangeListener { _, checked ->
                    if (checked) {
                        selectedTemplate = template
                        binding.etIntervalMinutes.setText(vm.defaultIntervalFor(template).toString())
                        if (binding.etLabel.text.isNullOrBlank()) {
                            binding.etLabel.setText(vm.defaultLabelFor(template))
                        }
                        // Auto-set weekdays window for work-related presets
                        if (template != null && template != AlarmTemplate.POMODORO_BREAK) {
                            if (activeDaysBitmask == 0) setDayMask(0b0111110)
                            if (!windowEnabled) {
                                binding.switchWindow.isChecked = true
                            }
                        }
                    }
                }
            }
            binding.chipGroupTemplates.addView(chip)
        }
    }

    private fun populate(alarm: AlarmEntity) {
        binding.etLabel.setText(alarm.label)
        binding.etIntervalMinutes.setText(alarm.intervalMinutes.toString())
        binding.switchVibrate.isChecked = alarm.vibrate
        selectedSoundUri = alarm.soundUri
        selectedTemplate = alarm.template
        activeDaysBitmask = alarm.activeDaysBitmask
        windowEnabled = alarm.windowEnabled
        windowStartMinute = alarm.windowStartMinute
        windowEndMinute = alarm.windowEndMinute

        setDayMask(alarm.activeDaysBitmask)
        binding.switchWindow.isChecked = alarm.windowEnabled
        binding.layoutWindowTimes.visibility = if (alarm.windowEnabled) View.VISIBLE else View.GONE

        binding.tvSoundName.text = alarm.soundUri?.let {
            RingtoneManager.getRingtone(this, Uri.parse(it))?.getTitle(this)
        } ?: "Default"
        supportActionBar?.title = "Edit Alarm"
        updateWindowLabels()
    }

    private fun save() {
        val label = binding.etLabel.text.toString().trim().ifBlank { "Alarm" }
        val minutes = binding.etIntervalMinutes.text.toString().toIntOrNull()?.coerceIn(1, 1440) ?: 30
        val alarm = (existingAlarm ?: AlarmEntity(label = "", intervalMinutes = 0)).copy(
            label = label,
            intervalMinutes = minutes,
            soundUri = selectedSoundUri,
            vibrate = binding.switchVibrate.isChecked,
            template = selectedTemplate,
            activeDaysBitmask = activeDaysBitmask,
            windowEnabled = windowEnabled,
            windowStartMinute = windowStartMinute,
            windowEndMinute = if (windowEndMinute > windowStartMinute) windowEndMinute else windowStartMinute + 60,
        )
        vm.save(alarm, isNew = existingAlarm == null)
        finish()
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
    }
}
