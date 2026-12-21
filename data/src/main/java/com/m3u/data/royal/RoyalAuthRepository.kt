package com.m3u.data.royal

import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.RoyalAuthResponse

sealed interface RoyalAuthOutcome {
    data class Authenticated(
        val response: RoyalAuthResponse,
        val fromCache: Boolean,
    ) : RoyalAuthOutcome

    data class Failed(
        val reason: String,
    ) : RoyalAuthOutcome
}

interface RoyalAuthRepository {
    suspend fun authenticate(
        onAttemptProgress: (attempt: Int, maxAttempts: Int) -> Unit = { _, _ -> },
    ): RoyalAuthOutcome

    fun getCachedAppInfo(): AppInfoModel?
}
