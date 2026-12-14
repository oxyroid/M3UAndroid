package com.m3u.data.mapper

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.ColorSchemeModel
import com.m3u.core.model.DataSourceType
import com.m3u.core.model.EpisodeModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import com.m3u.core.model.XtreamStreamType
import com.m3u.data.database.model.AdjacentChannels
import com.m3u.data.database.model.Channel
import com.m3u.data.database.model.ColorScheme
import com.m3u.data.database.model.DataSource
import com.m3u.data.database.model.Episode
import com.m3u.data.database.model.Playlist
import com.m3u.data.database.model.Programme
import com.m3u.data.database.model.type

fun DataSource.toDomain(): DataSourceType = when (this) {
    DataSource.M3U -> DataSourceType.M3U
    DataSource.EPG -> DataSourceType.EPG
    DataSource.Xtream -> DataSourceType.XTREAM
    DataSource.Emby -> DataSourceType.EMBY
    DataSource.Dropbox -> DataSourceType.DROPBOX
}

fun DataSourceType.toEntity(): DataSource = when (this) {
    DataSourceType.M3U -> DataSource.M3U
    DataSourceType.EPG -> DataSource.EPG
    DataSourceType.XTREAM -> DataSource.Xtream
    DataSourceType.EMBY -> DataSource.Emby
    DataSourceType.DROPBOX -> DataSource.Dropbox
}

fun Playlist.toDomain(): PlaylistModel = PlaylistModel(
    title = title,
    url = url,
    pinnedCategories = pinnedCategories,
    hiddenCategories = hiddenCategories,
    source = source.toDomain(),
    userAgent = userAgent,
    epgUrls = epgUrls,
    autoRefreshProgrammes = autoRefreshProgrammes,
    xtreamType = type?.let(XtreamStreamType::fromWireValue),
)

fun PlaylistModel.toEntity(): Playlist = Playlist(
    title = title,
    url = url,
    pinnedCategories = pinnedCategories,
    hiddenCategories = hiddenCategories,
    source = source.toEntity(),
    userAgent = userAgent,
    epgUrls = epgUrls,
    autoRefreshProgrammes = autoRefreshProgrammes,
)

fun Channel.toDomain(): ChannelModel = ChannelModel(
    url = url,
    category = category,
    title = title,
    cover = cover,
    playlistUrl = playlistUrl,
    licenseType = licenseType,
    licenseKey = licenseKey,
    id = id,
    favourite = favourite,
    hidden = hidden,
    seen = seen,
    relationId = relationId,
)

fun ChannelModel.toEntity(): Channel = Channel(
    url = url,
    category = category,
    title = title,
    cover = cover,
    playlistUrl = playlistUrl,
    licenseType = licenseType,
    licenseKey = licenseKey,
    id = id,
    favourite = favourite,
    hidden = hidden,
    seen = seen,
    relationId = relationId,
)

fun Programme.toDomain(): ProgrammeModel = ProgrammeModel(
    epgUrl = epgUrl,
    start = start,
    end = end,
    title = title,
    description = description,
    icon = icon,
    categories = categories,
    channelId = channelId,
    id = id,
)

fun ProgrammeModel.toEntity(): Programme = Programme(
    channelId = channelId,
    epgUrl = epgUrl,
    start = start,
    end = end,
    title = title,
    description = description,
    icon = icon,
    categories = categories,
    id = id,
)

fun Episode.toDomain(): EpisodeModel = EpisodeModel(
    title = title,
    seriesId = seriesId,
    season = season,
    number = number,
    url = url,
    id = id,
)

fun EpisodeModel.toEntity(): Episode = Episode(
    title = title,
    seriesId = seriesId,
    season = season,
    number = number,
    url = url,
    id = id,
)

fun ColorScheme.toDomain(): ColorSchemeModel = ColorSchemeModel(
    argb = argb,
    isDark = isDark,
    name = name,
)

fun ColorSchemeModel.toEntity(): ColorScheme = ColorScheme(
    argb = argb,
    isDark = isDark,
    name = name,
)

fun AdjacentChannels.toDomain(): AdjacentChannelIds = AdjacentChannelIds(
    prevId = prevId,
    nextId = nextId,
)

fun AdjacentChannelIds.toEntity(): AdjacentChannels = AdjacentChannels(
    prevId = prevId,
    nextId = nextId,
)
