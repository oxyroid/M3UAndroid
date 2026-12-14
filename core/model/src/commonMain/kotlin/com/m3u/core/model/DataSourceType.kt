package com.m3u.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DataSourceType(
    val value: String,
    val supported: Boolean = false,
) {
    M3U("m3u", supported = true),
    EPG("epg", supported = true),
    XTREAM("xtream", supported = true),
    EMBY("emby", supported = false),
    DROPBOX("dropbox", supported = false);

    companion object {
        fun fromValue(value: String): DataSourceType =
            fromValueOrNull(value) ?: throw IllegalArgumentException("Unsupported DataSourceType: $value")

        fun fromValueOrNull(value: String): DataSourceType? =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) }
    }
}

@Serializable
enum class XtreamStreamType(val value: String) {
    LIVE("live"),
    VOD("vod"),
    SERIES("series");

    companion object {
        fun fromValueOrNull(value: String?): XtreamStreamType? =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) }
    }
}
