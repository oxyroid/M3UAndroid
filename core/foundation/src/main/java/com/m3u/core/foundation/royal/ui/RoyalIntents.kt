package com.m3u.core.foundation.royal.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

const val EXTRA_ROYAL_SKIP_SPLASH = "com.m3u.royal.EXTRA_SKIP_SPLASH"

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
