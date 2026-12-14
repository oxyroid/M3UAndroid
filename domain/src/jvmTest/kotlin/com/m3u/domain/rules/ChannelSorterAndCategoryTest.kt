package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChannelSorterAndCategoryTest {

    private val playlistUrl = "https://host.local/list.m3u"

    private val sampleChannels = listOf(
        ChannelModel(id = 1, url = "http://host.local/1", category = "News", title = "Bravo News", playlistUrl = playlistUrl, seen = 100L),
        ChannelModel(id = 2, url = "http://host.local/2", category = "Sports", title = "Alpha Sport", playlistUrl = playlistUrl, seen = 500L),
        ChannelModel(id = 3, url = "http://host.local/3", category = "News", title = "Charlie News", playlistUrl = playlistUrl, hidden = true, seen = 900L),
        ChannelModel(id = 4, url = "http://host.local/4", category = "Movies", title = "Delta Cinema", playlistUrl = playlistUrl, seen = 300L),
    )

    @Test
    fun `filterAndSort respects hidden channels, hidden categories, query, and sort order`() {
        val asc = ChannelSorter.filterAndSort(
            channels = sampleChannels,
            sort = SortOption.ASC,
            hiddenCategories = setOf("Movies"),
        )
        assertEquals(listOf(2, 1), asc.map { it.id })

        val recently = ChannelSorter.filterAndSort(
            channels = sampleChannels,
            sort = SortOption.RECENTLY,
            includeHidden = true,
        )
        assertEquals(listOf(3, 2, 4, 1), recently.map { it.id })

        val queried = ChannelSorter.filterAndSort(
            channels = sampleChannels,
            query = "sport",
        )
        assertEquals(listOf(2), queried.map { it.id })
    }

    @Test
    fun `findAdjacentIds skips hidden channels and handles boundaries`() {
        val middle = ChannelSorter.findAdjacentIds(
            channels = sampleChannels,
            currentChannelId = 2,
            sort = SortOption.UNSPECIFIED,
        )
        assertEquals(1, middle.prevId)
        assertEquals(4, middle.nextId)

        val first = ChannelSorter.findAdjacentIds(
            channels = sampleChannels,
            currentChannelId = 1,
            sort = SortOption.UNSPECIFIED,
        )
        assertNull(first.prevId)
        assertEquals(2, first.nextId)

        val missing = ChannelSorter.findAdjacentIds(
            channels = sampleChannels,
            currentChannelId = 999,
        )
        assertNull(missing.prevId)
        assertNull(missing.nextId)
    }

    @Test
    fun `CategoryOrganizer places pinned categories first and hides excluded ones`() {
        val playlist = PlaylistModel(
            title = "Demo",
            url = playlistUrl,
            pinnedCategories = listOf("Sports", "News"),
            hiddenCategories = listOf("Adult"),
        )
        val result = CategoryOrganizer.organize(
            categories = listOf("Movies", "Adult", "News", "Sports", "Documentary", "News"),
            playlist = playlist,
        )
        assertEquals(listOf("Sports", "News", "Documentary", "Movies"), result)
    }
}
