package com.m3u.core.foundation.royal.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.core.net.toUri

const val EXTRA_ROYAL_SKIP_SPLASH = "com.m3u.royal.EXTRA_SKIP_SPLASH"
const val EXTRA_ROYAL_SHOW_CRASH_GUARD = "com.m3u.royal.EXTRA_SHOW_CRASH_GUARD"

fun enforceRoyalLandscape(activity: Activity) {
    runCatching {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
}

fun copyTextToClipboardSafely(
    context: Context,
    label: String,
    text: String,
): Boolean = runCatching {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        ?: return false
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    true
}.getOrDefault(false)

fun openExternalUrlSafely(context: Context, url: String): Boolean = runCatching {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    true
}.getOrDefault(false)

fun exitApplicationCleanly(activity: Activity) {
    activity.finishAndRemoveTask()
    activity.finishAffinity()
}
