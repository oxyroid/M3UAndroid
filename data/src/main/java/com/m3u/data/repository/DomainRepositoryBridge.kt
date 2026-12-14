package com.m3u.data.repository

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.DataSourceType
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import com.m3u.core.model.SortOption
import com.m3u.data.database.dao.ProgrammeDao
import com.m3u.data.mapper.toDomain
import com.m3u.data.mapper.toEntity
import com.m3u.data.repository.channel.ChannelRepository
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.domain.repository.ChannelDomainRepository
import com.m3u.domain.repository.PlaylistDomainRepository
import com.m3u.domain.repository.ProgrammeDomainRepository
import com.m3u.domain.rules.ChannelSorter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class PlaylistDomainRepositoryAdapter @Inject constructor(
    private val delegate: PlaylistRepository,
) : PlaylistDomainRepository {

    override fun observeAll(): Flow<List<PlaylistModel>> =
        delegate.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeAllEpgs(): Flow<List<PlaylistModel>> =
        delegate.observeAllEpgs().map { list -> list.map { it.toDomain() } }

    override fun observe(url: String): Flow<PlaylistModel?> =
        delegate.observe(url).map { it?.toDomain() }

    override suspend fun get(url: String): PlaylistModel? =
        delegate.get(url)?.toDomain()

    override suspend fun getBySource(source: DataSourceType): List<PlaylistModel> =
        delegate.getBySource(source.toEntity()).map { it.toDomain() }

    override suspend fun updateTitle(url: String, title: String) =
        delegate.onUpdatePlaylistTitle(url, title)

    override suspend fun togglePinnedCategory(url: String, category: String) =
        delegate.pinOrUnpinCategory(url, category)

    override suspend fun toggleHiddenCategory(url: String, category: String) =
        delegate.hideOrUnhideCategory(url, category)

    override suspend fun updateUserAgent(url: String, userAgent: String?) =
        delegate.onUpdatePlaylistUserAgent(url, userAgent)

    override suspend fun unsubscribe(url: String): PlaylistModel? =
        delegate.unsubscribe(url)?.toDomain()
}

internal class ChannelDomainRepositoryAdapter @Inject constructor(
    private val delegate: ChannelRepository,
) : ChannelDomainRepository {

    override fun observe(id: Int): Flow<ChannelModel?> =
        delegate.observe(id).map { it?.toDomain() }

    override fun observeByPlaylist(playlistUrl: String): Flow<List<ChannelModel>> =
        delegate.observeAllByPlaylistUrl(playlistUrl).map { list -> list.map { it.toDomain() } }

    override fun observeFavorites(): Flow<List<ChannelModel>> =
        delegate.observeAllFavorite().map { list -> list.map { it.toDomain() } }

    override fun observeHidden(): Flow<List<ChannelModel>> =
        delegate.observeAllHidden().map { list -> list.map { it.toDomain() } }

    override fun observePlayedRecently(): Flow<ChannelModel?> =
        delegate.observePlayedRecently().map { it?.toDomain() }

    override suspend fun get(id: Int): ChannelModel? =
        delegate.get(id)?.toDomain()

    override suspend fun getByPlaylist(playlistUrl: String): List<ChannelModel> =
        delegate.getByPlaylistUrl(playlistUrl).map { it.toDomain() }

    override suspend fun toggleFavorite(id: Int) =
        delegate.favouriteOrUnfavourite(id)

    override suspend fun setHidden(id: Int, hidden: Boolean) =
        delegate.hide(id, hidden)

    override suspend fun markPlayed(id: Int, epochMillis: Long) =
        delegate.reportPlayed(id)

    override suspend fun findAdjacent(
        channelId: Int,
        playlistUrl: String,
        category: String,
        sort: SortOption,
    ): AdjacentChannelIds {
        val channels = getByPlaylist(playlistUrl)
        return ChannelSorter.findAdjacentIds(
            channels = channels,
            currentChannelId = channelId,
            category = category,
            sort = sort,
            includeHidden = false,
        )
    }
}

internal class ProgrammeDomainRepositoryAdapter @Inject constructor(
    private val programmeDao: ProgrammeDao,
) : ProgrammeDomainRepository {

    override fun observeByChannel(
        epgUrls: List<String>,
        channelId: String,
    ): Flow<List<ProgrammeModel>> {
        val urlSet = epgUrls.toSet()
        return programmeDao.observeAll().map { programmes ->
            programmes
                .asSequence()
                .filter { it.epgUrl in urlSet && it.channelId == channelId }
                .map { it.toDomain() }
                .toList()
        }
    }

    override suspend fun getByChannel(
        epgUrls: List<String>,
        channelId: String,
    ): List<ProgrammeModel> = observeByChannel(epgUrls, channelId).first()

    override suspend fun getCurrentProgramme(
        epgUrls: List<String>,
        channelId: String,
        nowMillis: Long,
    ): ProgrammeModel? {
        if (epgUrls.isEmpty()) return null
        return programmeDao
            .getCurrentByEpgUrlsAndRelationId(
                epgUrls = epgUrls,
                relationId = channelId,
                time = nowMillis,
            )
            ?.toDomain()
    }
}
