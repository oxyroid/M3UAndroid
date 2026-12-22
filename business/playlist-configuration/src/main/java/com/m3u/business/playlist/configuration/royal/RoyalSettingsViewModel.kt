package com.m3u.business.playlist.configuration.royal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.ROYAL_APP_VERSION
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalExternalPlayerOption
import com.m3u.core.foundation.royal.RoyalSettingsState
import com.m3u.core.foundation.royal.RoyalStreamFormat
import com.m3u.data.database.model.Playlist
import com.m3u.data.repository.playlist.PlaylistRepository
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
data class RoyalCategoryVisibilityItem(
    val playlistUrl: String,
    val categoryName: String,
    val hidden: Boolean,
)

@Immutable
data class RoyalSettingsUiState(
    val macAddress: String = "",
    val deviceKey: String = "",
    val appVersion: String = ROYAL_APP_VERSION,
    val serverAppVersion: String = ROYAL_APP_VERSION,
    val apkUpdateLink: String = "",
    val settings: RoyalSettingsState = RoyalSettingsState(),
    val activePlaylist: Playlist? = null,
    val categories: List<RoyalCategoryVisibilityItem> = emptyList(),
    val showParentPinDialog: Boolean = false,
    val showSubtitleDialog: Boolean = false,
    val showHideCategoriesDialog: Boolean = false,
    val statusMessage: String? = null,
)

