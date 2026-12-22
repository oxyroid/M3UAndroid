package com.m3u.tv.royal

import com.m3u.business.channel.royal.RoyalLiveChannelFilter
import com.m3u.business.channel.royal.RoyalLiveSortOption
import com.m3u.business.channel.royal.RoyalLiveUiState

import com.m3u.data.database.model.Channel
import org.junit.Assert.assertEquals
import org.junit.Test

class RoyalLiveChannelFilterTest {

    private fun channel(
        id: Int,
        title: String,
        category: String = "Sports",
        favourite: Boolean = false,
        seen: Long = 0L,
        hidden: Boolean = false,
    ): Channel = Channel(
        url = "http://example.com/$id.ts",
        category = category,
        title = title,
        cover = null,
        playlistUrl = "http://example.com/playlist.m3u",
        id = id,
        favourite = favourite,
        hidden = hidden,
        seen = seen,
    )

    @Test
    fun `buildCategories includes All Favorites Recent and sorted playlist categories`() {
        val items = listOf(
            channel(1, "Bein 1", category = "Sports", favourite = true, seen = 100L),
            channel(2, "CNN", category = "News"),
            channel(3, "Hidden", category = "Adult", hidden = true),
        )
        val categories = RoyalLiveChannelFilter.buildCategories(items)
        assertEquals(listOf("All", "Favorites", "Recently Viewed", "News", "Sports"), categories.map { it.title })
        assertEquals(2, categories.first().count)
        assertEquals(1, categories[1].count)
        assertEquals(1, categories[2].count)
    }

    @Test
    fun `filterAndSort applies category search and sort options`() {
        val items = listOf(
            channel(1, "Zeta TV", category = "Sports", favourite = false),
            channel(2, "Alpha TV", category = "Sports", favourite = true),
            channel(3, "Beta News", category = "News", favourite = false),
        )

        val az = RoyalLiveChannelFilter.filterAndSort(
            channels = items,
            selectedCategoryId = "Sports",
            query = "",
            sortOption = RoyalLiveSortOption.A_TO_Z,
        )
        assertEquals(listOf("Alpha TV", "Zeta TV"), az.map { it.title })

        val za = RoyalLiveChannelFilter.filterAndSort(
            channels = items,
            selectedCategoryId = RoyalLiveUiState.CATEGORY_ALL,
            query = "tv",
            sortOption = RoyalLiveSortOption.Z_TO_A,
        )
        assertEquals(listOf("Zeta TV", "Alpha TV"), za.map { it.title })

        val favFirst = RoyalLiveChannelFilter.filterAndSort(
            channels = items,
            selectedCategoryId = RoyalLiveUiState.CATEGORY_ALL,
            query = "",
            sortOption = RoyalLiveSortOption.FAVORITES_FIRST,
        )
        assertEquals("Alpha TV", favFirst.first().title)
    }
}
