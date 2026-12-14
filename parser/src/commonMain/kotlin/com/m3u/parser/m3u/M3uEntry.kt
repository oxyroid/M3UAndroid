package com.m3u.parser.m3u

import com.m3u.core.model.ChannelModel
import kotlinx.serialization.Serializable

@Serializable
data class M3uEntry(
    val id: String = "",
    val name: String = "",
    val cover: String = "",
    val group: String = "",
    val title: String = "",
    val url: String = "",
    val duration: Double = -1.0,
    val licenseType: String? = null,
    val licenseKey: String? = null,
) {
    fun resolveUrl(playlistUrl: String): String {
        val fileScheme = "file:///"
        if (!url.startsWith(fileScheme)) return url
        val relativePath = url.removePrefix(fileScheme)
        val queryIndex = playlistUrl.indexOfAny(charArrayOf('?', '#'))
        val baseWithoutQuery = if (queryIndex >= 0) playlistUrl.substring(0, queryIndex) else playlistUrl
        val lastSlash = baseWithoutQuery.lastIndexOf('/')
        return if (lastSlash >= 0) {
            baseWithoutQuery.substring(0, lastSlash + 1) + relativePath
        } else {
            relativePath
        }
    }

    fun toChannelModel(
        playlistUrl: String,
        seen: Long = 0L,
    ): ChannelModel {
        val relationId = id.ifEmpty { name }.ifEmpty { null }
        return ChannelModel(
            url = resolveUrl(playlistUrl),
            category = group,
            title = title,
            cover = cover.ifEmpty { null },
            playlistUrl = playlistUrl,
            seen = seen,
            licenseType = licenseType,
            licenseKey = licenseKey,
            relationId = relationId,
        )
    }
}
