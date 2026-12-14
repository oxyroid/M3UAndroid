package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.ProgrammeModel

data class EpgTimeline(
    val current: ProgrammeModel?,
    val upcoming: List<ProgrammeModel>,
    val progressRatio: Float,
)

object EpgMatcher {

    fun matchChannelProgrammes(
        channel: ChannelModel,
        programmes: List<ProgrammeModel>,
    ): List<ProgrammeModel> {
        val relationId = channel.relationId?.trim().orEmpty()
        if (relationId.isNotEmpty()) {
            val exactMatches = programmes.filter {
                it.channelId.equals(relationId, ignoreCase = true)
            }
            if (exactMatches.isNotEmpty()) {
                return exactMatches.sortedBy { it.start }
            }
        }

        val normalizedTitle = normalizeKey(channel.title)
        if (normalizedTitle.isEmpty()) return emptyList()

        return programmes
            .filter { normalizeKey(it.channelId) == normalizedTitle }
            .sortedBy { it.start }
    }

    fun resolveTimeline(
        programmes: List<ProgrammeModel>,
        nowMillis: Long,
        maxUpcoming: Int = 5,
    ): EpgTimeline {
        val ordered = programmes.sortedBy { it.start }
        val current = ordered.firstOrNull { it.isActiveAt(nowMillis) }
        val upcoming = ordered
            .filter { it.start >= nowMillis && it != current }
            .take(maxUpcoming.coerceAtLeast(0))
        val progress = current?.let { calculateProgress(it, nowMillis) } ?: 0f
        return EpgTimeline(
            current = current,
            upcoming = upcoming,
            progressRatio = progress,
        )
    }

    fun calculateProgress(programme: ProgrammeModel, nowMillis: Long): Float {
        val duration = programme.end - programme.start
        if (duration <= 0L) return 0f
        val elapsed = (nowMillis - programme.start).coerceIn(0L, duration)
        return (elapsed.toDouble() / duration.toDouble()).toFloat()
    }

    fun sliceWindow(
        programmes: List<ProgrammeModel>,
        windowStartMillis: Long,
        windowEndMillis: Long,
    ): List<ProgrammeModel> {
        if (windowEndMillis <= windowStartMillis) return emptyList()
        return programmes
            .filter { it.end > windowStartMillis && it.start < windowEndMillis }
            .sortedBy { it.start }
    }

    internal fun normalizeKey(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            if (ch.isLetterOrDigit()) {
                append(ch.lowercaseChar())
            }
        }
    }
}
