package com.m3u.core.foundation.royal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoyalSrtParserTest {

    @Test
    fun `parse reads multi-line SRT cues and resolves active cue by position`() {
        val srt = """
            1
            00:00:01,500 --> 00:00:04,000
            Hello Royal Pro
            Line two

            2
            00:01:05.250 --> 00:01:08.750
            Second cue
        """.trimIndent()

        val cues = RoyalSrtParser.parse(srt)
        assertEquals(2, cues.size)
        assertEquals(1_500L, cues[0].startMs)
        assertEquals(4_000L, cues[0].endMs)
        assertEquals("Hello Royal Pro\nLine two", cues[0].text)
        assertEquals(65_250L, cues[1].startMs)
        assertEquals(68_750L, cues[1].endMs)

        assertEquals("Hello Royal Pro\nLine two", RoyalSrtParser.findActiveCue(cues, 2_000L)?.text)
        assertEquals("Second cue", RoyalSrtParser.findActiveCue(cues, 66_000L)?.text)
        assertNull(RoyalSrtParser.findActiveCue(cues, 10_000L))
    }
}
