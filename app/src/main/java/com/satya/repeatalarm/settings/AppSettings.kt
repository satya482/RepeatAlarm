package com.satya.repeatalarm.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object AppSettings {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "theme"
    private const val KEY_FONT = "font_size"

    enum class ThemeMode { SYSTEM, LIGHT, DARK }
    enum class FontSize(val scale: Float, val label: String) {
        SMALL(0.85f, "Small"),
        NORMAL(1.0f, "Normal"),
        LARGE(1.15f, "Large"),
    }

    fun getTheme(context: Context): ThemeMode {
        val name = prefs(context).getString(KEY_THEME, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(name!!) }.getOrDefault(ThemeMode.SYSTEM)
    }

    fun setTheme(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME, mode.name).apply()
        applyTheme(mode)
    }

    fun applyTheme(mode: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode) {
                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    fun getFontSize(context: Context): FontSize {
        val name = prefs(context).getString(KEY_FONT, FontSize.NORMAL.name)
        return runCatching { FontSize.valueOf(name!!) }.getOrDefault(FontSize.NORMAL)
    }

    fun setFontSize(context: Context, size: FontSize) {
        prefs(context).edit().putString(KEY_FONT, size.name).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
