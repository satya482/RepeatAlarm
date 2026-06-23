package com.satya.repeatalarm.ui.base

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.satya.repeatalarm.settings.AppSettings

abstract class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val scale = AppSettings.getFontSize(newBase).scale
        val config = Configuration(newBase.resources.configuration).apply { fontScale = scale }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Opt out of edge-to-edge (targetSdk 35 forces it on Android 15+).
        // Without this the status bar overlaps the toolbar and its icons vanish.
        WindowCompat.setDecorFitsSystemWindows(window, true)
        super.onCreate(savedInstanceState)
    }
}
