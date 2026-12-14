package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistStrategyOption

data class PlaylistDiffResult(
    val toInsert: List<ChannelModel>,
    val toUpdate: List<ChannelModel>,
    val toDeleteIds: List<Int>,
    val unchangedCount: Int,
)

object PlaylistDiffEngine {

    /**
     * Computes a deterministic diff between existing persisted channels and newly parsed channels.
     * User-owned state ([ChannelModel.id], [ChannelModel.favourite], [ChannelModel.hidden],
     * [ChannelModel.seen]) is preserved whenever a channel URL matches an existing entry.
     */
    fun diff(
        existing: List<ChannelModel>,
        incoming: List<ChannelModel>,
        strategy: PlaylistStrategyOption = PlaylistStrategyOption.ALL,
    ): PlaylistDiffResult {
        val existingByUrl = existing.associateBy { it.url }
        val deduplicatedIncoming = linkedMapOf<String, ChannelModel>()
        for (channel in incoming) {
            deduplicatedIncoming[channel.url] = channel
        }

        val toInsert = mutableListOf<ChannelModel>()
        val toUpdate = mutableListOf<ChannelModel>()
        var unchangedCount = 0

        for ((url, fresh) in deduplicatedIncoming) {
            val previous = existingByUrl[url]
            if (previous == null) {
                toInsert += fresh
            } else {
                val merged = fresh.copy(
                    id = previous.id,
                    favourite = previous.favourite,
                    hidden = previous.hidden,
                    seen = previous.seen,
                )
                if (merged == previous) {
                    unchangedCount++
                } else {
                    toUpdate += merged
                }
            }
        }

        val incomingUrls = deduplicatedIncoming.keys
        val toDeleteIds = existing
            .asSequence()
            .filter { it.url !in incomingUrls }
            .filter { channel ->
                when (strategy) {
                    PlaylistStrategyOption.ALL -> true
                    PlaylistStrategyOption.KEEP -> !channel.favourite
                }
            }
            .map { it.id }
            .toList()

        return PlaylistDiffResult(
            toInsert = toInsert,
            toUpdate = toUpdate,
            toDeleteIds = toDeleteIds,
            unchangedCount = unchangedCount,
        )
    }
}
