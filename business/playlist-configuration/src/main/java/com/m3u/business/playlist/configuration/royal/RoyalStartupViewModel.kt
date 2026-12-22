package com.m3u.business.playlist.configuration.royal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalBanLocalizedCopy
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.royal.RoyalAuthOutcome
import com.m3u.data.royal.RoyalAuthRepository
import com.m3u.data.royal.RoyalPlaylistSyncCoordinator
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.royal.RoyalSyncResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RoyalStartupViewModel @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
    private val authRepository: RoyalAuthRepository,
    private val syncCoordinator: RoyalPlaylistSyncCoordinator,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(RoyalStartupUiState())
    val state: StateFlow<RoyalStartupUiState> = _state.asStateFlow()

    private var startupJob: Job? = null
    private var latestAppInfo: AppInfoModel? = null

    init {
        start()
    }

    fun start() {
        startupJob?.cancel()
        startupJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    progressPercent = 8,
                    stage = RoyalSplashStage.IDENTITY,
                    syncedChannelCount = 0,
                    dialog = RoyalDialogState.None,
                    routeTarget = null,
                    statusMessage = null,
                )
            }

            val identity = preferencesStore.ensureDeviceIdentity()
            val languageCode = preferencesStore.getLanguageCode()
            _state.update {
                it.copy(
                    progressPercent = 20,
                    macAddress = identity.macAddress,
                    deviceKey = identity.deviceKey,
                    formFactor = identity.formFactor,
                    densityLabel = identity.densityLabel,
                    languageCode = languageCode,
                    stage = RoyalSplashStage.AUTH,
                )
            }

            val authOutcome = authRepository.authenticate { attempt, maxAttempts ->
                val computedProgress = 25 + ((attempt * 30) / maxAttempts.coerceAtLeast(1))
                _state.update { current ->
                    current.copy(
                        progressPercent = maxOf(current.progressPercent, computedProgress),
                        stage = RoyalSplashStage.AUTH,
                    )
                }
            }

            when (authOutcome) {
                is RoyalAuthOutcome.Failed -> {
                    routeFromLocalPlaylistsOrChangePlaylist()
                }

                is RoyalAuthOutcome.Authenticated -> {
                    val syncedIdentity = preferencesStore.identityFlow.value
                    val appInfo = authOutcome.response.appInfo
                    latestAppInfo = appInfo
                    val telegramUrl = authOutcome.response.notice.tgUrl
                        .trim()
                        .ifEmpty { ROYAL_TELEGRAM_URL }

                    _state.update {
                        it.copy(
                            progressPercent = 70,
                            stage = RoyalSplashStage.SUBSCRIPTION,
                            macAddress = syncedIdentity.macAddress,
                            deviceKey = syncedIdentity.deviceKey,
                            isFromCache = authOutcome.fromCache,
                        )
                    }

                    val decision = RoyalSubscriptionEvaluator.evaluate(
                        banned = authOutcome.response.banned,
                        appInfo = appInfo,
                    )
                    when (decision) {
                        is RoyalSubscriptionDecision.ShowBanned -> {
                            _state.update {
                                it.copy(
                                    progressPercent = 70,
                                    dialog = RoyalDialogState.Banned(
                                        copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                                        macAddress = syncedIdentity.macAddress,
                                        deviceKey = syncedIdentity.deviceKey,
                                        supportUrl = telegramUrl,
                                    ),
                                )
                            }
                        }

                        is RoyalSubscriptionDecision.ShowNotice -> {
                            if (decision.kind == RoyalNoticeKind.NO_PLAYLIST) {
                                routeFromLocalPlaylistsOrChangePlaylist()
                            } else {
                                _state.update {
                                    it.copy(
                                        progressPercent = 75,
                                        dialog = RoyalDialogState.SubscriptionNotice(
                                            kind = decision.kind,
                                            title = decision.title,
                                            description = decision.description,
                                            macAddress = syncedIdentity.macAddress,
                                            deviceKey = syncedIdentity.deviceKey,
                                            canContinue = decision.canContinue,
                                            isTvLike = syncedIdentity.formFactor.isTvLike,
                                            websiteUrl = ROYAL_WEBSITE_URL,
                                            telegramUrl = telegramUrl,
                                        ),
                                    )
                                }
                            }
                        }

                        is RoyalSubscriptionDecision.ProceedToRouting -> {
                            proceedToPlaylistRouting(appInfo)
                        }
                    }
                }
            }
        }
    }

    fun reload() {
        start()
    }

    fun continueFromNotice() {
        val currentDialog = _state.value.dialog
        if (currentDialog !is RoyalDialogState.SubscriptionNotice || !currentDialog.canContinue) {
            return
        }
        val appInfo = latestAppInfo
        _state.update { it.copy(dialog = RoyalDialogState.None) }
        if (currentDialog.kind == RoyalNoticeKind.EXPIRING_SOON && appInfo != null && appInfo.urls.isNotEmpty()) {
            startupJob?.cancel()
            startupJob = viewModelScope.launch {
                proceedToPlaylistRouting(appInfo)
            }
        } else {
            openChangePlaylist()
        }
    }

    fun openChangePlaylist() {
        startupJob?.cancel()
        _state.update {
            it.copy(
                progressPercent = 100,
                stage = RoyalSplashStage.READY,
                dialog = RoyalDialogState.None,
                routeTarget = RoyalRouteTarget.ChangePlaylist,
            )
        }
    }

    fun continueOfflineToHome() {
        startupJob?.cancel()
        _state.update {
            it.copy(
                progressPercent = 100,
                stage = RoyalSplashStage.READY,
                dialog = RoyalDialogState.None,
                routeTarget = RoyalRouteTarget.MainHome,
            )
        }
    }

    fun onBackPressed() {
        val current = _state.value
        when {
            current.dialog is RoyalDialogState.Banned -> {
                _state.update { it.copy(routeTarget = RoyalRouteTarget.ExitApp) }
            }

            current.stage == RoyalSplashStage.SYNC -> {
                openChangePlaylist()
            }

            current.dialog is RoyalDialogState.ExitConfirmation -> {
                _state.update { it.copy(dialog = RoyalDialogState.None) }
            }

            else -> {
                _state.update { it.copy(dialog = RoyalDialogState.ExitConfirmation) }
            }
        }
    }

    fun dismissExitDialog() {
        _state.update { current ->
            if (current.dialog is RoyalDialogState.ExitConfirmation) {
                current.copy(dialog = RoyalDialogState.None)
            } else {
                current
            }
        }
    }

    fun confirmExit() {
        startupJob?.cancel()
        _state.update {
            it.copy(
                dialog = RoyalDialogState.None,
                routeTarget = RoyalRouteTarget.ExitApp,
            )
        }
    }

    fun consumeRouteTarget() {
        _state.update { it.copy(routeTarget = null) }
    }

    private suspend fun routeFromLocalPlaylistsOrChangePlaylist() {
        val localPlaylists = runCatching { playlistRepository.getAll() }.getOrDefault(emptyList())
        val savedStalker = preferencesStore.readStalkerPortal()
        val target = when {
            localPlaylists.isNotEmpty() -> RoyalRouteTarget.MainHome
            savedStalker != null -> RoyalRouteTarget.StalkerPortal(savedStalker)
            else -> RoyalRouteTarget.ChangePlaylist
        }
        _state.update {
            it.copy(
                progressPercent = 100,
                stage = RoyalSplashStage.READY,
                dialog = RoyalDialogState.None,
                routeTarget = target,
            )
        }
    }

    private suspend fun proceedToPlaylistRouting(appInfo: AppInfoModel) {
        val current = _state.value
        val entry = RoyalSubscriptionEvaluator.resolveAutoRouteEntry(
            appInfo = appInfo,
            selectedIndex = preferencesStore.getSelectedPlaylistIndex(),
            isAmazon = current.formFactor == RoyalDeviceFormFactor.AMAZON_TV,
        )
        if (entry == null) {
            routeFromLocalPlaylistsOrChangePlaylist()
            return
        }

        _state.update {
            it.copy(
                progressPercent = 82,
                stage = RoyalSplashStage.SYNC,
                syncedChannelCount = 0,
            )
        }

        val target = RoyalUrlClassifier.classify(
            entry = entry,
            fallbackMac = current.macAddress,
        )
        val result = syncCoordinator.syncAndPrepareTarget(
            target = target,
            forceRefresh = false,
            onChannelCount = { count ->
                _state.update { state ->
                    state.copy(
                        syncedChannelCount = count,
                        progressPercent = minOf(97, 82 + (count / 100)),
                    )
                }
            },
        )
        when (result) {
            is RoyalSyncResult.RoutedToHome -> {
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        routeTarget = RoyalRouteTarget.MainHome,
                    )
                }
            }

            is RoyalSyncResult.RoutedToStalker -> {
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        routeTarget = RoyalRouteTarget.StalkerPortal(result.config),
                    )
                }
            }

            is RoyalSyncResult.Failed -> {
                _state.update {
                    it.copy(
                        progressPercent = 100,
                        stage = RoyalSplashStage.READY,
                        statusMessage = result.message,
                        routeTarget = RoyalRouteTarget.ChangePlaylist,
                    )
                }
            }
        }
    }
}
