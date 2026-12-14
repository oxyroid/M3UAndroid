package com.m3u.domain.playback

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.ReconnectModeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackDomainTest {

    @Test
    fun `DrmConfigResolver parses Widevine URL and inline ClearKey pairs`() {
        val widevine = DrmConfigResolver.resolve(
            licenseType = ChannelModel.LICENSE_TYPE_WIDEVINE,
            licenseKey = "https://license.host.local/widevine",
        )
        assertEquals(DrmScheme.WIDEVINE, widevine?.scheme)
        assertEquals("https://license.host.local/widevine", widevine?.licenseUrl)

        val clearKey = DrmConfigResolver.resolve(
            licenseType = ChannelModel.LICENSE_TYPE_CLEAR_KEY,
            licenseKey = "kid1:key1,kid2:key2",
        )
        assertEquals(DrmScheme.CLEAR_KEY, clearKey?.scheme)
        assertNull(clearKey?.licenseUrl)
        assertEquals(
            listOf(ClearKeyPair("kid1", "key1"), ClearKeyPair("kid2", "key2")),
            clearKey?.clearKeys,
        )

        assertNull(DrmConfigResolver.resolve(licenseType = "unknown", licenseKey = "abc"))
        assertNull(DrmConfigResolver.resolve(licenseType = ChannelModel.LICENSE_TYPE_WIDEVINE, licenseKey = " "))
    }

    @Test
    fun `ContinueWatchingPolicy matches short duration and tail-threshold reset rules`() {
        assertFalse(ContinueWatchingPolicy.shouldStore(isDynamic = true, isSeekable = true))
        assertTrue(ContinueWatchingPolicy.shouldStore(isDynamic = false, isSeekable = true))

        // Short video <= 15s resets
        assertTrue(
            ContinueWatchingPolicy.shouldReset(
                positionMillis = 5_000L,
                durationMillis = 12_000L,
                isDynamic = false,
                isSeekable = true,
            ),
        )
        // Mid-way through 100s video keeps continue-watching
        assertFalse(
            ContinueWatchingPolicy.shouldReset(
                positionMillis = 50_000L,
                durationMillis = 100_000L,
                isDynamic = false,
                isSeekable = true,
            ),
        )
        // Within last 10% resets
        assertTrue(
            ContinueWatchingPolicy.shouldReset(
                positionMillis = 92_000L,
                durationMillis = 100_000L,
                isDynamic = false,
                isSeekable = true,
            ),
        )
    }

    @Test
    fun `PlaybackStateMachine applies retry backoff and resets attempts on Playing`() {
        val policy = ReconnectPolicy(maxRetryAttempts = 2, baseDelayMillis = 1_000L, maxDelayMillis = 10_000L)
        val machine = PlaybackStateMachine(policy)

        machine.onPlayRequested(channelId = 42)
        assertEquals(PlaybackState.Buffering(42), machine.state.value)

        val d1 = machine.onPlaybackError("network", ReconnectModeOption.RETRY)
        assertEquals(ReconnectDecision.RetryAfter(attempt = 1, delayMillis = 1_000L), d1)
        assertEquals(PlaybackState.Reconnecting(42, 1, 1_000L), machine.state.value)

        val d2 = machine.onPlaybackError("network", ReconnectModeOption.RETRY)
        assertEquals(ReconnectDecision.RetryAfter(attempt = 2, delayMillis = 2_000L), d2)

        val d3 = machine.onPlaybackError("network", ReconnectModeOption.RETRY)
        assertEquals(ReconnectDecision.Stop, d3)
        assertEquals(PlaybackState.Error(42, "network", recoverable = false), machine.state.value)

        // Recovery resets counter
        machine.onPlaying()
        assertEquals(PlaybackState.Playing(42), machine.state.value)
        val afterRecovery = machine.onPlaybackError("glitch", ReconnectModeOption.RECONNECT)
        assertEquals(ReconnectDecision.RetryAfter(attempt = 1, delayMillis = 1_000L), afterRecovery)

        machine.onReleased()
        assertEquals(PlaybackState.Idle, machine.state.value)
    }
}
