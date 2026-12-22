package com.m3u.data.royal

import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.StalkerPortalSessionState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
internal class StalkerPortalGatewayImpl @Inject constructor(
    private val preferencesStore: RoyalPreferencesStore,
) : StalkerPortalGateway {
    private val _sessionState = MutableStateFlow(
        preferencesStore.readStalkerPortal()
            ?.let(StalkerPortalSessionState::Configured)
            ?: StalkerPortalSessionState.Inactive,
    )
    override val sessionState: StateFlow<StalkerPortalSessionState> = _sessionState.asStateFlow()

    override suspend fun activatePortal(config: StalkerPortalConfig) {
        preferencesStore.saveStalkerPortal(config)
        _sessionState.value = StalkerPortalSessionState.Configured(config)
    }

    override suspend fun clearPortal() {
        preferencesStore.clearStalkerPortal()
        _sessionState.value = StalkerPortalSessionState.Inactive
    }

    override fun currentPortal(): StalkerPortalConfig? = preferencesStore.readStalkerPortal()
}
