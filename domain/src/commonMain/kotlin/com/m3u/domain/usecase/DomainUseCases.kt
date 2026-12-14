package com.m3u.domain.usecase

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.SortOption
import com.m3u.domain.repository.ChannelDomainRepository
import com.m3u.domain.repository.PlaylistDomainRepository
import com.m3u.domain.repository.ProgrammeDomainRepository
import com.m3u.domain.rules.ChannelSorter
import com.m3u.domain.rules.EpgMatcher
import com.m3u.domain.rules.EpgTimeline
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class FilterPlaylistChannelsUseCase(
    private val playlistRepository: PlaylistDomainRepository,
    private val channelRepository: ChannelDomainRepository,
) {
    operator fun invoke(
        playlistUrl: String,
        category: String? = null,
        query: String = "",
        sort: SortOption = SortOption.UNSPECIFIED,
        includeHidden: Boolean = false,
    ): Flow<List<ChannelModel>> = combine(
        playlistRepository.observe(playlistUrl),
        channelRepository.observeByPlaylist(playlistUrl),
    ) { playlist, channels ->
        ChannelSorter.filterAndSort(
            channels = channels,
            category = category,
            query = query,
            sort = sort,
            includeHidden = includeHidden,
            hiddenCategories = playlist?.hiddenCategories?.toSet().orEmpty(),
        )
    }
}

class ResolveAdjacentChannelsUseCase(
    private val channelRepository: ChannelDomainRepository,
) {
    suspend operator fun invoke(
        channelId: Int,
        playlistUrl: String,
        category: String? = null,
        sort: SortOption = SortOption.UNSPECIFIED,
    ): AdjacentChannelIds {
        val channels = channelRepository.getByPlaylist(playlistUrl)
        return ChannelSorter.findAdjacentIds(
            channels = channels,
            currentChannelId = channelId,
            category = category,
            sort = sort,
            includeHidden = false,
        )
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ObserveChannelTimelineUseCase(
    private val playlistRepository: PlaylistDomainRepository,
    private val channelRepository: ChannelDomainRepository,
    private val programmeRepository: ProgrammeDomainRepository,
) {
    operator fun invoke(
        channelId: Int,
        nowMillisProvider: () -> Long,
        maxUpcoming: Int = 5,
    ): Flow<EpgTimeline> = channelRepository.observe(channelId).flatMapLatest { channel ->
        if (channel == null) {
            return@flatMapLatest flowOf(EpgTimeline(null, emptyList(), 0f))
        }
        playlistRepository.observe(channel.playlistUrl).flatMapLatest { playlist ->
            val epgUrls = playlist?.epgUrls.orEmpty()
            val relationId = channel.relationId?.takeIf { it.isNotBlank() } ?: channel.title
            if (epgUrls.isEmpty() || relationId.isBlank()) {
                flowOf(EpgTimeline(null, emptyList(), 0f))
            } else {
                programmeRepository.observeByChannel(epgUrls, relationId).map { programmes ->
                    val matched = EpgMatcher.matchChannelProgrammes(channel, programmes)
                    EpgMatcher.resolveTimeline(
                        programmes = matched,
                        nowMillis = nowMillisProvider(),
                        maxUpcoming = maxUpcoming,
                    )
                }
            }
        }
    }
}
