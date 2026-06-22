package com.satya.repeatalarm.ui.main

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.satya.repeatalarm.databinding.ActivityMainBinding
import com.satya.repeatalarm.ui.create.CreateEditAlarmActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels()

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* permission result handled; alarm still works via full-screen intent */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        requestNotificationPermission()
        requestExactAlarmPermission()
        requestBatteryOptimizationExemption()

        val adapter = AlarmAdapter(
            onToggle = vm::toggleEnabled,
            onEdit = { alarm ->
                startActivity(
                    Intent(this, CreateEditAlarmActivity::class.java)
                        .putExtra(CreateEditAlarmActivity.EXTRA_ALARM_ID, alarm.id)
                )
            },
            onDelete = vm::delete,
            onStats = { alarm ->
                startActivity(
                    Intent(this, com.satya.repeatalarm.ui.stats.AlarmStatsActivity::class.java)
                        .putExtra(com.satya.repeatalarm.ui.stats.AlarmStatsActivity.EXTRA_ALARM_ID, alarm.id)
                )
            }
        )
        binding.recyclerView.adapter = adapter

        vm.alarms.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.fab.setOnClickListener {
            startActivity(Intent(this, CreateEditAlarmActivity::class.java))
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = getSystemService(AlarmManager::class.java)
            if (!am.canScheduleExactAlarms()) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        .setData(Uri.parse("package:$packageName"))
                )
            }
        }
    }

    private fun requestBatteryOptimizationExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            startActivity(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    .setData(Uri.parse("package:$packageName"))
            )
        }
    }
}
