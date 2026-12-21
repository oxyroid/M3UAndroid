package com.m3u.smartphone.ui.royal

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.m3u.business.playlist.configuration.royal.RoyalRouteTarget
import com.m3u.business.playlist.configuration.royal.RoyalStartupViewModel
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.i18n.R.string
import com.m3u.smartphone.ChangePlaylistActivity
import com.m3u.smartphone.ui.App
import com.m3u.smartphone.ui.AppViewModel

@Composable
fun SmartphoneRoyalRoot(
    appViewModel: AppViewModel,
    skipSplash: Boolean,
) {
    val context = LocalContext.current
    var enteredHome by remember(skipSplash) { mutableStateOf(skipSplash) }
    var activeStalkerConfig by remember { mutableStateOf<StalkerPortalConfig?>(null) }

    if (enteredHome) {
        App(viewModel = appViewModel)
        return
    }

    val stalkerConfig = activeStalkerConfig
    if (stalkerConfig != null) {
        SmartphoneStalkerPortalScreen(
            config = stalkerConfig,
            onSwitchPlaylist = {
                context.startActivity(Intent(context, ChangePlaylistActivity::class.java))
                (context as? Activity)?.finish()
            },
            onOpenHome = {
                activeStalkerConfig = null
                enteredHome = true
            },
        )
        return
    }

    val startupViewModel: RoyalStartupViewModel = hiltViewModel()
    val state by startupViewModel.state.collectAsStateWithLifecycle()
    val playlistFailedText = stringResource(string.feat_splash_playlist_failed)

    BackHandler(enabled = true) {
        startupViewModel.onBackPressed()
    }

    LaunchedEffect(state.routeTarget) {
        when (val target = state.routeTarget) {
            null -> Unit
            RoyalRouteTarget.MainHome -> {
                startupViewModel.consumeRouteTarget()
                enteredHome = true
            }

            RoyalRouteTarget.ChangePlaylist -> {
                if (state.statusMessage != null) {
                    Toast.makeText(context, playlistFailedText, Toast.LENGTH_SHORT).show()
                }
                startupViewModel.consumeRouteTarget()
                context.startActivity(Intent(context, ChangePlaylistActivity::class.java))
                (context as? Activity)?.finish()
            }

            is RoyalRouteTarget.StalkerPortal -> {
                startupViewModel.consumeRouteTarget()
                activeStalkerConfig = target.config
            }

            RoyalRouteTarget.ExitApp -> {
                startupViewModel.consumeRouteTarget()
                (context as? Activity)?.let(::exitApplicationCleanly)
            }
        }
    }

    SmartphoneRoyalSplashScreen(
        state = state,
        onContinueFromNotice = startupViewModel::continueFromNotice,
        onReload = startupViewModel::reload,
        onOpenWebsite = { url -> openExternalUrlSafely(context, url) },
        onOpenTelegram = { url -> openExternalUrlSafely(context, url) },
        onManagePlaylists = startupViewModel::openChangePlaylist,
        onContinueOffline = startupViewModel::continueOfflineToHome,
        onExitApp = {
            (context as? Activity)?.let(::exitApplicationCleanly)
        },
        onDismissExitDialog = startupViewModel::dismissExitDialog,
    )
}
