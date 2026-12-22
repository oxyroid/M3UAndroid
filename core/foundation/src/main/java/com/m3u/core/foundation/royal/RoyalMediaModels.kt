package com.m3u.core.foundation.royal

import androidx.compose.runtime.Immutable

const val ROYAL_DEFAULT_SPORT_URL = "https://yallatree.online/matches-today/"

enum class RoyalStreamFormat(val storageValue: String, val label: String) {
    TS("ts", "MPEG-TS (.ts)"),
    HLS("m3u8", "HLS (.m3u8)");

    companion object {
        fun fromStorageValue(value: String?): RoyalStreamFormat =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: TS
    }
}

enum class RoyalExternalPlayerOption(val storageValue: String, val label: String) {
    INTERNAL("internal", "Internal Player"),
    SYSTEM_CHOOSER("external", "External Player");

    companion object {
        fun fromStorageValue(value: String?): RoyalExternalPlayerOption =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: INTERNAL
    }
}

@Immutable
data class RoyalSettingsState(
    val parentControlEnabled: Boolean = false,
    val parentControlPin: String = "0000",
    val languageCode: String = "en",
    val streamFormat: RoyalStreamFormat = RoyalStreamFormat.TS,
    val externalPlayer: RoyalExternalPlayerOption = RoyalExternalPlayerOption.INTERNAL,
    val autoRefreshPlaylist: Boolean = true,
    val use24HourTime: Boolean = true,
    val subtitleTextSizeSp: Int = 18,
    val subtitleTextColorHex: String = "#ffffff",
    val subtitleBackgroundColorHex: String = "#80000000",
    val deviceFormFactor: RoyalDeviceFormFactor = RoyalDeviceFormFactor.MOBILE,
    val sportUrl: String = ROYAL_DEFAULT_SPORT_URL,
)

@Immutable
data class RoyalResumePoint(
    val mediaKey: String,
    val positionMs: Long,
    val seasonPos: Int = 0,
    val episodePos: Int = 0,
)

@Immutable
data class RoyalCastMember(
    val id: Int = 0,
    val name: String,
    val character: String = "",
    val profilePath: String = "",
)

@Immutable
data class RoyalVodMetadata(
    val title: String,
    val plot: String = "",
    val genre: String = "",
    val releaseYear: String = "",
    val duration: String = "",
    val rating: String = "",
    val trailerYoutubeKey: String = "",
    val tmdbId: String = "",
    val cast: List<RoyalCastMember> = emptyList(),
)

@Immutable
data class RoyalSubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

/**
 * Pure Kotlin SRT parser ported from the reference SubtitleView timestamp/cue logic.
 */
object RoyalSrtParser {
    private val TIME_LINE_REGEX = Regex(
        """(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})\s*-->\s*(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})""",
    )

    fun parse(content: String): List<RoyalSubtitleCue> {
        if (content.isBlank()) return emptyList()
        val normalized = content.replace("\r\n", "\n").replace('\r', '\n')
        val blocks = normalized.split(Regex("\n\\s*\n"))
        val cues = mutableListOf<RoyalSubtitleCue>()
        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLineIndex = lines.indexOfFirst { TIME_LINE_REGEX.containsMatchIn(it) }
            if (timeLineIndex < 0) continue
            val match = TIME_LINE_REGEX.find(lines[timeLineIndex]) ?: continue
            val startMs = toMillis(
                hours = match.groupValues[1],
                minutes = match.groupValues[2],
                seconds = match.groupValues[3],
                millis = match.groupValues[4],
            )
            val endMs = toMillis(
                hours = match.groupValues[5],
                minutes = match.groupValues[6],
                seconds = match.groupValues[7],
                millis = match.groupValues[8],
            )
            val text = lines.drop(timeLineIndex + 1).joinToString("\n").trim()
            if (text.isNotEmpty() && endMs >= startMs) {
                cues += RoyalSubtitleCue(startMs = startMs, endMs = endMs, text = text)
            }
        }
        return cues.sortedBy { it.startMs }
    }

    fun findActiveCue(cues: List<RoyalSubtitleCue>, positionMs: Long): RoyalSubtitleCue? =
        cues.firstOrNull { positionMs in it.startMs..it.endMs }

    private fun toMillis(hours: String, minutes: String, seconds: String, millis: String): Long {
        val h = hours.toLongOrNull() ?: 0L
        val m = minutes.toLongOrNull() ?: 0L
        val s = seconds.toLongOrNull() ?: 0L
        val msPadded = millis.padEnd(3, '0').take(3).toLongOrNull() ?: 0L
        return ((h * 3_600L) + (m * 60L) + s) * 1_000L + msPadded
    }
}
