package com.m3u.domain.playback

import com.m3u.core.model.ChannelModel

enum class DrmScheme {
    WIDEVINE,
    CLEAR_KEY,
    PLAY_READY,
}

data class ClearKeyPair(
    val keyId: String,
    val key: String,
)

data class ResolvedDrmConfig(
    val scheme: DrmScheme,
    val licenseUrl: String?,
    val clearKeys: List<ClearKeyPair> = emptyList(),
    val rawLicenseKey: String,
)

/**
 * Pure-Kotlin DRM license parser extracted from ExoPlayer MediaSource setup.
 */
object DrmConfigResolver {

    fun resolve(channel: ChannelModel): ResolvedDrmConfig? =
        resolve(channel.licenseType, channel.licenseKey)

    fun resolve(licenseType: String?, licenseKey: String?): ResolvedDrmConfig? {
        val rawType = licenseType?.trim()?.lowercase().orEmpty()
        val rawKey = licenseKey?.trim().orEmpty()
        if (rawType.isEmpty() || rawKey.isEmpty()) return null

        val scheme = when (rawType) {
            ChannelModel.LICENSE_TYPE_WIDEVINE, "widevine" -> DrmScheme.WIDEVINE
            ChannelModel.LICENSE_TYPE_CLEAR_KEY,
            ChannelModel.LICENSE_TYPE_CLEAR_KEY_2,
            "org.w3.clearkey" -> DrmScheme.CLEAR_KEY
            ChannelModel.LICENSE_TYPE_PLAY_READY, "playready" -> DrmScheme.PLAY_READY
            else -> return null
        }

        val isHttpUrl = rawKey.startsWith("http://", ignoreCase = true) ||
            rawKey.startsWith("https://", ignoreCase = true)

        return if (scheme == DrmScheme.CLEAR_KEY && !isHttpUrl) {
            val pairs = parseInlineClearKeys(rawKey)
            if (pairs.isEmpty()) null else ResolvedDrmConfig(
                scheme = scheme,
                licenseUrl = null,
                clearKeys = pairs,
                rawLicenseKey = rawKey,
            )
        } else {
            ResolvedDrmConfig(
                scheme = scheme,
                licenseUrl = if (isHttpUrl) rawKey else null,
                rawLicenseKey = rawKey,
            )
        }
    }

    internal fun parseInlineClearKeys(rawKey: String): List<ClearKeyPair> =
        rawKey
            .split(',', ';')
            .mapNotNull { token ->
                val parts = token.trim().split(':')
                if (parts.size != 2) return@mapNotNull null
                val kid = parts[0].trim()
                val key = parts[1].trim()
                if (kid.isEmpty() || key.isEmpty()) null else ClearKeyPair(keyId = kid, key = key)
            }
}
