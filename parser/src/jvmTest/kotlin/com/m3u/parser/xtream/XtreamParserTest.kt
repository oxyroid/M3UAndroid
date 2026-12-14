package com.m3u.parser.xtream

import com.m3u.core.model.XtreamStreamType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class XtreamParserTest {

    private val jsonParser = XtreamJsonParser()

    @Test
    fun encodesAndDecodesInputUrls() {
        val input = XtreamInput(
            basicUrl = "http://host.local:8080",
            username = "u+1",
            password = "p/1&2",
            type = XtreamStreamType.LIVE,
        )

        val encoded = XtreamInput.encodeToPlaylistUrl(input, serverProtocol = "https", port = 8443)
        val decoded = XtreamInput.decodeFromPlaylistUrl(encoded)

        assertEquals("https://host.local:8443", decoded.basicUrl)
        assertEquals("u+1", decoded.username)
        assertEquals("p/1&2", decoded.password)
        assertEquals(XtreamStreamType.LIVE, decoded.type)

        val xmlUrl = XtreamInput.createXmlUrl("http://host.local:8080", "u1", "p1")
        assertEquals("http://host.local:8080/xmltv.php?username=u1&password=p1", xmlUrl)
        assertNull(XtreamInput.decodeFromPlaylistUrlOrNull(""))
    }

    @Test
    fun parsesJsonPayloadsAndMapsModels() {
        val infoPayload = """{"user_info":{"username":"u1","status":"Active","allowed_output_formats":["ts"]},"server_info":{"port":"8080"}}"""
        val info = jsonParser.parseInfo(infoPayload)
        assertEquals("u1", info.userInfo.username)
        assertEquals(listOf("ts"), info.userInfo.allowedOutputFormats)

        val livePayload = """[{"stream_id":101,"name":"Ch1","epg_channel_id":"e1","category_id":5}]"""
        val live = jsonParser.parseLiveStreams(livePayload).single()
        val channel = live.toChannelModel(
            basicUrl = "http://host.local:8080",
            username = "u1",
            password = "p1",
            playlistUrl = "http://host.local:8080/list",
            categoryName = "Cat",
            containerExtension = "ts",
        )
        assertEquals("http://host.local:8080/live/u1/p1/101.ts", channel.url)
        assertEquals("e1", channel.relationId)

        val seriesPayload = """{"episodes":{"1":[{"id":"5001","episode_num":"1","title":"Ep1","container_extension":"mkv"}]}}"""
        val ep = jsonParser.parseSeriesInfo(seriesPayload).episodes["1"]!!.single().toEpisodeModel(
            seriesId = 77,
            season = "1",
            basicUrl = "http://host.local:8080",
            username = "u1",
            password = "p1",
        )
        assertEquals(5001, ep.id)
        assertEquals("http://host.local:8080/series/u1/p1/5001.mkv", ep.url)
    }
}
