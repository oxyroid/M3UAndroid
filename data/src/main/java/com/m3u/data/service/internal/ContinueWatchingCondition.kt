package com.m3u.data.service.internal

import androidx.media3.common.Player
import com.m3u.domain.playback.ContinueWatchingPolicy

internal interface ContinueWatchingCondition<P : Player> {
    fun isStoringSupported(player: P): Boolean
    fun isRestoringSupported(player: P): Boolean
    fun isResettingSupported(player: P, ignorePositionCondition: Boolean = false): Boolean

    companion object {
        @Suppress("UNCHECKED_CAST")
        inline fun <reified P : Player> getInstance(): ContinueWatchingCondition<P> =
            when (P::class) {
                Player::class -> CommonContinueWatchingCondition as ContinueWatchingCondition<P>
                else -> throw IllegalArgumentException("Unsupported player type: ${P::class}")
            }
    }
}

internal object CommonContinueWatchingCondition : ContinueWatchingCondition<Player> {
    override fun isStoringSupported(player: Player): Boolean {
        if (!player.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)) return false
        return ContinueWatchingPolicy.shouldStore(
            isDynamic = player.isCurrentMediaItemDynamic,
            isSeekable = player.isCurrentMediaItemSeekable,
        )
    }

    override fun isRestoringSupported(player: Player): Boolean =
        player.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)

    override fun isResettingSupported(player: Player, ignorePositionCondition: Boolean): Boolean {
        if (!player.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)) return true
        return ContinueWatchingPolicy.shouldReset(
            positionMillis = player.contentPosition,
            durationMillis = player.contentDuration,
            isDynamic = player.isCurrentMediaItemDynamic,
            isSeekable = player.isCurrentMediaItemSeekable,
            ignorePositionCondition = ignorePositionCondition,
        )
    }
}
