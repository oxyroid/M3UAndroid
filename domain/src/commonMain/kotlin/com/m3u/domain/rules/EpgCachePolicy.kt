package com.m3u.domain.rules

import com.m3u.core.model.PlaylistModel

object EpgCachePolicy {
    const val DEFAULT_TTL_MILLIS: Long = 6L * 60L * 60L * 1_000L

    fun shouldRefresh(
        lastUpdatedMillis: Long?,
        nowMillis: Long,
        ttlMillis: Long = DEFAULT_TTL_MILLIS,
        ignoreCache: Boolean = false,
    ): Boolean {
        if (ignoreCache) return true
        if (lastUpdatedMillis == null || lastUpdatedMillis <= 0L) return true
        if (ttlMillis <= 0L) return true
        return (nowMillis - lastUpdatedMillis) >= ttlMillis
    }

    fun collectUniqueEpgUrls(playlists: Iterable<PlaylistModel>): List<String> =
        playlists
            .asSequence()
            .flatMap { it.epgUrls.asSequence() }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()
}
