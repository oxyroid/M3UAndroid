package com.m3u.smartphone

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistViewModel
import com.m3u.business.playlist.configuration.royal.RoyalRouteTarget
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.smartphone.ui.common.helper.Helper
import com.m3u.smartphone.ui.common.internal.Toolkit
import com.m3u.smartphone.ui.royal.SmartphoneChangePlaylistScreen
import com.m3u.smartphone.ui.royal.SmartphoneStalkerPortalScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangePlaylistActivity : ComponentActivity() {
    private val viewModel: RoyalChangePlaylistViewModel by viewModels()
    private val helper: Helper = Helper(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        super.onCreate(savedInstanceState)
        setContent {
            Toolkit(helper = helper, alwaysUseDarkTheme = true) {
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
                    SmartphoneStalkerPortalScreen(
                        config = stalkerConfig,
                        onSwitchPlaylist = { activeStalkerConfig = null },
                        onOpenHome = ::openMainHome,
                    )
                } else {
                    SmartphoneChangePlaylistScreen(
                        state = state,
                        onReload = viewModel::reloadServerPortals,
                        onActivateRemote = viewModel::activateRemoteUrl,
                        onOpenLocal = viewModel::openLocalPlaylist,
                        onAddManualSource = viewModel::addManualSource,
                        onOpenHome = ::openMainHome,
                        onOpenWebsite = { url -> openExternalUrlSafely(this, url) },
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
