package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.PlaylistStrategyOption
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5BusinessRulesTest {

    @Test
    fun `EpgCachePolicy evaluates TTL and deduplicates EPG URLs`() {
        assertTrue(EpgCachePolicy.shouldRefresh(lastUpdatedMillis = null, nowMillis = 10_000L))
        assertFalse(EpgCachePolicy.shouldRefresh(lastUpdatedMillis = 5_000L, nowMillis = 10_000L, ttlMillis = 60_000L))
        assertTrue(EpgCachePolicy.shouldRefresh(lastUpdatedMillis = 5_000L, nowMillis = 70_000L, ttlMillis = 60_000L))
        assertTrue(EpgCachePolicy.shouldRefresh(lastUpdatedMillis = 9_999L, nowMillis = 10_000L, ttlMillis = 60_000L, ignoreCache = true))

        val urls = EpgCachePolicy.collectUniqueEpgUrls(
            listOf(
                PlaylistModel(title = "A", url = "http://host.local/a.m3u", epgUrls = listOf(" http://host.local/epg1.xml ", "")),
                PlaylistModel(title = "B", url = "http://host.local/b.m3u", epgUrls = listOf("http://host.local/epg1.xml", "http://host.local/epg2.xml")),
            ),
        )
        assertEquals(listOf("http://host.local/epg1.xml", "http://host.local/epg2.xml"), urls)
    }

    @Test
    fun `BackupCodec round-trips BackupSnapshot cleanly`() {
        val snapshot = BackupSnapshot(
            createdAtMillis = 1_700_000_000_000L,
            playlists = listOf(PlaylistModel(title = "Main", url = "http://host.local/main.m3u")),
            channels = listOf(ChannelModel(id = 1, url = "http://host.local/ch1", category = "News", title = "Ch 1", playlistUrl = "http://host.local/main.m3u", favourite = true)),
        )
        val encoded = BackupCodec.encode(snapshot)
        val decoded = BackupCodec.decode(encoded)
        assertEquals(snapshot, decoded)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `BackupCodec rejects future unsupported schemaVersion`() {
        BackupCodec.decode("""{"schemaVersion":99,"createdAtMillis":0,"playlists":[],"channels":[]}""")
    }

    @Test
    fun `SubscriptionOrchestrator emits full lifecycle and applies diff`() = runTest {
        val orchestrator = SubscriptionOrchestrator()
        var applied: PlaylistDiffResult? = null
        val playlistUrl = "http://host.local/list.m3u"

        val phases = orchestrator.execute(
            loadExisting = {
                listOf(
                    ChannelModel(id = 1, url = "http://host.local/1", category = "News", title = "Old", playlistUrl = playlistUrl, favourite = true),
                    ChannelModel(id = 2, url = "http://host.local/2", category = "News", title = "Drop", playlistUrl = playlistUrl),
                )
            },
            fetchIncoming = {
                listOf(
                    ChannelModel(url = "http://host.local/1", category = "News", title = "New", playlistUrl = playlistUrl),
                    ChannelModel(url = "http://host.local/3", category = "Sports", title = "Added", playlistUrl = playlistUrl),
                )
            },
            applyDiff = { applied = it },
            strategy = PlaylistStrategyOption.ALL,
        ).toList()

        assertEquals(4, phases.size)
        assertTrue(phases[0] is SubscriptionPhase.Fetching)
        assertEquals(SubscriptionPhase.Diffing(2), phases[1])
        assertEquals(SubscriptionPhase.Persisting(inserted = 1, updated = 1, deleted = 1), phases[2])
        assertTrue(phases[3] is SubscriptionPhase.Completed)
        assertEquals(listOf(2), applied?.toDeleteIds)
        assertTrue(applied?.toUpdate?.single()?.favourite == true)
    }
}
