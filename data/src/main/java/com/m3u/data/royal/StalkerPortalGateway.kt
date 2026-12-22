package com.m3u.data.royal

import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.StalkerPortalSessionState
import kotlinx.coroutines.flow.StateFlow

/**
 * Phase 2 extension seam for Stalker / MAG portal engines.
 * Phase 1 stores validated portal credentials and exposes active state cleanly.
 */
interface StalkerPortalGateway {
    val sessionState: StateFlow<StalkerPortalSessionState>
    suspend fun activatePortal(config: StalkerPortalConfig)
    suspend fun clearPortal()
    fun currentPortal(): StalkerPortalConfig?
}
