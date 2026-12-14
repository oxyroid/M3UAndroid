package com.m3u.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ProgrammeModel(
    val epgUrl: String,
    val start: Long,
    val end: Long,
    val title: String,
    val description: String = "",
    val icon: String? = null,
    val categories: List<String> = emptyList(),
    val channelId: String,
    val id: Int = 0,
) {
    fun isActiveAt(epochMillis: Long): Boolean = epochMillis in start until end
}

@Serializable
data class EpisodeModel(
    val title: String,
    val seriesId: Int,
    val season: String,
    val number: Int,
    val url: String,
    val id: Int = 0,
)

@Serializable
data class ColorSchemeModel(
    val argb: Int,
    val isDark: Boolean,
    val name: String,
) {
    companion object {
        const val NAME_TEMP = "temp"
    }
}
