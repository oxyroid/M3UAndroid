package com.m3u.tv.royal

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
import com.m3u.business.channel.royal.RoyalLiveViewModel
import com.m3u.business.channel.royal.RoyalMediaViewModel
import com.m3u.business.channel.royal.RoyalSearchAndExtrasViewModel
import com.m3u.business.channel.royal.RoyalVodKind
import com.m3u.business.playlist.configuration.royal.RoyalHomeViewModel
import com.m3u.business.playlist.configuration.royal.RoyalRouteTarget
import com.m3u.business.playlist.configuration.royal.RoyalSettingsViewModel
import com.m3u.business.playlist.configuration.royal.RoyalStartupViewModel
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.i18n.R.string
import com.m3u.tv.ChangePlaylistActivity

private enum class TvRoyalDestination {
    HOME,
    LIVE,
    MEDIA,
    SETTINGS,
    SEARCH,
    CATCH_UP,
    SPORT,
}

@Composable
fun TvRoyalRoot(
    skipSplash: Boolean,
) {
    val context = LocalContext.current
    var enteredHome by remember(skipSplash) { mutableStateOf(skipSplash) }
    var destination by remember { mutableStateOf(TvRoyalDestination.HOME) }
    var activeStalkerConfig by remember { mutableStateOf<StalkerPortalConfig?>(null) }

    if (enteredHome) {
        val homeViewModel: RoyalHomeViewModel = hiltViewModel()
        val liveViewModel: RoyalLiveViewModel = hiltViewModel()
        val mediaViewModel: RoyalMediaViewModel = hiltViewModel()
        val settingsViewModel: RoyalSettingsViewModel = hiltViewModel()
        val extrasViewModel: RoyalSearchAndExtrasViewModel = hiltViewModel()

        val openChangePlaylist: () -> Unit = {
            context.startActivity(Intent(context, ChangePlaylistActivity::class.java))
            (context as? Activity)?.finish()
        }

        when (destination) {
            TvRoyalDestination.HOME -> {
                val homeState by homeViewModel.state.collectAsStateWithLifecycle()
                TvRoyalHomeScreen(
                    state = homeState,
                    onOpenLive = { destination = TvRoyalDestination.LIVE },
                    onOpenMovies = {
                        mediaViewModel.openCatalog(RoyalVodKind.MOVIE)
                        destination = TvRoyalDestination.MEDIA
                    },
                    onOpenSeries = {
                        mediaViewModel.openCatalog(RoyalVodKind.SERIES)
                        destination = TvRoyalDestination.MEDIA
                    },
                    onOpenSports = { destination = TvRoyalDestination.SPORT },
                    onOpenChangePlaylist = openChangePlaylist,
                    onOpenSettings = { destination = TvRoyalDestination.SETTINGS },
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

            TvRoyalDestination.LIVE -> {
                val liveState by liveViewModel.state.collectAsStateWithLifecycle()
                val player by liveViewModel.player.collectAsStateWithLifecycle()
                val isPlaying by liveViewModel.isPlaying.collectAsStateWithLifecycle()
                TvRoyalLiveScreen(
                    state = liveState,
                    player = player,
                    isPlaying = isPlaying,
                    onNavigateHome = { destination = TvRoyalDestination.HOME },
                    onNavigateMovies = {
                        mediaViewModel.openCatalog(RoyalVodKind.MOVIE)
                        destination = TvRoyalDestination.MEDIA
                    },
                    onNavigateSeries = {
                        mediaViewModel.openCatalog(RoyalVodKind.SERIES)
                        destination = TvRoyalDestination.MEDIA
                    },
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
                    onOpenSearch = {
                        extrasViewModel.refreshCatalogIndex()
                        destination = TvRoyalDestination.SEARCH
                    },
                    onOpenCatchUp = { channel ->
                        extrasViewModel.loadCatchUpForChannel(channel)
                        destination = TvRoyalDestination.CATCH_UP
                    },
                )
            }

            TvRoyalDestination.MEDIA -> {
                val mediaState by mediaViewModel.state.collectAsStateWithLifecycle()
                val player by mediaViewModel.player.collectAsStateWithLifecycle()
                val isPlaying by mediaViewModel.isPlaying.collectAsStateWithLifecycle()
                TvRoyalMediaScreen(
                    state = mediaState,
                    player = player,
                    isPlaying = isPlaying,
                    onNavigateHome = { destination = TvRoyalDestination.HOME },
                    onNavigateLive = { destination = TvRoyalDestination.LIVE },
                    onSwitchKind = mediaViewModel::openCatalog,
                    onOpenSearch = {
                        extrasViewModel.refreshCatalogIndex()
                        destination = TvRoyalDestination.SEARCH
                    },
                    onSelectCategory = mediaViewModel::selectCategory,
                    onSearchQueryChange = mediaViewModel::updateSearchQuery,
                    onCycleSort = mediaViewModel::cycleSort,
                    onOpenInfo = mediaViewModel::openInfo,
                    onOpenSeasons = mediaViewModel::openSeasons,
                    onPlayMovie = mediaViewModel::playSelectedMovie,
                    onPlayEpisode = mediaViewModel::playEpisode,
                    onNextEpisode = mediaViewModel::playNextEpisode,
                    onPrevEpisode = mediaViewModel::playPreviousEpisode,
                    onTogglePlayPause = mediaViewModel::togglePlayPause,
                    onSeekBy = mediaViewModel::seekBy,
                    onCycleSpeed = mediaViewModel::cycleSpeed,
                    onOpenTrackDialog = mediaViewModel::openTrackDialog,
                    onDismissTrackDialog = mediaViewModel::dismissTrackDialog,
                    onSelectTrack = mediaViewModel::selectTrack,
                    onDisableSubtitles = mediaViewModel::disableSubtitles,
                    onToggleFavorite = mediaViewModel::toggleFavorite,
                    onNavigateBackStage = mediaViewModel::navigateBackStage,
                    onReleasePlayer = mediaViewModel::releasePlayer,
                )
            }

            TvRoyalDestination.SETTINGS -> {
                val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
                TvRoyalSettingsScreen(
                    state = settingsState,
                    onBack = { destination = TvRoyalDestination.HOME },
                    onOpenChangePlaylist = openChangePlaylist,
                    onOpenParentPin = settingsViewModel::openParentPinDialog,
                    onDismissParentPin = settingsViewModel::dismissParentPinDialog,
                    onSaveParentPin = settingsViewModel::saveParentalControl,
                    onCycleLanguage = settingsViewModel::cycleLanguage,
                    onToggleStreamFormat = settingsViewModel::toggleStreamFormat,
                    onToggleExternalPlayer = settingsViewModel::toggleExternalPlayer,
                    onToggleAutoRefresh = settingsViewModel::toggleAutoRefresh,
                    onToggleTimeFormat = settingsViewModel::toggleTimeFormat,
                    onOpenSubtitleDialog = settingsViewModel::openSubtitleDialog,
                    onDismissSubtitleDialog = settingsViewModel::dismissSubtitleDialog,
                    onSaveSubtitleStyle = settingsViewModel::updateSubtitleStyle,
                    onOpenHideCategories = settingsViewModel::openHideCategoriesDialog,
                    onDismissHideCategories = settingsViewModel::dismissHideCategoriesDialog,
                    onToggleCategoryHidden = settingsViewModel::toggleCategoryHidden,
                    onClearWatchHistory = settingsViewModel::clearWatchHistory,
                    onCycleDeviceType = settingsViewModel::cycleDeviceType,
                    onStatusMessageShown = settingsViewModel::clearStatusMessage,
                )
            }

            TvRoyalDestination.SEARCH -> {
                val searchState by extrasViewModel.searchState.collectAsStateWithLifecycle()
                TvRoyalSearchScreen(
                    state = searchState,
                    onQueryChange = extrasViewModel::updateSearchQuery,
                    onOpenLiveChannel = { channel ->
                        liveViewModel.selectChannel(channel)
                        destination = TvRoyalDestination.LIVE
                    },
                    onOpenMovie = { movie ->
                        mediaViewModel.openItemDirectly(movie, RoyalVodKind.MOVIE)
                        destination = TvRoyalDestination.MEDIA
                    },
                    onOpenSeries = { series ->
                        mediaViewModel.openItemDirectly(series, RoyalVodKind.SERIES)
                        destination = TvRoyalDestination.MEDIA
                    },
                    onBack = { destination = TvRoyalDestination.HOME },
                )
            }

            TvRoyalDestination.CATCH_UP -> {
                val catchUpState by extrasViewModel.catchUpState.collectAsStateWithLifecycle()
                TvRoyalCatchUpScreen(
                    state = catchUpState,
                    onPlayLive = {
                        catchUpState.channel?.let(liveViewModel::selectChannel)
                        destination = TvRoyalDestination.LIVE
                    },
                    onBack = { destination = TvRoyalDestination.LIVE },
                )
            }

            TvRoyalDestination.SPORT -> {
                val extrasState by extrasViewModel.extrasState.collectAsStateWithLifecycle()
                TvRoyalSportScreen(
                    state = extrasState,
                    onOpenLive = { destination = TvRoyalDestination.LIVE },
                    onBack = { destination = TvRoyalDestination.HOME },
                )
            }
        }
        return
    }

    val stalkerConfig = activeStalkerConfig
    if (stalkerConfig != null) {
        TvStalkerPortalScreen(
            config = stalkerConfig,
            onSwitchPlaylist = {
                context.startActivity(Intent(context, ChangePlaylistActivity::class.java))
                (context as? Activity)?.finish()
            },
            onOpenHome = {
                activeStalkerConfig = null
                destination = TvRoyalDestination.HOME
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
                destination = TvRoyalDestination.HOME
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

    TvRoyalSplashScreen(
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
