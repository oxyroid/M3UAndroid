package com.m3u.tv

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistViewModel
import com.m3u.business.playlist.configuration.royal.RoyalRouteTarget
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.tv.royal.TvChangePlaylistScreen
import com.m3u.tv.royal.TvStalkerPortalScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangePlaylistActivity : ComponentActivity() {
    private val viewModel: RoyalChangePlaylistViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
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
                val state by viewModel.state.collectAsStateWithLifecycle()
                var activeStalkerConfig by remember { mutableStateOf<StalkerPortalConfig?>(null) }

                LaunchedEffect(state.navigationTarget) {
                    when (val target = state.navigationTarget) {
                        null -> Unit
                        RoyalRouteTarget.MainHome -> {
                            viewModel.consumeNavigationTarget()
                            openMainHome()
                        }

                        is RoyalRouteTarget.StalkerPortal -> {
                            viewModel.consumeNavigationTarget()
                            activeStalkerConfig = target.config
                        }

                        RoyalRouteTarget.ChangePlaylist -> {
                            viewModel.consumeNavigationTarget()
                        }

                        RoyalRouteTarget.ExitApp -> {
                            viewModel.consumeNavigationTarget()
                            exitApplicationCleanly(this@ChangePlaylistActivity)
                        }
                    }
                }

                val stalkerConfig = activeStalkerConfig
                if (stalkerConfig != null) {
                    TvStalkerPortalScreen(
                        config = stalkerConfig,
                        onSwitchPlaylist = { activeStalkerConfig = null },
                        onOpenHome = ::openMainHome,
                    )
                } else {
                    TvChangePlaylistScreen(
                        state = state,
                        onReload = viewModel::reloadServerPortals,
                        onActivateRemote = viewModel::activateRemoteUrl,
                        onOpenLocal = viewModel::openLocalPlaylist,
                        onAddManualSource = viewModel::addManualSource,
                        onOpenHome = ::openMainHome,
                        onOpenTelegram = { url -> openExternalUrlSafely(this, url) },
                        onExitApp = { exitApplicationCleanly(this) },
                        onDismissError = viewModel::clearError,
                    )
                }
            }
        }
    }

    private fun openMainHome() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_ROYAL_SKIP_SPLASH, true)
        }
        startActivity(intent)
        finish()
    }
}
