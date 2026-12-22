package com.m3u.business.playlist.configuration.royal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.ROYAL_APP_VERSION
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.data.database.model.isSeries
import com.m3u.data.database.model.isVod
import com.m3u.data.repository.channel.ChannelRepository
import com.m3u.data.repository.playlist.PlaylistRefreshReason
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.royal.RoyalAuthOutcome
import com.m3u.data.royal.RoyalAuthRepository
import com.m3u.data.royal.RoyalPreferencesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class RoyalHomeUiState(
    val macAddress: String = "",
    val deviceKey: String = "",
    val formFactor: RoyalDeviceFormFactor = RoyalDeviceFormFactor.MOBILE,
    val appVersion: String = ROYAL_APP_VERSION,
    val accountState: String = "Active",
    val expiryDate: String = "Undefined",
    val playlistExpiryDate: String = "Undefined",
    val activePlaylistTitle: String = "",
    val totalPlaylists: Int = 0,
    val liveCount: Int = 0,
    val moviesCount: Int = 0,
    val seriesCount: Int = 0,
    val favoriteCount: Int = 0,
    val bannerMessageTitle: String = "",
    val bannerMessageBody: String = "",
    val isReloading: Boolean = false,
    val showAccountDialog: Boolean = false,
    val showExitDialog: Boolean = false,
    val statusMessage: String? = null,
)

@HiltViewModel
class RoyalHomeViewModel @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
    private val authRepository: RoyalAuthRepository,
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<RoyalHomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesStore.identityFlow,
                playlistRepository.observeAllCounts(),
                channelRepository.observeAllFavorite(),
            ) { identity, counts, favorites ->
                val playlists = counts.keys.toList()
                val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
                val activePlaylist = playlists.getOrNull(selectedIndex) ?: playlists.firstOrNull()
                var liveCount = 0
                var moviesCount = 0
                var seriesCount = 0
                counts.forEach { (playlist, count) ->
                    when {
                        playlist.isSeries -> seriesCount += count
                        playlist.isVod -> moviesCount += count
                        else -> liveCount += count
                    }
                }
                val appInfo = preferencesStore.readCachedAppInfo()
                val notice = preferencesStore.readServerNotice()
                val accountState = resolveAccountStateLabel(appInfo?.isTrial, appInfo?.expiredDate)
                Triple(
                    identity,
                    AccountSnapshot(
                        accountState = accountState,
                        expiryDate = appInfo?.expiredDate?.trim().orEmpty().ifBlank { "Undefined" },
                        playlistExpiryDate = activePlaylist?.title?.ifBlank { "Active" } ?: "Undefined",
                        activePlaylistTitle = activePlaylist?.title.orEmpty(),
                        totalPlaylists = playlists.size,
                        liveCount = liveCount,
                        moviesCount = moviesCount,
                        seriesCount = seriesCount,
                        favoriteCount = favorites.size,
                        bannerTitle = notice.msgTitle,
                        bannerBody = notice.msgBody,
                    ),
                    Unit,
                )
            }.collect { (identity, snapshot, _) ->
                _state.update { current ->
                    current.copy(
                        macAddress = identity.macAddress,
                        deviceKey = identity.deviceKey,
                        formFactor = identity.formFactor,
                        accountState = snapshot.accountState,
                        expiryDate = snapshot.expiryDate,
                        playlistExpiryDate = snapshot.playlistExpiryDate,
                        activePlaylistTitle = snapshot.activePlaylistTitle,
                        totalPlaylists = snapshot.totalPlaylists,
                        liveCount = snapshot.liveCount,
                        moviesCount = snapshot.moviesCount,
                        seriesCount = snapshot.seriesCount,
                        favoriteCount = snapshot.favoriteCount,
                        bannerMessageTitle = snapshot.bannerTitle,
                        bannerMessageBody = snapshot.bannerBody,
                    )
                }
            }
        }
    }

    fun reload() {
        if (_state.value.isReloading) return
        viewModelScope.launch {
            _state.update { it.copy(isReloading = true, statusMessage = null) }
            val authResult = authRepository.authenticate()
            val playlists = runCatching { playlistRepository.getAll() }.getOrDefault(emptyList())
            val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
            val activePlaylist = playlists.getOrNull(selectedIndex) ?: playlists.firstOrNull()
            if (activePlaylist != null) {
                runCatching {
                    playlistRepository.refresh(
                        url = activePlaylist.url,
                        reason = PlaylistRefreshReason.USER,
                    )
                }
            }
            val message = when (authResult) {
                is RoyalAuthOutcome.Authenticated -> "Playlist reloaded"
                is RoyalAuthOutcome.Failed -> "Refreshed local playlist"
            }
            _state.update {
                it.copy(
                    isReloading = false,
                    statusMessage = message,
                )
            }
        }
    }

    fun openAccountDialog() {
        _state.update { it.copy(showAccountDialog = true) }
    }

    fun dismissAccountDialog() {
        _state.update { it.copy(showAccountDialog = false) }
    }

    fun openExitDialog() {
        _state.update { it.copy(showExitDialog = true) }
    }

    fun dismissExitDialog() {
        _state.update { it.copy(showExitDialog = false) }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun buildInitialState(): RoyalHomeUiState {
        val identity = preferencesStore.ensureDeviceIdentity()
        val appInfo = preferencesStore.readCachedAppInfo()
        val notice = preferencesStore.readServerNotice()
        return RoyalHomeUiState(
            macAddress = identity.macAddress,
            deviceKey = identity.deviceKey,
            formFactor = identity.formFactor,
            appVersion = ROYAL_APP_VERSION,
            accountState = resolveAccountStateLabel(appInfo?.isTrial, appInfo?.expiredDate),
            expiryDate = appInfo?.expiredDate?.trim().orEmpty().ifBlank { "Undefined" },
            bannerMessageTitle = notice.msgTitle,
            bannerMessageBody = notice.msgBody,
        )
    }

    private fun resolveAccountStateLabel(isTrial: Int?, expireDate: String?): String = when {
        isTrial == 2 -> "Active"
        isTrial == 1 -> "Trial"
        !expireDate.isNullOrBlank() -> "Active"
        else -> "Local"
    }

    private data class AccountSnapshot(
        val accountState: String,
        val expiryDate: String,
        val playlistExpiryDate: String,
        val activePlaylistTitle: String,
        val totalPlaylists: Int,
        val liveCount: Int,
        val moviesCount: Int,
        val seriesCount: Int,
        val favoriteCount: Int,
        val bannerTitle: String,
        val bannerBody: String,
    )
}
