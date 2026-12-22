package com.m3u.core.foundation.royal.debug

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Process
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import java.io.PrintWriter
import java.io.StringWriter
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

data class RoyalCrashReport(
    val timestampMillis: Long,
    val threadName: String,
    val summary: String,
    val stackTrace: String,
) {
    fun formatForClipboard(): String = buildString {
        appendLine("ROYAL Pro Debug Crash Report")
        appendLine("Timestamp: $timestampMillis")
        appendLine("Thread: $threadName")
        appendLine("Summary: $summary")
        appendLine()
        append(stackTrace)
    }
}

object RoyalDebugCrashStore {
    private const val PREFS_NAME = "royal_debug_crash_prefs"
    private const val KEY_TIMESTAMP = "crash_timestamp"
    private const val KEY_THREAD = "crash_thread"
    private const val KEY_SUMMARY = "crash_summary"
    private const val KEY_STACK_TRACE = "crash_stack_trace"
    private const val KEY_LAST_RELAUNCH_AT = "crash_last_relaunch_at"
    private const val MAX_STACK_TRACE_CHARS = 32_000

    fun createReport(
        threadName: String,
        throwable: Throwable,
        timestampMillis: Long = System.currentTimeMillis(),
    ): RoyalCrashReport {
        val summary = buildString {
            append(throwable::class.java.name)
            val message = throwable.message?.trim().orEmpty()
            if (message.isNotEmpty()) {
                append(": ")
                append(message)
            }
        }
        val writer = StringWriter()
        throwable.printStackTrace(PrintWriter(writer))
        val stackTrace = writer.toString().take(MAX_STACK_TRACE_CHARS)
        return RoyalCrashReport(
            timestampMillis = timestampMillis,
            threadName = threadName.ifBlank { "unknown" },
            summary = summary,
            stackTrace = stackTrace,
        )
    }

    fun saveCrash(context: Context, report: RoyalCrashReport) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putLong(KEY_TIMESTAMP, report.timestampMillis)
                .putString(KEY_THREAD, report.threadName)
                .putString(KEY_SUMMARY, report.summary)
                .putString(KEY_STACK_TRACE, report.stackTrace)
                .commit()
        }
    }

    fun readPendingCrash(context: Context): RoyalCrashReport? = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stackTrace = prefs.getString(KEY_STACK_TRACE, null)?.takeIf(String::isNotBlank)
            ?: return null
        RoyalCrashReport(
            timestampMillis = prefs.getLong(KEY_TIMESTAMP, 0L),
            threadName = prefs.getString(KEY_THREAD, "unknown").orEmpty().ifBlank { "unknown" },
            summary = prefs.getString(KEY_SUMMARY, "").orEmpty(),
            stackTrace = stackTrace,
        )
    }.getOrNull()

    fun clearPendingCrash(context: Context) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .remove(KEY_TIMESTAMP)
                .remove(KEY_THREAD)
                .remove(KEY_SUMMARY)
                .remove(KEY_STACK_TRACE)
                .apply()
        }
    }

    internal fun shouldAutoRelaunch(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        cooldownMillis: Long = 4_000L,
    ): Boolean = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastRelaunch = prefs.getLong(KEY_LAST_RELAUNCH_AT, 0L)
        if (nowMillis - lastRelaunch in 0L..cooldownMillis) {
            false
        } else {
            prefs.edit().putLong(KEY_LAST_RELAUNCH_AT, nowMillis).commit()
            true
        }
    }.getOrDefault(false)
}

object RoyalDebugCrashGuard {
    private val installed = AtomicBoolean(false)

    fun install(
        application: Application,
        isDebug: Boolean,
        recoveryActivityClass: Class<out Activity>,
    ) {
        if (!isDebug) return
        if (!installed.compareAndSet(false, true)) return

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val report = RoyalDebugCrashStore.createReport(
                threadName = thread.name,
                throwable = throwable,
            )
            RoyalDebugCrashStore.saveCrash(application, report)

            val relaunched = if (RoyalDebugCrashStore.shouldAutoRelaunch(application)) {
                runCatching {
                    val intent = Intent(application, recoveryActivityClass).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                Intent.FLAG_ACTIVITY_NO_ANIMATION,
                        )
                        putExtra(EXTRA_ROYAL_SHOW_CRASH_GUARD, true)
                    }
                    application.startActivity(intent)
                    true
                }.getOrDefault(false)
            } else {
                false
            }

            if (relaunched) {
                Process.killProcess(Process.myPid())
                exitProcess(10)
            } else {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }
}
