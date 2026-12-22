package com.m3u.smartphone

import android.content.Intent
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
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.core.foundation.royal.ui.RoyalDebugCrashGuardScreen
import com.m3u.core.foundation.royal.ui.enforceRoyalLandscape
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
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
    private var pendingCrash by mutableStateOf<RoyalCrashReport?>(null)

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
        if (BuildConfig.DEBUG && intent.getBooleanExtra(EXTRA_ROYAL_SHOW_CRASH_GUARD, false)) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        enforceRoyalLandscape(this)
        skipSplash = intent?.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false) == true
        if (BuildConfig.DEBUG) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
        super.onCreate(savedInstanceState)
        setContent {
            val crashReport = if (BuildConfig.DEBUG) pendingCrash else null
            if (crashReport != null) {
                RoyalDebugCrashGuardScreen(
                    report = crashReport,
                    onContinueToSplash = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        skipSplash = false
                    },
                    onContinueToChangePlaylist = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        startActivity(Intent(this@MainActivity, ChangePlaylistActivity::class.java))
                        finish()
                    },
                    onExitApp = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        exitApplicationCleanly(this@MainActivity)
                    },
                )
            } else {
                Toolkit(helper) {
                    SmartphoneRoyalRoot(
                        appViewModel = viewModel,
                        skipSplash = skipSplash,
                    )
                }
            }
        }
    }
}
