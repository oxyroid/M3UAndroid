package com.m3u.business.playlist.configuration.royal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.RoyalBanLocalizedCopy
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.RoyalUrlEntry
import com.m3u.core.foundation.util.basic.PlaylistInputKind
import com.m3u.core.foundation.util.basic.normalizePlaylistInputForSubmission
import com.m3u.data.database.model.Playlist
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.royal.RoyalAuthOutcome
import com.m3u.data.royal.RoyalAuthRepository
import com.m3u.data.royal.RoyalPlaylistSyncCoordinator
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.royal.RoyalSyncResult
import com.m3u.data.royal.StalkerPortalGateway
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RoyalChangePlaylistViewModel @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
    private val authRepository: RoyalAuthRepository,
    private val syncCoordinator: RoyalPlaylistSyncCoordinator,
    private val playlistRepository: PlaylistRepository,
    private val stalkerPortalGateway: StalkerPortalGateway,
) : ViewModel() {
    private val _state = MutableStateFlow(
        preferencesStore.readServerNotice().let { notice ->
            RoyalChangePlaylistUiState(
                macAddress = preferencesStore.identityFlow.value.macAddress,
                deviceKey = preferencesStore.identityFlow.value.deviceKey,
                formFactor = preferencesStore.identityFlow.value.formFactor,
                languageCode = preferencesStore.getLanguageCode(),
                remoteUrls = authRepository.getCachedAppInfo()?.urls.orEmpty(),
                selectedIndex = preferencesStore.getSelectedPlaylistIndex(),
                stalkerState = stalkerPortalGateway.sessionState.value,
                noticeTitle = if (notice.msgActive) notice.msgTitle else "",
                noticeBody = if (notice.msgActive) notice.msgBody else "",
            )
        },
    )
    val state: StateFlow<RoyalChangePlaylistUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesStore.identityFlow,
                playlistRepository.observeAll(),
                stalkerPortalGateway.sessionState,
            ) { identity, playlists, stalkerState ->
                Triple(identity, playlists, stalkerState)
            }.collect { (identity, playlists, stalkerState) ->
                _state.update { current ->
                    current.copy(
                        macAddress = identity.macAddress,
                        deviceKey = identity.deviceKey,
                        formFactor = identity.formFactor,
                        localPlaylists = playlists,
                        stalkerState = stalkerState,
                    )
                }
            }
        }
    }

    fun reloadServerPortals() {
        if (_state.value.isBusy) return
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, errorMessage = null) }
            when (val outcome = authRepository.authenticate()) {
                is RoyalAuthOutcome.Failed -> {
                    _state.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = outcome.reason,
                        )
                    }
                }

                is RoyalAuthOutcome.Authenticated -> {
                    val identity = preferencesStore.identityFlow.value
                    val languageCode = preferencesStore.getLanguageCode()
                    if (outcome.response.banned) {
                        val supportUrl = outcome.response.notice.tgUrl
                            .trim()
                            .ifEmpty { ROYAL_TELEGRAM_URL }
                        _state.update {
                            it.copy(
                                isBusy = false,
                                bannedDialog = RoyalDialogState.Banned(
                                    copy = RoyalBanLocalizedCopy.forLanguage(languageCode),
                                    macAddress = identity.macAddress,
                                    deviceKey = identity.deviceKey,
                                    supportUrl = supportUrl,
                                ),
                            )
                        }
                    } else {
                        val notice = outcome.response.notice
                        _state.update {
                            it.copy(
                                isBusy = false,
                                remoteUrls = outcome.response.appInfo.urls,
                                selectedIndex = preferencesStore.getSelectedPlaylistIndex(),
                                noticeTitle = if (notice.msgActive) notice.msgTitle else "",
                                noticeBody = if (notice.msgActive) notice.msgBody else "",
                                errorMessage = null,
                            )
                        }
                    }
                }
            }
        }
    }

    fun activateRemoteUrl(index: Int) {
        val current = _state.value
        val entry = current.remoteUrls.getOrNull(index) ?: return
        if (current.isBusy) return
        preferencesStore.setSelectedPlaylistIndex(index)
        _state.update { it.copy(selectedIndex = index, isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            val target = RoyalUrlClassifier.classify(entry, fallbackMac = current.macAddress)
            handleSyncResult(
                syncCoordinator.syncAndPrepareTarget(target = target, forceRefresh = true),
            )
        }
    }

    fun openLocalPlaylist(playlist: Playlist) {
        viewModelScope.launch {
            stalkerPortalGateway.clearPortal()
            preferencesStore.updateActiveSourceMeta(
                serverUrl = playlist.url,
                isM3u = true,
                sourceId = RoyalUrlClassifier.computeSourceId(playlist.url),
            )
            _state.update { it.copy(navigationTarget = RoyalRouteTarget.MainHome) }
        }
    }

    fun addManualSource(input: RoyalManualSourceInput) {
        if (_state.value.isBusy) return
        val normalizedName = input.name
            .normalizePlaylistInputForSubmission(PlaylistInputKind.TITLE)
            .ifBlank { "Royal Pro" }
        val fallbackMac = _state.value.macAddress

        val target: RoyalPlaylistTarget = when (input) {
            is RoyalManualSourceInput.M3u -> {
                val url = input.url.normalizePlaylistInputForSubmission(PlaylistInputKind.URL)
                RoyalUrlClassifier.classify(
                    entry = RoyalUrlEntry(name = normalizedName, url = url, type = "m3u"),
                    fallbackMac = fallbackMac,
                )
            }

            is RoyalManualSourceInput.Xtream -> {
                val baseUrl = input.serverUrl
                    .normalizePlaylistInputForSubmission(PlaylistInputKind.BASE_URL)
                    .trimEnd('/')
                val username = input.username
                    .normalizePlaylistInputForSubmission(PlaylistInputKind.USERNAME)
                val password = input.password
                    .normalizePlaylistInputForSubmission(PlaylistInputKind.PASSWORD)
                if (baseUrl.isBlank() || username.isBlank() || password.isBlank()) {
                    RoyalPlaylistTarget.Invalid("")
                } else {
                    val normalizedBase = if (baseUrl.startsWith("http://", true) || baseUrl.startsWith("https://", true)) {
                        baseUrl
                    } else {
                        "http://$baseUrl"
                    }
                    RoyalPlaylistTarget.Xtream(
                        title = normalizedName,
                        basicUrl = normalizedBase,
                        username = username,
                        password = password,
                        rawUrl = "$normalizedBase/get.php?username=$username&password=$password",
                    )
                }
            }

            is RoyalManualSourceInput.Stalker -> {
                val portalUrl = input.portalUrl
                    .normalizePlaylistInputForSubmission(PlaylistInputKind.URL)
                val mac = input.macAddress
                    .normalizePlaylistInputForSubmission(PlaylistInputKind.TITLE)
                    .ifBlank { fallbackMac }
                val classified = RoyalUrlClassifier.classify(
                    entry = RoyalUrlEntry(name = normalizedName, url = portalUrl, type = "stalker"),
                    fallbackMac = mac,
                )
                if (classified is RoyalPlaylistTarget.Stalker) {
                    classified.copy(macAddress = mac)
                } else {
                    RoyalPlaylistTarget.Invalid(portalUrl)
                }
            }
        }

        if (target is RoyalPlaylistTarget.Invalid) {
            _state.update { it.copy(errorMessage = "invalid_input") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, errorMessage = null) }
            handleSyncResult(
                syncCoordinator.syncAndPrepareTarget(target = target, forceRefresh = true),
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun consumeNavigationTarget() {
        _state.update { it.copy(navigationTarget = null) }
    }

    fun requestExit() {
        _state.update { it.copy(navigationTarget = RoyalRouteTarget.ExitApp) }
    }

    private fun handleSyncResult(result: RoyalSyncResult) {
        when (result) {
            is RoyalSyncResult.RoutedToHome -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        navigationTarget = RoyalRouteTarget.MainHome,
                    )
                }
            }

            is RoyalSyncResult.RoutedToStalker -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        navigationTarget = RoyalRouteTarget.StalkerPortal(result.config),
                    )
                }
            }

            is RoyalSyncResult.Failed -> {
                _state.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }
}
