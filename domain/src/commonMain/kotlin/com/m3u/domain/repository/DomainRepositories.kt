package com.m3u.domain.repository

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.DataSourceType
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import com.m3u.core.model.SortOption
import kotlinx.coroutines.flow.Flow

interface PlaylistDomainRepository {
    fun observeAll(): Flow<List<PlaylistModel>>
    fun observeAllEpgs(): Flow<List<PlaylistModel>>
    fun observe(url: String): Flow<PlaylistModel?>
    suspend fun get(url: String): PlaylistModel?
    suspend fun getBySource(source: DataSourceType): List<PlaylistModel>
    suspend fun updateTitle(url: String, title: String)
    suspend fun togglePinnedCategory(url: String, category: String)
    suspend fun toggleHiddenCategory(url: String, category: String)
    suspend fun updateUserAgent(url: String, userAgent: String?)
    suspend fun unsubscribe(url: String): PlaylistModel?
}

interface ChannelDomainRepository {
    fun observe(id: Int): Flow<ChannelModel?>
    fun observeByPlaylist(playlistUrl: String): Flow<List<ChannelModel>>
    fun observeFavorites(): Flow<List<ChannelModel>>
    fun observeHidden(): Flow<List<ChannelModel>>
    fun observePlayedRecently(): Flow<ChannelModel?>
    suspend fun get(id: Int): ChannelModel?
    suspend fun getByPlaylist(playlistUrl: String): List<ChannelModel>
    suspend fun toggleFavorite(id: Int)
    suspend fun setHidden(id: Int, hidden: Boolean)
    suspend fun markPlayed(id: Int, epochMillis: Long)
    suspend fun findAdjacent(
        channelId: Int,
        playlistUrl: String,
        category: String,
        sort: SortOption = SortOption.UNSPECIFIED,
    ): AdjacentChannelIds
}

interface ProgrammeDomainRepository {
    fun observeByChannel(
        epgUrls: List<String>,
        channelId: String,
    ): Flow<List<ProgrammeModel>>

    suspend fun getByChannel(
        epgUrls: List<String>,
        channelId: String,
    ): List<ProgrammeModel>

    suspend fun getCurrentProgramme(
        epgUrls: List<String>,
        channelId: String,
        nowMillis: Long,
    ): ProgrammeModel?
}
