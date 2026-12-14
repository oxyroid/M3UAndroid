package com.m3u.parser.xtream

import com.m3u.core.common.startsWithAny
import com.m3u.core.model.XtreamStreamType
import kotlinx.serialization.Serializable

@Serializable
data class XtreamInput(
    val basicUrl: String,
    val username: String,
    val password: String,
    val type: XtreamStreamType? = null,
) {
    companion object {
        private const val QUERY_TYPE = "xtream_type"

        fun createInfoUrl(
            basicUrl: String,
            username: String,
            password: String,
            vararg params: Pair<String, Any>,
        ): String {
            val base = normalizeBaseUrl(basicUrl)
            val queryParts = buildList {
                add("username=${encodeQueryComponent(username)}")
                add("password=${encodeQueryComponent(password)}")
                for ((key, value) in params) {
                    add("${encodeQueryComponent(key)}=${encodeQueryComponent(value.toString())}")
                }
            }
            return "$base/player_api.php?${queryParts.joinToString("&")}"
        }

        fun createActionUrl(
            basicUrl: String,
            username: String,
            password: String,
            action: XtreamAction,
            vararg params: Pair<String, Any>,
        ): String = createInfoUrl(basicUrl, username, password, *params) + "&action=${action.path}"

        fun createXmlUrl(
            basicUrl: String,
            username: String,
            password: String,
        ): String {
            val base = normalizeBaseUrl(basicUrl)
            return "$base/xmltv.php?username=${encodeQueryComponent(username)}&password=${encodeQueryComponent(password)}"
        }

        fun encodeToPlaylistUrl(
            input: XtreamInput,
            serverProtocol: String = "http",
            port: Int? = null,
        ): String {
            val parsed = parseAuthority(input.basicUrl)
            val resolvedPort = port ?: parsed.port
            val base = "$serverProtocol://${parsed.host}:$resolvedPort"
            val params = buildList {
                if (input.type != null) {
                    add(QUERY_TYPE to input.type.value)
                }
            }.toTypedArray()
            return createInfoUrl(base, input.username, input.password, *params)
        }

        fun decodeFromPlaylistUrl(url: String): XtreamInput {
            val parsed = parseAuthority(url)
            val queryIdx = url.indexOf('?')
            val query = if (queryIdx >= 0) {
                url.substring(queryIdx + 1).substringBefore('#')
            } else {
                ""
            }
            val queryMap = parseQuery(query)
            return XtreamInput(
                basicUrl = "${parsed.scheme}://${parsed.host}:${parsed.port}",
                username = queryMap["username"].orEmpty(),
                password = queryMap["password"].orEmpty(),
                type = XtreamStreamType.fromValueOrNull(queryMap[QUERY_TYPE]),
            )
        }

        fun decodeFromPlaylistUrlOrNull(url: String): XtreamInput? =
            runCatching { decodeFromPlaylistUrl(url) }.getOrNull()

        private fun normalizeBaseUrl(rawUrl: String): String {
            val parsed = parseAuthority(rawUrl)
            val defaultPort = if (parsed.scheme.equals("https", ignoreCase = true)) 443 else 80
            val portSuffix = if (parsed.port == defaultPort) "" else ":${parsed.port}"
            return "${parsed.scheme}://${parsed.host}$portSuffix"
        }

        private data class ParsedAuthority(
            val scheme: String,
            val host: String,
            val port: Int,
        )

        private fun parseAuthority(rawUrl: String): ParsedAuthority {
            val trimmed = rawUrl.trim()
            require(trimmed.isNotEmpty()) { "Xtream URL cannot be empty" }
            val withScheme = if (trimmed.startsWithAny("http://", "https://", ignoreCase = true)) {
                trimmed
            } else {
                "http://$trimmed"
            }
            val schemeEnd = withScheme.indexOf("://")
            val scheme = withScheme.substring(0, schemeEnd).lowercase()
            val remainder = withScheme.substring(schemeEnd + 3)
            val authority = remainder.substringBefore('/').substringBefore('?').substringBefore('#')
            require(authority.isNotEmpty()) { "Xtream URL host cannot be empty: $rawUrl" }

            val colonIdx = authority.lastIndexOf(':')
            val defaultPort = if (scheme == "https") 443 else 80
            val host: String
            val port: Int
            if (colonIdx > 0 && !authority.endsWith("]")) {
                host = authority.substring(0, colonIdx)
                port = authority.substring(colonIdx + 1).toIntOrNull()
                    ?: throw IllegalArgumentException("Invalid port in URL: $rawUrl")
            } else {
                host = authority
                port = defaultPort
            }
            require(host.isNotEmpty()) { "Xtream URL host cannot be empty: $rawUrl" }
            return ParsedAuthority(scheme = scheme, host = host, port = port)
        }

        private fun parseQuery(query: String): Map<String, String> = buildMap {
            if (query.isEmpty()) return@buildMap
            for (pair in query.split('&')) {
                if (pair.isEmpty()) continue
                val eqIdx = pair.indexOf('=')
                if (eqIdx < 0) {
                    put(decodeQueryComponent(pair), "")
                } else {
                    val key = decodeQueryComponent(pair.substring(0, eqIdx))
                    val value = decodeQueryComponent(pair.substring(eqIdx + 1))
                    put(key, value)
                }
            }
        }

        private fun encodeQueryComponent(value: String): String = buildString(value.length) {
            for (byte in value.encodeToByteArray()) {
                val c = byte.toInt().toChar()
                if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in "-_.~") {
                    append(c)
                } else {
                    append('%')
                    val unsigned = byte.toInt() and 0xFF
                    append(HEX_CHARS[unsigned ushr 4])
                    append(HEX_CHARS[unsigned and 0x0F])
                }
            }
        }

        private fun decodeQueryComponent(value: String): String {
            val bytes = ArrayList<Byte>(value.length)
            var i = 0
            while (i < value.length) {
                val ch = value[i]
                when {
                    ch == '+' -> {
                        bytes.add(' '.code.toByte())
                        i++
                    }
                    ch == '%' && i + 2 < value.length -> {
                        val hex = value.substring(i + 1, i + 3)
                        val decoded = hex.toIntOrNull(16)
                        if (decoded != null) {
                            bytes.add(decoded.toByte())
                            i += 3
                        } else {
                            bytes.add(ch.code.toByte())
                            i++
                        }
                    }
                    else -> {
                        for (b in ch.toString().encodeToByteArray()) {
                            bytes.add(b)
                        }
                        i++
                    }
                }
            }
            return bytes.toByteArray().decodeToString()
        }

        private const val HEX_CHARS = "0123456789ABCDEF"
        const val GET_SERIES_INFO_PARAM_ID = "series_id"
    }
}

@Serializable
enum class XtreamAction(val path: String) {
    GET_LIVE_STREAMS("get_live_streams"),
    GET_VOD_STREAMS("get_vod_streams"),
    GET_SERIES_STREAMS("get_series"),
    GET_LIVE_CATEGORIES("get_live_categories"),
    GET_VOD_CATEGORIES("get_vod_categories"),
    GET_SERIES_CATEGORIES("get_series_categories"),
    GET_VOD_INFO("get_vod_info"),
    GET_SERIES_INFO("get_series_info");

    companion object {
        fun fromPath(path: String): XtreamAction =
            entries.firstOrNull { it.path == path }
                ?: throw IllegalArgumentException("Unknown Xtream action: $path")
    }
}
