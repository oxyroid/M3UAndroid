package com.m3u.core.foundation.royal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class RoyalUrlClassifierTest {
    @Test
    fun `classifies stalker url with explicit stalker_mac parameter`() {
        val target = RoyalUrlClassifier.classify(
            entry = RoyalUrlEntry(
                id = "1",
                name = "Gold Portal",
                url = "http://mag.example.com:8080/c/?stalker_mac=00%3A1A%3A79%3A11%3A22%3A33&foo=bar",
            ),
            fallbackMac = "02:00:00:00:00:01",
        )
        val stalker = assertIs<RoyalPlaylistTarget.Stalker>(target)
        assertEquals("Gold Portal", stalker.title)
        assertEquals("00:1A:79:11:22:33", stalker.macAddress)
        assertEquals("http://mag.example.com:8080/c/?foo=bar", stalker.portalUrl)
    }

    @Test
    fun `classifies xtream query url`() {
        val target = RoyalUrlClassifier.classify(
            entry = RoyalUrlEntry(
                id = "2",
                name = "My Xtream",
                url = "http://iptv.example.com:8080/get.php?username=alice&password=secret&type=m3u_plus",
            ),
            fallbackMac = "02:00:00:00:00:01",
        )
        val xtream = assertIs<RoyalPlaylistTarget.Xtream>(target)
        assertEquals("http://iptv.example.com:8080", xtream.basicUrl)
        assertEquals("alice", xtream.username)
        assertEquals("secret", xtream.password)
    }

    @Test
    fun `classifies xtream path style url`() {
        val target = RoyalUrlClassifier.classify(
            entry = RoyalUrlEntry(
                id = "3",
                name = "Path Xtream",
                url = "https://panel.example.com/playlist/bob/pass123/m3u_plus",
            ),
            fallbackMac = "02:00:00:00:00:01",
        )
        val xtream = assertIs<RoyalPlaylistTarget.Xtream>(target)
        assertEquals("https://panel.example.com", xtream.basicUrl)
        assertEquals("bob", xtream.username)
        assertEquals("pass123", xtream.password)
    }

    @Test
    fun `classifies regular m3u url and rejects blank`() {
        val m3u = RoyalUrlClassifier.classify(
            entry = RoyalUrlEntry(id = "4", name = "Public TV", url = "https://example.org/channels.m3u8"),
            fallbackMac = "02:00:00:00:00:01",
        )
        assertIs<RoyalPlaylistTarget.M3u>(m3u)

        val invalid = RoyalUrlClassifier.classify(
            entry = RoyalUrlEntry(id = "5", name = "Broken", url = "   "),
            fallbackMac = "02:00:00:00:00:01",
        )
        assertIs<RoyalPlaylistTarget.Invalid>(invalid)
    }

    @Test
    fun `computeSourceId removes url separators`() {
        assertEquals(
            "httpexamplecomaplistm3ufoo1bar2",
            RoyalUrlClassifier.computeSourceId("http://example.com/a/plist.m3u?foo=1&bar=2"),
        )
    }
}
