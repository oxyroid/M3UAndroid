package com.m3u.core.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoreModelTest {

    @Test
    fun checksPlaylistRefreshableAndTypeFlags() {
        val remote = PlaylistModel(
            title = "Main",
            url = "https://host.local/list",
            source = DataSourceType.M3U,
        )
        assertTrue(remote.isRefreshable)
        assertFalse(remote.isSeries)
        assertFalse(remote.isVod)

        val local = remote.copy(url = "content://local/list")
        assertFalse(local.isRefreshable)

        val imported = remote.copy(url = PlaylistModel.URL_IMPORTED)
        assertFalse(imported.isRefreshable)

        val seriesList = PlaylistModel(
            title = "Series",
            url = "https://host.local/catalog",
            source = DataSourceType.XTREAM,
            xtreamType = XtreamStreamType.SERIES,
        )
        assertTrue(seriesList.isSeries)
        assertFalse(seriesList.isVod)
        assertFalse(seriesList.isRefreshable)
    }

    @Test
    fun checksProgrammeActiveWindow() {
        val programme = ProgrammeModel(
            epgUrl = "https://host.local/guide.xml",
            start = 1_000L,
            end = 2_000L,
            title = "News",
            channelId = "ch-1",
        )
        assertFalse(programme.isActiveAt(999L))
        assertTrue(programme.isActiveAt(1_000L))
        assertTrue(programme.isActiveAt(1_999L))
        assertFalse(programme.isActiveAt(2_000L))
    }

    @Test
    fun checksJsonRoundTripAndDataSourceLookup() {
        val channel = ChannelModel(
            id = 42,
            url = "https://host.local/ch1",
            category = "Sports",
            title = "Channel One",
            cover = "https://host.local/logo.png",
            playlistUrl = "https://host.local/list",
            favourite = true,
            relationId = "ch.one",
        )
        val encoded = Json.encodeToString(ChannelModel.serializer(), channel)
        val decoded = Json.decodeFromString(ChannelModel.serializer(), encoded)
        assertEquals(channel, decoded)

        assertEquals(DataSourceType.XTREAM, DataSourceType.fromValue("XTREAM"))
        assertNull(DataSourceType.fromValueOrNull("unknown"))
    }
}
