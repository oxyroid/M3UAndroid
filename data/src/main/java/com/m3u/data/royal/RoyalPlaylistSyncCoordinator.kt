package com.m3u.data.royal

import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.data.database.model.DataSource
import com.m3u.data.parser.xtream.XtreamInput
import com.m3u.data.repository.playlist.PlaylistRepository
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import timber.log.Timber

sealed interface RoyalSyncResult {
    data object RoutedToHome : RoyalSyncResult
    data class RoutedToStalker(val config: StalkerPortalConfig) : RoyalSyncResult
    data class Failed(val message: String) : RoyalSyncResult
}

@Singleton
class RoyalPlaylistSyncCoordinator @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val stalkerPortalGateway: StalkerPortalGateway,
    private val preferencesStore: RoyalPreferencesStore,
) {
    private val timber = Timber.tag("RoyalSyncCoordinator")

    suspend fun syncAndPrepareTarget(
        target: RoyalPlaylistTarget,
        forceRefresh: Boolean = false,
        onChannelCount: (Int) -> Unit = {},
    ): RoyalSyncResult = try {
        when (target) {
            is RoyalPlaylistTarget.Stalker -> {
                val sourceId = RoyalUrlClassifier.computeSourceId(target.rawUrl)
                preferencesStore.updateActiveSourceMeta(
                    serverUrl = target.portalUrl,
                    isM3u = false,
                    sourceId = sourceId,
                )
                val config = StalkerPortalConfig(
                    portalName = target.title,
                    portalUrl = target.portalUrl,
                    macAddress = target.macAddress,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                )
                stalkerPortalGateway.activatePortal(config)
                RoyalSyncResult.RoutedToStalker(config)
            }

            is RoyalPlaylistTarget.Xtream -> {
                stalkerPortalGateway.clearPortal()
                val sourceId = RoyalUrlClassifier.computeSourceId(target.rawUrl)
                val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                preferencesStore.updateActiveSourceMeta(
                    serverUrl = target.basicUrl,
                    isM3u = false,
                    sourceId = sourceId,
                )
                val hasFreshRoomCopy = !forceRefresh &&
                    isSameSource &&
                    preferencesStore.isPlaylistCacheFresh() &&
                    hasPopulatedXtreamPlaylist(target)
                if (!hasFreshRoomCopy) {
                    playlistRepository.xtreamOrThrow(
                        title = target.title,
                        basicUrl = target.basicUrl,
                        username = target.username,
                        password = target.password,
                        type = null,
                        callback = onChannelCount,
                    )
                    preferencesStore.markPlaylistSynced()
                }
                RoyalSyncResult.RoutedToHome
            }

            is RoyalPlaylistTarget.M3u -> {
                stalkerPortalGateway.clearPortal()
                val sourceId = RoyalUrlClassifier.computeSourceId(target.url)
                val isSameSource = preferencesStore.getActiveSourceId().equals(sourceId, ignoreCase = true)
                preferencesStore.updateActiveSourceMeta(
                    serverUrl = target.url,
                    isM3u = true,
                    sourceId = sourceId,
                )
                val existing = playlistRepository.getPlaylistWithChannels(target.url)
                val hasFreshRoomCopy = !forceRefresh &&
                    isSameSource &&
                    preferencesStore.isPlaylistCacheFresh() &&
                    existing?.channels?.isNotEmpty() == true
                if (!hasFreshRoomCopy) {
                    playlistRepository.m3uOrThrow(
                        title = target.title,
                        url = target.url,
                        callback = onChannelCount,
                    )
                    preferencesStore.markPlaylistSynced()
                }
                RoyalSyncResult.RoutedToHome
            }

            is RoyalPlaylistTarget.Invalid -> {
                RoyalSyncResult.Failed("Invalid playlist URL.")
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (exception: Exception) {
        timber.w(exception, "Failed syncing target %s", target::class.java.simpleName)
        RoyalSyncResult.Failed(exception.message ?: "Playlist sync failed.")
    }

    private suspend fun hasPopulatedXtreamPlaylist(target: RoyalPlaylistTarget.Xtream): Boolean {
        val targetHost = runCatching { URI(target.basicUrl).host?.lowercase() }.getOrNull()
        val playlists = playlistRepository.getBySource(DataSource.Xtream)
        return playlists.any { playlist ->
            val decoded = XtreamInput.decodeFromPlaylistUrlOrNull(playlist.url) ?: return@any false
            val hostMatches = runCatching { URI(decoded.basicUrl).host?.lowercase() }.getOrNull() == targetHost
            hostMatches &&
                decoded.username == target.username &&
                decoded.password == target.password &&
                playlistRepository.getPlaylistWithChannels(playlist.url)?.channels?.isNotEmpty() == true
        }
    }
}
