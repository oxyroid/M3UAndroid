package com.m3u.core.foundation.royal

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

sealed interface RoyalPlaylistTarget {
    data class Stalker(
        val title: String,
        val portalUrl: String,
        val macAddress: String,
        val rawUrl: String,
    ) : RoyalPlaylistTarget

    data class Xtream(
        val title: String,
        val basicUrl: String,
        val username: String,
        val password: String,
        val rawUrl: String,
    ) : RoyalPlaylistTarget

    data class M3u(
        val title: String,
        val url: String,
    ) : RoyalPlaylistTarget

    data class Invalid(
        val rawUrl: String,
    ) : RoyalPlaylistTarget
}

object RoyalUrlClassifier {
    private val PLAYLIST_PATH_REGEX = Regex("/playlist/([^/]+)/([^/?#]+)")

    fun classify(
        entry: RoyalUrlEntry,
        fallbackMac: String,
    ): RoyalPlaylistTarget {
        val cleaned = entry.url.trim().replace(" ", "")
        if (cleaned.isEmpty()) return RoyalPlaylistTarget.Invalid(entry.url)

        val normalizedUrl = normalizeHttpUrl(cleaned)
            ?: return RoyalPlaylistTarget.Invalid(entry.url)
        val uri = runCatching { URI(normalizedUrl) }.getOrNull()
            ?: return RoyalPlaylistTarget.Invalid(entry.url)
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            return RoyalPlaylistTarget.Invalid(entry.url)
        }
        val authority = uri.authority?.takeIf(String::isNotBlank)
            ?: return RoyalPlaylistTarget.Invalid(entry.url)
        val title = entry.name.trim().ifEmpty { "Royal Pro" }
        val queryPairs = parseQueryPairs(uri.rawQuery)
        val declaredType = entry.type?.trim()?.lowercase()
        val path = uri.rawPath.orEmpty()

        val isStalker = declaredType == "stalker" ||
            queryPairs.any { (key, _) -> key.equals("stalker_mac", ignoreCase = true) } ||
            path.contains("/stalker_portal/", ignoreCase = true) ||
            ((path.endsWith("/c", ignoreCase = true) || path.contains("/c/", ignoreCase = true)) &&
                queryPairs.none { (key, _) -> key.equals("username", ignoreCase = true) })
        if (isStalker) {
            val macParam = queryPairs
                .firstOrNull { (key, _) -> key.equals("stalker_mac", ignoreCase = true) }
                ?.second
                ?.takeIf(String::isNotBlank)
            val resolvedMac = (macParam ?: fallbackMac).trim()
            val cleanedPortalUrl = stripQueryParam(normalizedUrl, "stalker_mac")
            return RoyalPlaylistTarget.Stalker(
                title = title,
                portalUrl = cleanedPortalUrl,
                macAddress = resolvedMac,
                rawUrl = normalizedUrl,
            )
        }

        val queryUsername = queryPairs
            .firstOrNull { (key, _) -> key.equals("username", ignoreCase = true) }
            ?.second
            ?.takeIf(String::isNotBlank)
        val queryPassword = queryPairs
            .firstOrNull { (key, _) -> key.equals("password", ignoreCase = true) }
            ?.second
            ?.takeIf(String::isNotBlank)
        if (queryUsername != null && queryPassword != null) {
            return RoyalPlaylistTarget.Xtream(
                title = title,
                basicUrl = "$scheme://$authority",
                username = queryUsername,
                password = queryPassword,
                rawUrl = normalizedUrl,
            )
        }

        val pathMatch = PLAYLIST_PATH_REGEX.find(path)
        if (pathMatch != null) {
            val userSegment = decodeSegment(pathMatch.groupValues[1])
            val passSegment = decodeSegment(pathMatch.groupValues[2])
            val isM3uFile = userSegment.endsWith(".m3u", ignoreCase = true) ||
                userSegment.endsWith(".m3u8", ignoreCase = true) ||
                passSegment.endsWith(".m3u", ignoreCase = true) ||
                passSegment.endsWith(".m3u8", ignoreCase = true)
            if (userSegment.isNotBlank() && passSegment.isNotBlank() && !isM3uFile) {
                return RoyalPlaylistTarget.Xtream(
                    title = title,
                    basicUrl = "$scheme://$authority",
                    username = userSegment,
                    password = passSegment,
                    rawUrl = normalizedUrl,
                )
            }
        }

        return RoyalPlaylistTarget.M3u(
            title = title,
            url = normalizedUrl,
        )
    }

    fun computeSourceId(url: String): String {
        val stripped = url
            .replace(":", "")
            .replace("/", "")
            .replace(".", "")
            .replace("?", "")
            .replace("=", "")
            .replace("&", "")
        return stripped.ifBlank { "m3u" }
    }

    private fun normalizeHttpUrl(raw: String): String? {
        val withScheme = when {
            raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) -> raw

            raw.contains("://") -> return null
            else -> "http://$raw"
        }
        return runCatching {
            val parsed = URI(withScheme)
            if (parsed.host.isNullOrBlank()) null else withScheme
        }.getOrNull()
    }

    private fun parseQueryPairs(rawQuery: String?): List<Pair<String, String>> {
        if (rawQuery.isNullOrBlank()) return emptyList()
        return rawQuery.split('&').mapNotNull { token ->
            if (token.isBlank()) return@mapNotNull null
            val eqIndex = token.indexOf('=')
            val key = if (eqIndex >= 0) token.substring(0, eqIndex) else token
            val rawValue = if (eqIndex >= 0) token.substring(eqIndex + 1) else ""
            decodeSegment(key) to decodeSegment(rawValue)
        }
    }

    private fun stripQueryParam(url: String, paramName: String): String {
        val fragmentSplit = url.split('#', limit = 2)
        val withoutFragment = fragmentSplit[0]
        val fragment = fragmentSplit.getOrNull(1)?.let { "#$it" }.orEmpty()
        val queryIndex = withoutFragment.indexOf('?')
        if (queryIndex < 0) return url
        val base = withoutFragment.substring(0, queryIndex)
        val remainingPairs = withoutFragment.substring(queryIndex + 1)
            .split('&')
            .filter { pair ->
                pair.isNotBlank() &&
                    !decodeSegment(pair.substringBefore('=')).equals(paramName, ignoreCase = true)
            }
        return if (remainingPairs.isEmpty()) {
            "$base$fragment"
        } else {
            "$base?${remainingPairs.joinToString("&")}$fragment"
        }
    }

    private fun decodeSegment(value: String): String =
        runCatching { URLDecoder.decode(value, StandardCharsets.UTF_8.name()) }.getOrDefault(value)
}
