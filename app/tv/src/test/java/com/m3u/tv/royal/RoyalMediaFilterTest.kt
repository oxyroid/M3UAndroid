package com.m3u.tv.royal

import com.m3u.business.channel.royal.RoyalLiveSortOption
import com.m3u.business.channel.royal.RoyalLiveUiState
import com.m3u.business.channel.royal.RoyalMediaCatalogFilter
import com.m3u.business.channel.royal.RoyalUnifiedSearchMatcher
import com.m3u.data.database.model.Channel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoyalMediaFilterTest {

    private fun vod(
        id: Int,
        title: String,
        category: String,
        favourite: Boolean = false,
        hidden: Boolean = false,
    ): Channel = Channel(
        url = "http://example.com/vod/$id.mp4",
        category = category,
        title = title,
        cover = null,
        playlistUrl = "http://example.com/vod.m3u",
        id = id,
        favourite = favourite,
        hidden = hidden,
    )

    @Test
    fun `unified search filters visible items by title or category`() {
        val items = listOf(
            vod(1, "Dune Part Two", "Sci-Fi"),
            vod(2, "Interstellar", "Sci-Fi"),
            vod(3, "Hidden Sci-Fi", "Sci-Fi", hidden = true),
            vod(4, "The Godfather", "Drama"),
        )

        val byCategory = RoyalUnifiedSearchMatcher.filterByQuery(items, "sci-fi")
        assertEquals(listOf("Dune Part Two", "Interstellar"), byCategory.map { it.title })

        val byTitle = RoyalUnifiedSearchMatcher.filterByQuery(items, "godfather")
        assertEquals(listOf("The Godfather"), byTitle.map { it.title })

        assertTrue(RoyalUnifiedSearchMatcher.filterByQuery(items, "   ").isEmpty())
    }

    @Test
    fun `catalog filter applies category and favorites-first sort`() {
        val items = listOf(
            vod(1, "Zero", "Action", favourite = false),
            vod(2, "Alpha", "Action", favourite = true),
            vod(3, "Comedy Night", "Comedy", favourite = false),
        )
        val filtered = RoyalMediaCatalogFilter.filterItems(
            items = items,
            selectedCategoryId = RoyalLiveUiState.CATEGORY_ALL,
            query = "",
            sortOption = RoyalLiveSortOption.FAVORITES_FIRST,
        )
        assertEquals("Alpha", filtered.first().title)
    }
}
