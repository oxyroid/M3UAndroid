package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistStrategyOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistDiffEngineTest {

    private val playlistUrl = "https://host.local/list.m3u"

    @Test
    fun `diff preserves user state on update and respects SKIP_FAVORITE deletion strategy`() {
        val existing = listOf(
            ChannelModel(id = 10, url = "http://host.local/1", category = "News", title = "Old Title", playlistUrl = playlistUrl, favourite = true, seen = 1234L),
            ChannelModel(id = 11, url = "http://host.local/2", category = "News", title = "Same", playlistUrl = playlistUrl),
            ChannelModel(id = 12, url = "http://host.local/3", category = "Sports", title = "Removed Fav", playlistUrl = playlistUrl, favourite = true),
            ChannelModel(id = 13, url = "http://host.local/4", category = "Sports", title = "Removed Normal", playlistUrl = playlistUrl, favourite = false),
        )
        val incoming = listOf(
            ChannelModel(url = "http://host.local/1", category = "News", title = "Updated Title", playlistUrl = playlistUrl),
            ChannelModel(url = "http://host.local/2", category = "News", title = "Same", playlistUrl = playlistUrl),
            ChannelModel(url = "http://host.local/5", category = "Movies", title = "Brand New", playlistUrl = playlistUrl),
            // Duplicate URL in incoming stream should deduplicate cleanly
            ChannelModel(url = "http://host.local/5", category = "Movies", title = "Brand New v2", playlistUrl = playlistUrl),
        )

        val skipFavResult = PlaylistDiffEngine.diff(
            existing = existing,
            incoming = incoming,
            strategy = PlaylistStrategyOption.KEEP,
        )
        assertEquals(1, skipFavResult.toInsert.size)
        assertEquals("Brand New v2", skipFavResult.toInsert.single().title)
        assertEquals(1, skipFavResult.toUpdate.size)
        val updated = skipFavResult.toUpdate.single()
        assertEquals(10, updated.id)
        assertTrue(updated.favourite)
        assertEquals(1234L, updated.seen)
        assertEquals("Updated Title", updated.title)
        assertEquals(1, skipFavResult.unchangedCount)
        assertEquals(listOf(13), skipFavResult.toDeleteIds)

        val allStrategyResult = PlaylistDiffEngine.diff(
            existing = existing,
            incoming = incoming,
            strategy = PlaylistStrategyOption.ALL,
        )
        assertEquals(listOf(12, 13), allStrategyResult.toDeleteIds)
    }
}
