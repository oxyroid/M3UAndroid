package com.m3u.core.foundation.royal

import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import org.junit.Assert.assertTrue
import org.junit.Test

class RoyalDebugCrashGuardTest {
    @Test
    fun createReportFormatsSummaryAndStackTrace() {
        val cause = IllegalStateException("root cause")
        val crash = NullPointerException("Cannot invoke setValue on null flow").initCause(cause)

        val report = RoyalDebugCrashStore.createReport(
            threadName = "main",
            throwable = crash,
            timestampMillis = 123456789L,
        )

        assertTrue(report.summary.contains("NullPointerException"))
        assertTrue(report.summary.contains("Cannot invoke setValue on null flow"))
        assertTrue(report.stackTrace.contains("IllegalStateException: root cause"))
        assertTrue(report.formatForClipboard().contains("Thread: main"))
    }
}
