package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {

    @Test
    fun `build orders continue watching, unseen favorites, and discoverable categories without duplicates`() {
        val playlistUrl = "https://host.local/p.m3u"
        val playlist = PlaylistModel(
            title = "Main",
            url = playlistUrl,
            pinnedCategories = listOf("Sports"),
            hiddenCategories = listOf("HiddenCat"),
        )
        val ch1 = ChannelModel(id = 1, url = "http://host.local/1", category = "News", title = "News 1", playlistUrl = playlistUrl, favourite = true, seen = 1_000L)
        val ch2 = ChannelModel(id = 2, url = "http://host.local/2", category = "Sports", title = "Sport 1", playlistUrl = playlistUrl, favourite = true, seen = 100L)
        val ch3 = ChannelModel(id = 3, url = "http://host.local/3", category = "HiddenCat", title = "Secret", playlistUrl = playlistUrl, favourite = false)
        val ch4 = ChannelModel(id = 4, url = "http://host.local/4", category = "Movies", title = "Movie 1", playlistUrl = playlistUrl, favourite = true, seen = 9_900L)

        val feed = RecommendationEngine.build(
            playlists = listOf(playlist),
            channelsByPlaylist = mapOf(playlistUrl to listOf(ch1, ch2, ch3, ch4)),
            continueWatching = listOf(ch1 to 45_000L),
            nowMillis = 10_000L,
            unseenThresholdMillis = 5_000L,
            maxDiscoverPerPlaylist = 2,
        )

        // 1st: ContinueWatching ch1 (not duplicated into UnseenFavorite)
        assertEquals(RecommendationItem.ContinueWatching(ch1, 45_000L), feed[0])
        // 2nd: UnseenFavorite ch2 (ch4 seen recently at 9_900L is skipped)
        assertEquals(RecommendationItem.UnseenFavorite(ch2), feed[1])
        // 3rd & 4th: DiscoverCategory -> pinned "Sports" first, then "Movies" (alphabetical, HiddenCat excluded)
        val discovers = feed.drop(2)
        assertEquals(2, discovers.size)
        assertTrue(discovers[0] == RecommendationItem.DiscoverCategory(playlist, "Sports"))
        assertTrue(discovers[1] == RecommendationItem.DiscoverCategory(playlist, "Movies"))
    }
}
