package com.m3u.parser.xtream

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

class XtreamJsonParser(
    private val json: Json = DefaultJson,
) {
    fun parseInfo(payload: String): XtreamInfo =
        json.decodeFromString(XtreamInfo.serializer(), payload)

    fun parseCategories(payload: String): List<XtreamCategory> =
        json.decodeFromString(payload)

    fun parseLiveStreams(payload: String): List<XtreamLive> =
        json.decodeFromString(payload)

    fun parseVodStreams(payload: String): List<XtreamVod> =
        json.decodeFromString(payload)

    fun parseSeriesStreams(payload: String): List<XtreamSerial> =
        json.decodeFromString(payload)

    fun parseSeriesInfo(payload: String): XtreamChannelInfo =
        json.decodeFromString(XtreamChannelInfo.serializer(), payload)

    companion object {
        @OptIn(ExperimentalSerializationApi::class)
        val DefaultJson: Json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            isLenient = true
            coerceInputValues = true
        }
    }
}
