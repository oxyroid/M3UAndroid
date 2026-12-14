package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel

sealed interface RecommendationItem {
    data class ContinueWatching(
        val channel: ChannelModel,
        val positionMillis: Long,
    ) : RecommendationItem

    data class UnseenFavorite(
        val channel: ChannelModel,
    ) : RecommendationItem

    data class DiscoverCategory(
        val playlist: PlaylistModel,
        val category: String,
    ) : RecommendationItem
}

/**
 * Pure-Kotlin recommendation aggregator for the ForYou feed.
 */
object RecommendationEngine {

    fun build(
        playlists: List<PlaylistModel>,
        channelsByPlaylist: Map<String, List<ChannelModel>>,
        continueWatching: List<Pair<ChannelModel, Long>>,
        nowMillis: Long,
        unseenThresholdMillis: Long = 3L * 24L * 60L * 60L * 1_000L,
        maxDiscoverPerPlaylist: Int = 2,
    ): List<RecommendationItem> {
        val result = mutableListOf<RecommendationItem>()
        val includedChannelIds = mutableSetOf<Int>()

        // 1. Continue watching (most recent position > 0, non-hidden)
        for ((channel, position) in continueWatching) {
            if (!channel.hidden && position > 0L && includedChannelIds.add(channel.id)) {
                result += RecommendationItem.ContinueWatching(channel = channel, positionMillis = position)
            }
        }

        // 2. Unseen favorites past staleness threshold
        val allChannels = channelsByPlaylist.values.flatten()
        val unseenFavorites = allChannels
            .asSequence()
            .filter { channel ->
                channel.favourite &&
                    !channel.hidden &&
                    channel.id !in includedChannelIds &&
                    (channel.seen <= 0L || (nowMillis - channel.seen) >= unseenThresholdMillis)
            }
            .sortedBy { it.seen }
            .toList()

        for (fav in unseenFavorites) {
            includedChannelIds.add(fav.id)
            result += RecommendationItem.UnseenFavorite(fav)
        }

        // 3. Discoverable non-hidden categories per playlist
        for (playlist in playlists) {
            val playlistChannels = channelsByPlaylist[playlist.url].orEmpty()
            val categories = CategoryOrganizer.organize(
                categories = playlistChannels
                    .asSequence()
                    .filter { !it.hidden && it.category.isNotBlank() }
                    .map { it.category }
                    .toList(),
                playlist = playlist,
            )
            for (category in categories.take(maxDiscoverPerPlaylist.coerceAtLeast(0))) {
                result += RecommendationItem.DiscoverCategory(
                    playlist = playlist,
                    category = category,
                )
            }
        }

        return result
    }
}
