package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.ProgrammeModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpgMatcherTest {

    private val epgUrl = "https://host.local/epg.xml"
    private val programmes = listOf(
        ProgrammeModel(epgUrl = epgUrl, start = 1_000L, end = 2_000L, title = "Morning", channelId = "cctv.1"),
        ProgrammeModel(epgUrl = epgUrl, start = 2_000L, end = 3_000L, title = "Noon", channelId = "cctv.1"),
        ProgrammeModel(epgUrl = epgUrl, start = 3_000L, end = 4_000L, title = "Evening", channelId = "cctv.1"),
        ProgrammeModel(epgUrl = epgUrl, start = 1_500L, end = 2_500L, title = "Other Show", channelId = "other.hd"),
    )

    @Test
    fun `matchChannelProgrammes prefers relationId and falls back to normalized title`() {
        val byRelation = ChannelModel(
            url = "http://host.local/a",
            category = "News",
            title = "Channel One",
            playlistUrl = "https://host.local/p.m3u",
            relationId = "CCTV.1",
        )
        assertEquals(3, EpgMatcher.matchChannelProgrammes(byRelation, programmes).size)

        val byTitleFallback = ChannelModel(
            url = "http://host.local/b",
            category = "News",
            title = "Other - HD!",
            playlistUrl = "https://host.local/p.m3u",
            relationId = null,
        )
        val matched = EpgMatcher.matchChannelProgrammes(byTitleFallback, programmes)
        assertEquals(listOf("Other Show"), matched.map { it.title })
    }

    @Test
    fun `resolveTimeline computes active programme, progress ratio, and upcoming list`() {
        val cctvProgrammes = programmes.filter { it.channelId == "cctv.1" }
        val timeline = EpgMatcher.resolveTimeline(
            programmes = cctvProgrammes,
            nowMillis = 2_250L,
            maxUpcoming = 2,
        )
        assertEquals("Noon", timeline.current?.title)
        assertEquals(0.25f, timeline.progressRatio, 0.001f)
        assertEquals(listOf("Evening"), timeline.upcoming.map { it.title })

        val gap = EpgMatcher.resolveTimeline(
            programmes = cctvProgrammes,
            nowMillis = 500L,
            maxUpcoming = 2,
        )
        assertNull(gap.current)
        assertEquals(0f, gap.progressRatio, 0.001f)
        assertEquals(listOf("Morning", "Noon"), gap.upcoming.map { it.title })
    }

    @Test
    fun `sliceWindow returns overlapping programmes in chronological order`() {
        val window = EpgMatcher.sliceWindow(
            programmes = programmes,
            windowStartMillis = 1_800L,
            windowEndMillis = 2_600L,
        )
        assertEquals(listOf("Morning", "Other Show", "Noon"), window.map { it.title })
    }
}
