package com.m3u.tv

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.core.foundation.royal.ui.RoyalDebugCrashGuardScreen
import com.m3u.core.foundation.royal.ui.enforceRoyalLandscape
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.tv.royal.TvRoyalRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var skipSplash by mutableStateOf(false)
    private var pendingCrash by mutableStateOf<RoyalCrashReport?>(null)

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
        enforceRoyalLandscape(this)
        skipSplash = intent?.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false) == true
        if (BuildConfig.DEBUG) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = TvColors.Focus,
                    onPrimary = TvColors.OnFocus,
                    secondary = TvColors.Accent,
                    background = TvColors.Background,
                    onBackground = TvColors.TextPrimary,
                    surface = TvColors.Surface,
                    onSurface = TvColors.TextPrimary,
                    surfaceVariant = TvColors.SurfaceRaised,
                    onSurfaceVariant = TvColors.TextSecondary,
                ),
            ) {
                Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
                        TvRoyalRoot(skipSplash = skipSplash)
                    }
                }
            }
        }
    }
}
