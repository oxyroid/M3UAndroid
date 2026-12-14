package com.m3u.parser.epg

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class EpgParserTest {

    private val parser = DefaultEpgParser()

    @Test
    fun `parses xmltv programmes, skips channel blocks, unescapes entities and cdata`() = runTest {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <tv generator-info-name="test">
              <channel id="ch1">
                <display-name>Channel 1</display-name>
              </channel>
              <programme start="20260601080000 +0800" stop="20260601090000 +0800" channel="ch1">
                <title lang="en">Tom &amp; Jerry &#35;1</title>
                <desc><![CDATA[Classic <cartoon> episode & fun]]></desc>
                <category lang="en">Kids</category>
                <category lang="en">Comedy</category>
                <icon src="https://img.test/tj.png?a=1&amp;b=2"/>
                <credits><actor>Someone</actor></credits>
              </programme>
              <programme start="20260601010000 +0000" stop="20260601020000 +0000" channel="ch2">
                <title>Evening News</title>
              </programme>
            </tv>
        """.trimIndent()

        val programmes = parser.parse(xml).toList()

        assertEquals(2, programmes.size)
        val first = programmes[0]
        assertEquals("ch1", first.channel)
        assertEquals("Tom & Jerry #1", first.title)
        assertEquals("Classic <cartoon> episode & fun", first.desc)
        assertEquals(listOf("Kids", "Comedy"), first.categories)
        assertEquals("https://img.test/tj.png?a=1&b=2", first.icon)

        val firstModel = first.toProgrammeModel("https://epg.test/guide.xml")
        assertEquals(1_780_272_000_000L, firstModel.start)
        assertEquals(1_780_275_600_000L, firstModel.end)
        assertEquals("ch1", firstModel.channelId)

        val second = programmes[1]
        assertEquals("ch2", second.channel)
        assertEquals("Evening News", second.title)
        assertNull(second.desc)
        assertNull(second.icon)
        assertEquals(emptyList(), second.categories)
    }

    @Test
    fun `parses xmltv timestamps with positive, negative, utc, and omitted offsets`() {
        val utc = EpgProgramme.parseXmltvTimestampMillis("20260601000000 +0000")
        val plus8 = EpgProgramme.parseXmltvTimestampMillis("20260601080000 +0800")
        val minus5 = EpgProgramme.parseXmltvTimestampMillis("20260531190000 -0500")
        val noOffset = EpgProgramme.parseXmltvTimestampMillis("20260601000000")

        assertNotNull(utc)
        assertEquals(utc, plus8)
        assertEquals(utc, minus5)
        assertEquals(utc, noOffset)
        assertNull(EpgProgramme.parseXmltvTimestampMillis("invalid"))
    }
}
