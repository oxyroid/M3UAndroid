package com.m3u.parser.m3u

import com.m3u.core.common.M3uLogger
import com.m3u.core.common.NoOpLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface M3uParser {
    fun parse(lines: Sequence<String>): Flow<M3uEntry>

    fun parse(content: String): Flow<M3uEntry> = parse(content.lineSequence())
}

class DefaultM3uParser(
    private val logger: M3uLogger = NoOpLogger,
) : M3uParser {

    override fun parse(lines: Sequence<String>): Flow<M3uEntry> = flow {
        val iterator = lines
            .mapIndexed { index, raw ->
                val cleaned = if (index == 0) raw.removePrefix("\uFEFF") else raw
                cleaned.trim()
            }
            .filter { it.isNotEmpty() }
            .dropWhile { it.startsWith(M3U_HEADER_MARK) }
            .iterator()

        var infoMatch: MatchResult? = null
        val kodiMatches = mutableListOf<MatchResult>()

        while (iterator.hasNext()) {
            var currentLine = iterator.next()
            while (currentLine.startsWith("#")) {
                logger.d(TAG, "Parsing protocol line: $currentLine")
                if (currentLine.startsWith(M3U_INFO_MARK)) {
                    infoMatch = infoRegex.matchEntire(
                        currentLine.drop(M3U_INFO_MARK.length).trim()
                    )
                } else if (currentLine.startsWith(KODI_MARK)) {
                    kodiPropRegex.matchEntire(
                        currentLine.drop(KODI_MARK.length).trim()
                    )?.also { kodiMatches += it }
                }

                if (iterator.hasNext()) {
                    currentLine = iterator.next()
                } else {
                    currentLine = ""
                    break
                }
            }

            if (currentLine.isEmpty() || infoMatch == null) {
                infoMatch = null
                kodiMatches.clear()
                continue
            }

            val duration = infoMatch.groups[1]?.value?.toDoubleOrNull() ?: -1.0
            val attributesText = infoMatch.groups[2]?.value.orEmpty().trim()
            val title = infoMatch.groups[3]?.value.orEmpty().trim()

            val metadata = buildMap {
                for (match in metadataRegex.findAll(attributesText)) {
                    val key = match.groups[1]?.value?.trim().orEmpty()
                    val value = (match.groups[2] ?: match.groups[3])?.value?.trim()
                    if (key.isNotEmpty() && !value.isNullOrEmpty()) {
                        put(key, value)
                    }
                }
            }

            val kodiMetadata = buildMap {
                for (match in kodiMatches) {
                    val key = match.groups[1]?.value?.trim().orEmpty()
                    val value = match.groups[2]?.value?.trim()
                    if (key.isNotEmpty() && !value.isNullOrEmpty()) {
                        put(key, value)
                    }
                }
            }

            emit(
                M3uEntry(
                    id = metadata[M3U_TVG_ID_MARK].orEmpty(),
                    name = metadata[M3U_TVG_NAME_MARK].orEmpty(),
                    cover = metadata[M3U_TVG_LOGO_MARK].orEmpty(),
                    group = metadata[M3U_GROUP_TITLE_MARK].orEmpty(),
                    title = title,
                    url = currentLine,
                    duration = duration,
                    licenseType = kodiMetadata[KODI_LICENSE_TYPE],
                    licenseKey = kodiMetadata[KODI_LICENSE_KEY],
                )
            )

            infoMatch = null
            kodiMatches.clear()
        }
    }

    companion object {
        private const val TAG = "DefaultM3uParser"
        private const val M3U_HEADER_MARK = "#EXTM3U"
        private const val M3U_INFO_MARK = "#EXTINF:"
        private const val KODI_MARK = "#KODIPROP:"

        private val infoRegex = """(-?\d+(?:\.\d+)?)(.*),(.*)""".toRegex()
        private val kodiPropRegex = """([^=]+)=(.+)""".toRegex()
        private val metadataRegex = """([\w\-_.]+)=\s*(?:"([^"]*)"|(\S+))""".toRegex()

        const val M3U_TVG_LOGO_MARK = "tvg-logo"
        const val M3U_TVG_ID_MARK = "tvg-id"
        const val M3U_TVG_NAME_MARK = "tvg-name"
        const val M3U_GROUP_TITLE_MARK = "group-title"

        const val KODI_LICENSE_TYPE = "inputstream.adaptive.license_type"
        const val KODI_LICENSE_KEY = "inputstream.adaptive.license_key"
    }
}
