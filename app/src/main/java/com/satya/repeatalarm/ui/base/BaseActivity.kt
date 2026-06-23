package com.satya.repeatalarm.ui.base

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import com.satya.repeatalarm.settings.AppSettings

abstract class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val scale = AppSettings.getFontSize(newBase).scale
        val config = Configuration(newBase.resources.configuration).apply { fontScale = scale }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }
}
