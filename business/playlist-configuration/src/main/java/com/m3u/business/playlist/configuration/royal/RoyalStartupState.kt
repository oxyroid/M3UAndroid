package com.m3u.business.playlist.configuration.royal

import androidx.compose.runtime.Immutable
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalBanLocalizedCopy
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalUrlEntry
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.StalkerPortalSessionState
import com.m3u.data.database.model.Playlist

enum class RoyalSplashStage {
    IDENTITY,
    AUTH,
    SUBSCRIPTION,
    SYNC,
    READY,
}

enum class RoyalNoticeKind {
    EXPIRED,
    TRIAL_ENDED,
    EXPIRING_SOON,
    NO_PLAYLIST,
}

@Immutable
sealed interface RoyalDialogState {
    data object None : RoyalDialogState

    @Immutable
    data class Banned(
        val copy: RoyalBanLocalizedCopy,
        val macAddress: String,
        val deviceKey: String,
        val supportUrl: String = ROYAL_TELEGRAM_URL,
    ) : RoyalDialogState

    @Immutable
    data class SubscriptionNotice(
        val kind: RoyalNoticeKind,
        val title: String,
        val description: String,
        val macAddress: String,
        val deviceKey: String,
        val canContinue: Boolean,
        val isTvLike: Boolean,
        val websiteUrl: String = ROYAL_WEBSITE_URL,
        val telegramUrl: String = ROYAL_TELEGRAM_URL,
    ) : RoyalDialogState

    @Immutable
    data class NetworkError(
        val reason: String,
        val hasLocalPlaylists: Boolean,
    ) : RoyalDialogState

    data object ExitConfirmation : RoyalDialogState
}

@Immutable
sealed interface RoyalRouteTarget {
    data object MainHome : RoyalRouteTarget
    data object ChangePlaylist : RoyalRouteTarget
    data class StalkerPortal(val config: StalkerPortalConfig) : RoyalRouteTarget
    data object ExitApp : RoyalRouteTarget
}

@Immutable
data class RoyalStartupUiState(
    val progressPercent: Int = 0,
    val stage: RoyalSplashStage = RoyalSplashStage.IDENTITY,
    val syncedChannelCount: Int = 0,
    val macAddress: String = "",
    val deviceKey: String = "",
    val formFactor: RoyalDeviceFormFactor = RoyalDeviceFormFactor.MOBILE,
    val densityLabel: String = "",
    val languageCode: String = "en",
    val isFromCache: Boolean = false,
    val dialog: RoyalDialogState = RoyalDialogState.None,
    val routeTarget: RoyalRouteTarget? = null,
    val statusMessage: String? = null,
)

enum class RoyalManualSourceType {
    M3U,
    XTREAM,
    STALKER,
}

@Immutable
sealed interface RoyalManualSourceInput {
    val name: String

    data class M3u(
        override val name: String,
        val url: String,
    ) : RoyalManualSourceInput

    data class Xtream(
        override val name: String,
        val serverUrl: String,
        val username: String,
        val password: String,
    ) : RoyalManualSourceInput

    data class Stalker(
        override val name: String,
        val portalUrl: String,
        val macAddress: String,
    ) : RoyalManualSourceInput
}

@Immutable
data class RoyalChangePlaylistUiState(
    val macAddress: String = "",
    val deviceKey: String = "",
    val formFactor: RoyalDeviceFormFactor = RoyalDeviceFormFactor.MOBILE,
    val languageCode: String = "en",
    val remoteUrls: List<RoyalUrlEntry> = emptyList(),
    val selectedIndex: Int = 0,
    val localPlaylists: List<Playlist> = emptyList(),
    val stalkerState: StalkerPortalSessionState = StalkerPortalSessionState.Inactive,
    val isBusy: Boolean = false,
    val noticeTitle: String = "",
    val noticeBody: String = "",
    val errorMessage: String? = null,
    val bannedDialog: RoyalDialogState.Banned? = null,
    val navigationTarget: RoyalRouteTarget? = null,
)
