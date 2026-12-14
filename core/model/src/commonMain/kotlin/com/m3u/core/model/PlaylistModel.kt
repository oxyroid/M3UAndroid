package com.m3u.core.model

import com.m3u.core.common.startsWithAny
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistModel(
    val title: String,
    val url: String,
    val pinnedCategories: List<String> = emptyList(),
    val hiddenCategories: List<String> = emptyList(),
    val source: DataSourceType = DataSourceType.M3U,
    val userAgent: String? = null,
    val epgUrls: List<String> = emptyList(),
    val autoRefreshProgrammes: Boolean = false,
    val xtreamType: XtreamStreamType? = null,
) {
    val isSeries: Boolean
        get() = source == DataSourceType.XTREAM && xtreamType == XtreamStreamType.SERIES

    val isVod: Boolean
        get() = source == DataSourceType.XTREAM && xtreamType == XtreamStreamType.VOD

    val isRefreshable: Boolean
        get() = source == DataSourceType.M3U &&
            url != URL_IMPORTED &&
            !url.startsWithAny("file://", "content://", ignoreCase = true)

    companion object {
        const val URL_IMPORTED = "imported"
    }
}