@HiltViewModel
class RoyalSettingsViewModel @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<RoyalSettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesStore.identityFlow,
                preferencesStore.settingsFlow,
                playlistRepository.observeAll(),
            ) { identity, settings, playlists ->
                val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
                val active = playlists.getOrNull(selectedIndex) ?: playlists.firstOrNull()
                Triple(identity, settings, active)
            }.collect { (identity, settings, activePlaylist) ->
                val appInfo = preferencesStore.readCachedAppInfo()
                _state.update { current ->
                    current.copy(
                        macAddress = identity.macAddress,
                        deviceKey = identity.deviceKey,
                        serverAppVersion = appInfo?.appVersion?.ifBlank { ROYAL_APP_VERSION } ?: ROYAL_APP_VERSION,
                        apkUpdateLink = appInfo?.apkLink.orEmpty(),
                        settings = settings,
                        activePlaylist = activePlaylist,
                    )
                }
            }
        }
    }

    fun openParentPinDialog() {
        _state.update { it.copy(showParentPinDialog = true) }
    }

    fun dismissParentPinDialog() {
        _state.update { it.copy(showParentPinDialog = false) }
    }

    fun saveParentalControl(enabled: Boolean, pin: String) {
        val cleanPin = pin.filter(Char::isDigit).take(4).ifBlank { "0000" }
        preferencesStore.updateSettings {
            it.copy(
                parentControlEnabled = enabled,
                parentControlPin = cleanPin,
            )
        }
        _state.update {
            it.copy(
                showParentPinDialog = false,
                statusMessage = if (enabled) "Parental control enabled" else "Parental control disabled",
            )
        }
    }

    fun cycleLanguage() {
        val supported = listOf("en", "fr", "ar", "es")
        preferencesStore.updateSettings { current ->
            val nextIdx = (supported.indexOf(current.languageCode) + 1) % supported.size
            current.copy(languageCode = supported[nextIdx])
        }
        _state.update { it.copy(statusMessage = "Language updated") }
    }

    fun toggleStreamFormat() {
        preferencesStore.updateSettings { current ->
            val next = if (current.streamFormat == RoyalStreamFormat.TS) {
                RoyalStreamFormat.HLS
            } else {
                RoyalStreamFormat.TS
            }
            current.copy(streamFormat = next)
        }
    }

    fun toggleExternalPlayer() {
        preferencesStore.updateSettings { current ->
            val next = if (current.externalPlayer == RoyalExternalPlayerOption.INTERNAL) {
                RoyalExternalPlayerOption.SYSTEM_CHOOSER
            } else {
                RoyalExternalPlayerOption.INTERNAL
            }
            current.copy(externalPlayer = next)
        }
    }

    fun toggleAutoRefresh() {
        preferencesStore.updateSettings { current ->
            current.copy(autoRefreshPlaylist = !current.autoRefreshPlaylist)
        }
    }

    fun toggleTimeFormat() {
        preferencesStore.updateSettings { current ->
            current.copy(use24HourTime = !current.use24HourTime)
        }
    }

    fun cycleDeviceType() {
        val options = listOf(
            RoyalDeviceFormFactor.TV,
            RoyalDeviceFormFactor.MOBILE,
            RoyalDeviceFormFactor.TABLET,
        )
        preferencesStore.updateSettings { current ->
            val nextIdx = (options.indexOf(current.deviceFormFactor) + 1) % options.size
            current.copy(deviceFormFactor = options[nextIdx])
        }
    }

    fun openSubtitleDialog() {
        _state.update { it.copy(showSubtitleDialog = true) }
    }

    fun dismissSubtitleDialog() {
        _state.update { it.copy(showSubtitleDialog = false) }
    }

    fun updateSubtitleStyle(sizeSp: Int, textColorHex: String, backgroundColorHex: String) {
        preferencesStore.updateSettings { current ->
            current.copy(
                subtitleTextSizeSp = sizeSp.coerceIn(12, 34),
                subtitleTextColorHex = textColorHex,
                subtitleBackgroundColorHex = backgroundColorHex,
            )
        }
        _state.update {
            it.copy(
                showSubtitleDialog = false,
                statusMessage = "Subtitle settings saved",
            )
        }
    }

    fun openHideCategoriesDialog() {
        val active = _state.value.activePlaylist
        if (active == null) {
            _state.update { it.copy(statusMessage = "No active playlist") }
            return
        }
        viewModelScope.launch {
            val withChannels = runCatching {
                playlistRepository.getPlaylistWithChannels(active.url)
            }.getOrNull()
            val hiddenSet = active.hiddenCategories.toSet()
            val allCategories = withChannels?.channels
                ?.map { it.category.trim().ifBlank { "General" } }
                ?.distinct()
                ?.sortedBy { it.lowercase() }
                .orEmpty()
                .map { name ->
                    RoyalCategoryVisibilityItem(
                        playlistUrl = active.url,
                        categoryName = name,
                        hidden = name in hiddenSet,
                    )
                }
            _state.update {
                it.copy(
                    categories = allCategories,
                    showHideCategoriesDialog = true,
                )
            }
        }
    }

    fun dismissHideCategoriesDialog() {
        _state.update { it.copy(showHideCategoriesDialog = false) }
    }

    fun toggleCategoryHidden(item: RoyalCategoryVisibilityItem) {
        viewModelScope.launch {
            runCatching {
                playlistRepository.hideOrUnhideCategory(item.playlistUrl, item.categoryName)
            }
            _state.update { current ->
                current.copy(
                    categories = current.categories.map { entry ->
                        if (entry.categoryName == item.categoryName) {
                            entry.copy(hidden = !entry.hidden)
                        } else {
                            entry
                        }
                    },
                )
            }
        }
    }

    fun clearWatchHistory() {
        preferencesStore.clearAllResumePoints()
        _state.update { it.copy(statusMessage = "Watch history cleared") }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun buildInitialState(): RoyalSettingsUiState {
        val identity = preferencesStore.ensureDeviceIdentity()
        val appInfo = preferencesStore.readCachedAppInfo()
        return RoyalSettingsUiState(
            macAddress = identity.macAddress,
            deviceKey = identity.deviceKey,
            appVersion = ROYAL_APP_VERSION,
            serverAppVersion = appInfo?.appVersion?.ifBlank { ROYAL_APP_VERSION } ?: ROYAL_APP_VERSION,
            apkUpdateLink = appInfo?.apkLink.orEmpty(),
            settings = preferencesStore.readSettingsState(),
        )
    }
}
