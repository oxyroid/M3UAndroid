package com.m3u.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ChannelModel(
    val url: String,
    val category: String,
    val title: String,
    val cover: String? = null,
    val playlistUrl: String,
    val licenseType: String? = null,
    val licenseKey: String? = null,
    val id: Int = 0,
    val favourite: Boolean = false,
    val hidden: Boolean = false,
    val seen: Long = 0L,
    val relationId: String? = null,
) {
    companion object {
        const val LICENSE_TYPE_WIDEVINE = "com.widevine.alpha"
        const val LICENSE_TYPE_CLEAR_KEY = "clearkey"
        const val LICENSE_TYPE_CLEAR_KEY_2 = "org.w3.clearkey"
        const val LICENSE_TYPE_PLAY_READY = "com.microsoft.playready"
    }
}

@Serializable
data class AdjacentChannelIds(
    val prevId: Int?,
    val nextId: Int?,
)
