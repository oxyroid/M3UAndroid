package com.m3u.domain.rules

import com.m3u.core.model.AdjacentChannelIds
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.SortOption

object ChannelSorter {

    fun filterAndSort(
        channels: List<ChannelModel>,
        category: String? = null,
        query: String = "",
        sort: SortOption = SortOption.UNSPECIFIED,
        includeHidden: Boolean = false,
        hiddenCategories: Set<String> = emptySet(),
    ): List<ChannelModel> {
        val normalizedQuery = query.trim()
        val filtered = channels.filter { channel ->
            if (!includeHidden && channel.hidden) return@filter false
            if (!includeHidden && channel.category in hiddenCategories) return@filter false
            if (category != null && channel.category != category) return@filter false
            if (normalizedQuery.isNotEmpty()) {
                val matchesTitle = channel.title.contains(normalizedQuery, ignoreCase = true)
                val matchesCategory = channel.category.contains(normalizedQuery, ignoreCase = true)
                if (!matchesTitle && !matchesCategory) return@filter false
            }
            true
        }
        return sort(filtered, sort)
    }

    fun sort(channels: List<ChannelModel>, sort: SortOption): List<ChannelModel> = when (sort) {
        SortOption.UNSPECIFIED -> channels
        SortOption.ASC -> channels.sortedWith(
            compareBy<ChannelModel> { it.title.lowercase() }.thenBy { it.id },
        )
        SortOption.DESC -> channels.sortedWith(
            compareByDescending<ChannelModel> { it.title.lowercase() }.thenBy { it.id },
        )
        SortOption.RECENTLY -> channels.sortedWith(
            compareByDescending<ChannelModel> { it.seen }.thenBy { it.title.lowercase() },
        )
        SortOption.MIXED -> channels.sortedWith(
            compareByDescending<ChannelModel> { it.favourite }
                .thenByDescending { it.seen }
                .thenBy { it.title.lowercase() },
        )
    }

    fun findAdjacentIds(
        channels: List<ChannelModel>,
        currentChannelId: Int,
        category: String? = null,
        sort: SortOption = SortOption.UNSPECIFIED,
        includeHidden: Boolean = false,
    ): AdjacentChannelIds {
        val ordered = filterAndSort(
            channels = channels,
            category = category,
            sort = sort,
            includeHidden = includeHidden,
        )
        val index = ordered.indexOfFirst { it.id == currentChannelId }
        if (index == -1) return AdjacentChannelIds(prevId = null, nextId = null)
        return AdjacentChannelIds(
            prevId = ordered.getOrNull(index - 1)?.id,
            nextId = ordered.getOrNull(index + 1)?.id,
        )
    }
}

object CategoryOrganizer {

    fun organize(
        categories: Collection<String>,
        playlist: PlaylistModel,
        query: String = "",
        includeHidden: Boolean = false,
    ): List<String> {
        val normalizedQuery = query.trim()
        val hiddenSet = playlist.hiddenCategories.toSet()
        val pinnedOrder = playlist.pinnedCategories
            .withIndex()
            .associate { (index, value) -> value to index }

        return categories
            .asSequence()
            .distinct()
            .filter { category ->
                if (!includeHidden && category in hiddenSet) return@filter false
                if (normalizedQuery.isNotEmpty() && !category.contains(normalizedQuery, ignoreCase = true)) {
                    return@filter false
                }
                true
            }
            .sortedWith(
                compareBy<String>(
                    { pinnedOrder[it] ?: Int.MAX_VALUE },
                    { it.lowercase() },
                ),
            )
            .toList()
    }
}
