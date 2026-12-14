package com.m3u.domain.playback

import com.m3u.core.model.ReconnectModeOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pure-Kotlin continue-watching decision rules decoupled from Media3 Player.
 */
object ContinueWatchingPolicy {
    const val MIN_DURATION_MILLIS: Long = 15_000L
    const val MIN_REMAINING_MILLIS: Long = 5_000L
    const val MIN_REMAINING_RATIO: Float = 0.1f

    fun isPlaybackTrackable(isDynamic: Boolean, isSeekable: Boolean): Boolean =
        !isDynamic && isSeekable

    fun shouldStore(isDynamic: Boolean, isSeekable: Boolean): Boolean =
        isPlaybackTrackable(isDynamic, isSeekable)

    fun shouldReset(
        positionMillis: Long,
        durationMillis: Long,
        isDynamic: Boolean,
        isSeekable: Boolean,
        ignorePositionCondition: Boolean = false,
    ): Boolean {
        if (!isPlaybackTrackable(isDynamic, isSeekable)) return true
        if (ignorePositionCondition) return true
        if (durationMillis <= MIN_DURATION_MILLIS) return true
        val remaining = (durationMillis - positionMillis).coerceAtLeast(0L)
        if (remaining < MIN_REMAINING_MILLIS) return true
        val remainingRatio = remaining.toFloat() / durationMillis.toFloat()
        return remainingRatio <= MIN_REMAINING_RATIO
    }
}

sealed interface ReconnectDecision {
    data object Stop : ReconnectDecision
    data class RetryAfter(val attempt: Int, val delayMillis: Long) : ReconnectDecision
}

class ReconnectPolicy(
    private val maxRetryAttempts: Int = 3,
    private val baseDelayMillis: Long = 1_500L,
    private val maxDelayMillis: Long = 15_000L,
) {
    fun nextDecision(
        mode: ReconnectModeOption,
        previousAttempts: Int,
    ): ReconnectDecision = when (mode) {
        ReconnectModeOption.NO -> ReconnectDecision.Stop
        ReconnectModeOption.RETRY -> {
            val nextAttempt = previousAttempts + 1
            if (nextAttempt > maxRetryAttempts) {
                ReconnectDecision.Stop
            } else {
                ReconnectDecision.RetryAfter(
                    attempt = nextAttempt,
                    delayMillis = computeBackoff(nextAttempt),
                )
            }
        }
        ReconnectModeOption.RECONNECT -> {
            val nextAttempt = previousAttempts + 1
            ReconnectDecision.RetryAfter(
                attempt = nextAttempt,
                delayMillis = computeBackoff(nextAttempt),
            )
        }
    }

    private fun computeBackoff(attempt: Int): Long {
        val shift = (attempt - 1).coerceIn(0, 6)
        val raw = baseDelayMillis shl shift
        return raw.coerceAtMost(maxDelayMillis)
    }
}

sealed interface PlaybackState {
    data object Idle : PlaybackState
    data class Buffering(val channelId: Int) : PlaybackState
    data class Playing(val channelId: Int) : PlaybackState
    data class Paused(val channelId: Int) : PlaybackState
    data class Reconnecting(val channelId: Int, val attempt: Int, val delayMillis: Long) : PlaybackState
    data class Error(val channelId: Int?, val reason: String, val recoverable: Boolean) : PlaybackState
}

class PlaybackStateMachine(
    private val reconnectPolicy: ReconnectPolicy = ReconnectPolicy(),
) {
    private val _state = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var activeChannelId: Int? = null
    private var reconnectAttempts: Int = 0

    fun onPlayRequested(channelId: Int) {
        activeChannelId = channelId
        reconnectAttempts = 0
        _state.value = PlaybackState.Buffering(channelId)
    }

    fun onPlaying() {
        val channelId = activeChannelId ?: return
        reconnectAttempts = 0
        _state.value = PlaybackState.Playing(channelId)
    }

    fun onPaused() {
        val channelId = activeChannelId ?: return
        _state.value = PlaybackState.Paused(channelId)
    }

    fun onPlaybackError(
        reason: String,
        reconnectMode: ReconnectModeOption,
    ): ReconnectDecision {
        val channelId = activeChannelId
        if (channelId == null) {
            _state.value = PlaybackState.Error(null, reason, recoverable = false)
            return ReconnectDecision.Stop
        }
        val decision = reconnectPolicy.nextDecision(reconnectMode, reconnectAttempts)
        when (decision) {
            ReconnectDecision.Stop -> {
                _state.value = PlaybackState.Error(channelId, reason, recoverable = false)
            }
            is ReconnectDecision.RetryAfter -> {
                reconnectAttempts = decision.attempt
                _state.value = PlaybackState.Reconnecting(
                    channelId = channelId,
                    attempt = decision.attempt,
                    delayMillis = decision.delayMillis,
                )
            }
        }
        return decision
    }

    fun onReleased() {
        activeChannelId = null
        reconnectAttempts = 0
        _state.value = PlaybackState.Idle
    }
}
