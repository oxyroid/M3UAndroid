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
import com.m3u.business.playlist.configuration.royal.RoyalHomeViewModel
import com.m3u.business.channel.royal.RoyalLiveViewModel
import com.m3u.business.playlist.configuration.royal.RoyalRouteTarget
import com.m3u.business.playlist.configuration.royal.RoyalStartupViewModel
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.i18n.R.string
import com.m3u.smartphone.ChangePlaylistActivity
import com.m3u.smartphone.ui.App
import com.m3u.smartphone.ui.AppViewModel

private enum class SmartphoneRoyalDestination {
    HOME,
    LIVE,
    LEGACY_LIBRARY,
}

@Composable
fun SmartphoneRoyalRoot(
    appViewModel: AppViewModel,
    skipSplash: Boolean,
) {
    val context = LocalContext.current
    var enteredHome by remember(skipSplash) { mutableStateOf(skipSplash) }
    var destination by remember { mutableStateOf(SmartphoneRoyalDestination.HOME) }
    var activeStalkerConfig by remember { mutableStateOf<StalkerPortalConfig?>(null) }

    if (enteredHome) {
        when (destination) {
            SmartphoneRoyalDestination.HOME -> {
                val homeViewModel: RoyalHomeViewModel = hiltViewModel()
                val homeState by homeViewModel.state.collectAsStateWithLifecycle()
                SmartphoneRoyalHomeScreen(
                    state = homeState,
                    onOpenLive = { destination = SmartphoneRoyalDestination.LIVE },
                    onOpenMovies = { destination = SmartphoneRoyalDestination.LEGACY_LIBRARY },
                    onOpenSeries = { destination = SmartphoneRoyalDestination.LEGACY_LIBRARY },
                    onOpenSports = { destination = SmartphoneRoyalDestination.LIVE },
                    onOpenChangePlaylist = {
                        context.startActivity(Intent(context, ChangePlaylistActivity::class.java))
                        (context as? Activity)?.finish()
                    },
                    onOpenSettings = { destination = SmartphoneRoyalDestination.LEGACY_LIBRARY },
                    onOpenAccount = homeViewModel::openAccountDialog,
                    onDismissAccount = homeViewModel::dismissAccountDialog,
                    onReload = homeViewModel::reload,
                    onRequestExit = homeViewModel::openExitDialog,
                    onDismissExit = homeViewModel::dismissExitDialog,
                    onConfirmExit = {
                        homeViewModel.dismissExitDialog()
                        (context as? Activity)?.let(::exitApplicationCleanly)
                    },
                    onStatusMessageShown = homeViewModel::clearStatusMessage,
                )
            }

            SmartphoneRoyalDestination.LIVE -> {
                val liveViewModel: RoyalLiveViewModel = hiltViewModel()
                val liveState by liveViewModel.state.collectAsStateWithLifecycle()
                val player by liveViewModel.player.collectAsStateWithLifecycle()
                val isPlaying by liveViewModel.isPlaying.collectAsStateWithLifecycle()
                SmartphoneRoyalLiveScreen(
                    state = liveState,
                    player = player,
                    isPlaying = isPlaying,
                    onNavigateHome = { destination = SmartphoneRoyalDestination.HOME },
                    onNavigateMovies = { destination = SmartphoneRoyalDestination.LEGACY_LIBRARY },
                    onNavigateSeries = { destination = SmartphoneRoyalDestination.LEGACY_LIBRARY },
                    onSelectCategory = liveViewModel::selectCategory,
                    onSelectChannel = liveViewModel::selectChannel,
                    onEnterFullscreen = liveViewModel::enterFullscreen,
                    onExitFullscreen = liveViewModel::exitFullscreen,
                    onToggleChannelsOnly = liveViewModel::toggleChannelsOnlyMode,
                    onPlayNext = liveViewModel::playNextChannel,
                    onPlayPrevious = liveViewModel::playPreviousChannel,
                    onTogglePlayPause = liveViewModel::togglePlayPause,
                    onSeekBy = liveViewModel::seekBy,
                    onToggleFavorite = liveViewModel::toggleFavorite,
                    onSearchQueryChange = liveViewModel::updateSearchQuery,
                    onOpenSortDialog = liveViewModel::openSortDialog,
                    onDismissSortDialog = liveViewModel::dismissSortDialog,
                    onApplySort = liveViewModel::applySort,
                    onReleasePlayer = liveViewModel::releasePlayer,
                )
            }

            SmartphoneRoyalDestination.LEGACY_LIBRARY -> {
                BackHandler(enabled = true) {
                    destination = SmartphoneRoyalDestination.HOME
                }
                App(viewModel = appViewModel)
            }
        }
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
                destination = SmartphoneRoyalDestination.HOME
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
                destination = SmartphoneRoyalDestination.HOME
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
