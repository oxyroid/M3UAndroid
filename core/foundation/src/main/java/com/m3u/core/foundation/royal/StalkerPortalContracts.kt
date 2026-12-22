package com.m3u.core.foundation.royal

import androidx.compose.runtime.Immutable

@Immutable
data class StalkerPortalConfig(
    val portalName: String,
    val portalUrl: String,
    val macAddress: String,
    val updatedAtEpochMillis: Long,
)

sealed interface StalkerPortalSessionState {
    data object Inactive : StalkerPortalSessionState
    data class Configured(val config: StalkerPortalConfig) : StalkerPortalSessionState
}
