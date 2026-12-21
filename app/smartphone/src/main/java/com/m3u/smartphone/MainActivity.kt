package com.m3u.smartphone

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.smartphone.ui.AppViewModel
import com.m3u.smartphone.ui.common.helper.Helper
import com.m3u.smartphone.ui.common.internal.Toolkit
import com.m3u.smartphone.ui.royal.SmartphoneRoyalRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: AppViewModel by viewModels()

    private val helper: Helper = Helper(this)
    private var skipSplash by mutableStateOf(false)

    override fun onResume() {
        super.onResume()
        helper.applyConfiguration()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        helper.applyConfiguration()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false)) {
            skipSplash = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        skipSplash = intent.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false)
        super.onCreate(savedInstanceState)
        setContent {
            Toolkit(helper) {
                SmartphoneRoyalRoot(
                    appViewModel = viewModel,
                    skipSplash = skipSplash,
                )
            }
        }
    }
}
