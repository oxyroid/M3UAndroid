package com.m3u.parser.epg

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface EpgParser {
    fun parse(xml: String): Flow<EpgProgramme>
}

/**
 * Pure Kotlin streaming XMLTV parser (no Android XmlPullParser dependency)
 * so EPG parsing works identically across KMP targets.
 */
class DefaultEpgParser : EpgParser {

    override fun parse(xml: String): Flow<EpgProgramme> = flow {
        val cleaned = xml.removePrefix("\uFEFF")
        var pos = 0
        val length = cleaned.length

        while (pos < length) {
            val startTagIdx = cleaned.indexOf("<programme", pos)
            if (startTagIdx < 0) break

            val afterTagName = startTagIdx + "<programme".length
            if (afterTagName < length && !cleaned[afterTagName].isWhitespace() && cleaned[afterTagName] != '>' && cleaned[afterTagName] != '/') {
                pos = afterTagName
                continue
            }

            val openTagEnd = findTagEnd(cleaned, afterTagName)
            if (openTagEnd < 0) break

            val isSelfClosing = cleaned[openTagEnd - 1] == '/'
            val attrSlice = cleaned.substring(
                afterTagName,
                if (isSelfClosing) openTagEnd - 1 else openTagEnd,
            )
            val attrs = parseAttributes(attrSlice)
            val channel = attrs["channel"].orEmpty()
            val start = attrs["start"]
            val stop = attrs["stop"]

            if (isSelfClosing) {
                if (channel.isNotEmpty()) {
                    emit(
                        EpgProgramme(
                            channel = channel,
                            start = start,
                            stop = stop,
                        )
                    )
                }
                pos = openTagEnd + 1
                continue
            }

            val closeTagIdx = cleaned.indexOf("</programme>", openTagEnd + 1)
            if (closeTagIdx < 0) break

            val innerXml = cleaned.substring(openTagEnd + 1, closeTagIdx)
            val programme = parseProgrammeBody(
                channel = channel,
                start = start,
                stop = stop,
                body = innerXml,
            )
            if (programme.channel.isNotEmpty()) {
                emit(programme)
            }

            pos = closeTagIdx + "</programme>".length
        }
    }

    private fun parseProgrammeBody(
        channel: String,
        start: String?,
        stop: String?,
        body: String,
    ): EpgProgramme {
        var title: String? = null
        var desc: String? = null
        var icon: String? = null
        val categories = mutableListOf<String>()

        var i = 0
        val len = body.length
        while (i < len) {
            val tagStart = body.indexOf('<', i)
            if (tagStart < 0) break

            if (body.startsWith("<!--", tagStart)) {
                val commentEnd = body.indexOf("-->", tagStart + 4)
                i = if (commentEnd < 0) len else commentEnd + 3
                continue
            }

            val tagEnd = findTagEnd(body, tagStart + 1)
            if (tagEnd < 0) break

            val rawTag = body.substring(tagStart + 1, tagEnd).trim()
            if (rawTag.startsWith("/") || rawTag.startsWith("?") || rawTag.startsWith("!")) {
                i = tagEnd + 1
                continue
            }

            val selfClosing = rawTag.endsWith("/")
            val tagContent = if (selfClosing) rawTag.dropLast(1).trim() else rawTag
            val spaceIdx = tagContent.indexOfFirst { it.isWhitespace() }
            val tagName = if (spaceIdx < 0) tagContent else tagContent.substring(0, spaceIdx)
            val attrText = if (spaceIdx < 0) "" else tagContent.substring(spaceIdx + 1)

            if (tagName == "icon") {
                val src = parseAttributes(attrText)["src"]
                if (!src.isNullOrBlank()) {
                    icon = unescapeXml(src)
                }
                if (selfClosing) {
                    i = tagEnd + 1
                } else {
                    val closeIdx = body.indexOf("</icon>", tagEnd + 1)
                    i = if (closeIdx < 0) tagEnd + 1 else closeIdx + "</icon>".length
                }
                continue
            }

            if (selfClosing) {
                i = tagEnd + 1
                continue
            }

            val closeMarker = "</$tagName>"
            val closeIdx = body.indexOf(closeMarker, tagEnd + 1)
            if (closeIdx < 0) {
                i = tagEnd + 1
                continue
            }

            val innerText = extractText(body.substring(tagEnd + 1, closeIdx))
            when (tagName) {
                "title" -> if (title == null) title = innerText
                "desc" -> if (desc == null) desc = innerText
                "category" -> if (innerText.isNotEmpty()) categories += innerText
            }
            i = closeIdx + closeMarker.length
        }

        return EpgProgramme(
            channel = channel,
            start = start,
            stop = stop,
            title = title,
            desc = desc,
            icon = icon,
            categories = categories,
        )
    }

    private fun findTagEnd(source: String, fromIndex: Int): Int {
        var quote: Char? = null
        for (idx in fromIndex until source.length) {
            val ch = source[idx]
            if (quote != null) {
                if (ch == quote) quote = null
            } else {
                when (ch) {
                    '"', '\'' -> quote = ch
                    '>' -> return idx
                }
            }
        }
        return -1
    }

    private fun parseAttributes(attrText: String): Map<String, String> = buildMap {
        for (match in ATTR_REGEX.findAll(attrText)) {
            val key = match.groupValues[1]
            val value = match.groupValues[2].ifEmpty { match.groupValues[3] }
            put(key, unescapeXml(value))
        }
    }

    private fun extractText(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("<![CDATA[") && trimmed.endsWith("]]>")) {
            return trimmed.removePrefix("<![CDATA[").removeSuffix("]]>").trim()
        }
        return unescapeXml(trimmed)
    }

    private fun unescapeXml(value: String): String {
        if ('&' !in value) return value
        val replacedNumeric = NUMERIC_ENTITY_REGEX.replace(value) { match ->
            val rawCode = match.groupValues[1]
            val codePoint = if (rawCode.startsWith("x", ignoreCase = true)) {
                rawCode.drop(1).toIntOrNull(16)
            } else {
                rawCode.toIntOrNull(10)
            }
            codePoint?.toChar()?.toString() ?: match.value
        }
        return replacedNumeric
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
    }

    companion object {
        private val ATTR_REGEX = """([\w:-]+)\s*=\s*(?:"([^"]*)"|'([^']*)')""".toRegex()
        private val NUMERIC_ENTITY_REGEX = """&#(x[0-9A-Fa-f]+|\d+);""".toRegex()
    }
}
