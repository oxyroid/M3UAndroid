package com.m3u.parser.m3u

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class M3uParserTest {

    private val parser = DefaultM3uParser()

    @Test
    fun parsesEntriesAndMetadata() = runTest {
        val content = listOf(
            "#EXTM3U",
            """#EXTINF:-1 tvg-id="c1" tvg-name="C1" tvg-logo="https://host.local/1.png" group-title="GroupA",Title One""",
            "https://host.local/a",
            "",
            """#EXTINF:120.5 tvg-id=c2 tvg-name=C2 group-title="GroupB",Title Two""",
            "https://host.local/b",
        ).joinToString("\n")

        val entries = parser.parse("\uFEFF$content").toList()

        assertEquals(2, entries.size)
        assertEquals("c1", entries[0].id)
        assertEquals("C1", entries[0].name)
        assertEquals("GroupA", entries[0].group)
        assertEquals("Title One", entries[0].title)
        assertEquals("https://host.local/a", entries[0].url)

        assertEquals("c2", entries[1].id)
        assertEquals("C2", entries[1].name)
        assertEquals(120.5, entries[1].duration)
        assertNull(entries[1].licenseType)
    }

    @Test
    fun terminatesOnTrailingComments() = runTest {
        val content = listOf(
            "#EXTM3U",
            "#EXTINF:-1,First",
            "https://host.local/a",
            "#EXTINF:-1,Dangling",
        ).joinToString("\n")

        val entries = parser.parse(content).toList()

        assertEquals(1, entries.size)
        assertEquals("First", entries.single().title)
    }

    @Test
    fun mapsToChannelModelWithFallbackRelationId() {
        val entry = M3uEntry(
            id = "",
            name = "FallbackName",
            group = "Local",
            title = "Item 1",
            url = "https://host.local/item1",
        )

        val channel = entry.toChannelModel(
            playlistUrl = "https://host.local/list",
            seen = 99L,
        )

        assertEquals("https://host.local/item1", channel.url)
        assertEquals("FallbackName", channel.relationId)
        assertEquals(99L, channel.seen)
        assertNull(channel.cover)
    }
}
