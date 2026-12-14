package com.m3u.parser.epg

import com.m3u.core.model.ProgrammeModel
import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.toInstant
import kotlinx.serialization.Serializable

@Serializable
data class EpgProgramme(
    val channel: String,
    val start: String? = null,
    val stop: String? = null,
    val title: String? = null,
    val desc: String? = null,
    val icon: String? = null,
    val categories: List<String> = emptyList(),
) {
    fun toProgrammeModel(epgUrl: String): ProgrammeModel = ProgrammeModel(
        epgUrl = epgUrl,
        start = start?.let(::parseXmltvTimestampMillis) ?: 0L,
        end = stop?.let(::parseXmltvTimestampMillis) ?: 0L,
        title = title.orEmpty(),
        description = desc.orEmpty(),
        icon = icon,
        categories = categories,
        channelId = channel,
    )

    companion object {
        private val TIMESTAMP_REGEX =
            """^(\d{4})(\d{2})(\d{2})(\d{2})(\d{2})(\d{2})(?:\s*(Z|UTC|([+-])(\d{2})(\d{2})))?$"""
                .toRegex(RegexOption.IGNORE_CASE)

        fun parseXmltvTimestampMillis(raw: String): Long? {
            val match = TIMESTAMP_REGEX.matchEntire(raw.trim()) ?: return null
            val year = match.groupValues[1].toIntOrNull() ?: return null
            val month = match.groupValues[2].toIntOrNull() ?: return null
            val day = match.groupValues[3].toIntOrNull() ?: return null
            val hour = match.groupValues[4].toIntOrNull() ?: return null
            val minute = match.groupValues[5].toIntOrNull() ?: return null
            val second = match.groupValues[6].toIntOrNull() ?: return null

            val offset = when {
                match.groupValues[8].isNotEmpty() -> {
                    val sign = if (match.groupValues[8] == "-") -1 else 1
                    val offsetHours = match.groupValues[9].toIntOrNull() ?: return null
                    val offsetMinutes = match.groupValues[10].toIntOrNull() ?: return null
                    UtcOffset(hours = sign * offsetHours, minutes = sign * offsetMinutes)
                }
                else -> UtcOffset.ZERO
            }

            return runCatching {
                LocalDateTime(year, month, day, hour, minute, second)
                    .toInstant(FixedOffsetTimeZone(offset))
                    .toEpochMilliseconds()
            }.getOrNull()
        }
    }
}
