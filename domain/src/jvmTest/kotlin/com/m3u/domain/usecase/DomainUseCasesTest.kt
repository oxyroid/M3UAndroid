package com.m3u.domain.usecase

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.DataSourceType
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import com.m3u.core.model.SortOption
import com.m3u.domain.repository.ChannelDomainRepository
import com.m3u.domain.repository.PlaylistDomainRepository
import com.m3u.domain.repository.ProgrammeDomainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainUseCasesTest {

    private val playlistUrl = "https://host.local/p.m3u"
    private val epgUrl = "https://host.local/epg.xml"

    private val playlist = PlaylistModel(
        title = "Main",
        url = playlistUrl,
        hiddenCategories = listOf("HiddenCat"),
        epgUrls = listOf(epgUrl),
    )
    private val channels = listOf(
        ChannelModel(id = 1, url = "http://host.local/1", category = "News", title = "News A", playlistUrl = playlistUrl, relationId = "news.a"),
        ChannelModel(id = 2, url = "http://host.local/2", category = "HiddenCat", title = "Hidden B", playlistUrl = playlistUrl),
        ChannelModel(id = 3, url = "http://host.local/3", category = "News", title = "News C", playlistUrl = playlistUrl, relationId = "news.c"),
    )
    private val programmes = listOf(
        ProgrammeModel(epgUrl = epgUrl, start = 100L, end = 200L, title = "Live Show", channelId = "news.a"),
        ProgrammeModel(epgUrl = epgUrl, start = 200L, end = 300L, title = "Next Show", channelId = "news.a"),
    )

    private val fakePlaylistRepo = object : PlaylistDomainRepository {
        private val state = MutableStateFlow(listOf(playlist))
        override fun observeAll(): Flow<List<PlaylistModel>> = state
        override fun observeAllEpgs(): Flow<List<PlaylistModel>> = state.map { emptyList() }
        override fun observe(url: String): Flow<PlaylistModel?> = state.map { list -> list.firstOrNull { it.url == url } }
        override suspend fun get(url: String): PlaylistModel? = state.value.firstOrNull { it.url == url }
        override suspend fun getBySource(source: DataSourceType): List<PlaylistModel> = state.value.filter { it.source == source }
        override suspend fun updateTitle(url: String, title: String) = Unit
        override suspend fun togglePinnedCategory(url: String, category: String) = Unit
        override suspend fun toggleHiddenCategory(url: String, category: String) = Unit
        override suspend fun updateUserAgent(url: String, userAgent: String?) = Unit
        override suspend fun unsubscribe(url: String): PlaylistModel? = null
    }

    private val fakeChannelRepo = object : ChannelDomainRepository {
        private val state = MutableStateFlow(channels)
        override fun observe(id: Int): Flow<ChannelModel?> = state.map { list -> list.firstOrNull { it.id == id } }
        override fun observeByPlaylist(playlistUrl: String): Flow<List<ChannelModel>> = state.map { list -> list.filter { it.playlistUrl == playlistUrl } }
        override fun observeFavorites(): Flow<List<ChannelModel>> = state.map { list -> list.filter { it.favourite } }
        override fun observeHidden(): Flow<List<ChannelModel>> = state.map { list -> list.filter { it.hidden } }
        override fun observePlayedRecently(): Flow<ChannelModel?> = state.map { it.maxByOrNull { c -> c.seen } }
        override suspend fun get(id: Int): ChannelModel? = state.value.firstOrNull { it.id == id }
        override suspend fun getByPlaylist(playlistUrl: String): List<ChannelModel> = state.value.filter { it.playlistUrl == playlistUrl }
        override suspend fun toggleFavorite(id: Int) = Unit
        override suspend fun setHidden(id: Int, hidden: Boolean) = Unit
        override suspend fun markPlayed(id: Int, epochMillis: Long) = Unit
        override suspend fun findAdjacent(channelId: Int, playlistUrl: String, category: String, sort: SortOption) = AdjacentChannelIds(null, null)
    }

    private val fakeProgrammeRepo = object : ProgrammeDomainRepository {
        override fun observeByChannel(epgUrls: List<String>, channelId: String): Flow<List<ProgrammeModel>> =
            MutableStateFlow(programmes.filter { it.epgUrl in epgUrls && it.channelId == channelId })
        override suspend fun getByChannel(epgUrls: List<String>, channelId: String): List<ProgrammeModel> =
            programmes.filter { it.epgUrl in epgUrls && it.channelId == channelId }
        override suspend fun getCurrentProgramme(epgUrls: List<String>, channelId: String, nowMillis: Long): ProgrammeModel? =
            programmes.firstOrNull { it.epgUrl in epgUrls && it.channelId == channelId && it.isActiveAt(nowMillis) }
    }

    @Test
    fun `FilterPlaylistChannelsUseCase excludes hidden categories from playlist config`() = runTest {
        val useCase = FilterPlaylistChannelsUseCase(fakePlaylistRepo, fakeChannelRepo)
        val visible = useCase(playlistUrl = playlistUrl, sort = SortOption.ASC).first()
        assertEquals(listOf(1, 3), visible.map { it.id })
    }

    @Test
    fun `ResolveAdjacentChannelsUseCase computes prev and next IDs`() = runTest {
        val useCase = ResolveAdjacentChannelsUseCase(fakeChannelRepo)
        val adjacent = useCase(channelId = 1, playlistUrl = playlistUrl, category = "News")
        assertEquals(AdjacentChannelIds(prevId = null, nextId = 3), adjacent)
    }

    @Test
    fun `ObserveChannelTimelineUseCase resolves live and upcoming programmes`() = runTest {
        val useCase = ObserveChannelTimelineUseCase(fakePlaylistRepo, fakeChannelRepo, fakeProgrammeRepo)
        val timeline = useCase(channelId = 1, nowMillisProvider = { 150L }).first()
        assertEquals("Live Show", timeline.current?.title)
        assertEquals(0.5f, timeline.progressRatio, 0.001f)
        assertEquals(listOf("Next Show"), timeline.upcoming.map { it.title })
    }
}
