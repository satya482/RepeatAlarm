package com.satya.repeatalarm.settings

import android.os.Bundle
import com.satya.repeatalarm.R
import com.satya.repeatalarm.databinding.ActivitySettingsBinding
import com.satya.repeatalarm.ui.base.BaseActivity

class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupTheme()
        setupFontSize()
    }

    private fun setupTheme() {
        val current = AppSettings.getTheme(this)
        binding.rgTheme.check(
            when (current) {
                AppSettings.ThemeMode.SYSTEM -> R.id.rbThemeSystem
                AppSettings.ThemeMode.LIGHT -> R.id.rbThemeLight
                AppSettings.ThemeMode.DARK -> R.id.rbThemeDark
            }
        )
        binding.rgTheme.setOnCheckedChangeListener { _, id ->
            val mode = when (id) {
                R.id.rbThemeLight -> AppSettings.ThemeMode.LIGHT
                R.id.rbThemeDark -> AppSettings.ThemeMode.DARK
                else -> AppSettings.ThemeMode.SYSTEM
            }
            AppSettings.setTheme(this, mode)
        }
    }

    private fun setupFontSize() {
        val current = AppSettings.getFontSize(this)
        binding.rgFontSize.check(
            when (current) {
                AppSettings.FontSize.SMALL -> R.id.rbFontSmall
                AppSettings.FontSize.NORMAL -> R.id.rbFontNormal
                AppSettings.FontSize.LARGE -> R.id.rbFontLarge
            }
        )
        binding.rgFontSize.setOnCheckedChangeListener { _, id ->
            val size = when (id) {
                R.id.rbFontSmall -> AppSettings.FontSize.SMALL
                R.id.rbFontLarge -> AppSettings.FontSize.LARGE
                else -> AppSettings.FontSize.NORMAL
            }
            AppSettings.setFontSize(this, size)
            recreate()  // font scale applies on next attachBaseContext
        }
    }
}
