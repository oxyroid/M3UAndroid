package com.m3u.data.royal

import com.m3u.core.foundation.royal.RoyalPayloadCodec
import javax.inject.Inject
import javax.inject.Singleton

data class RoyalAuthHeaderContext(
    val androidId: String,
    val appType: String,
    val version: String,
    val timestampMillis: Long,
)

interface RoyalAuthHeaderProvider {
    fun createHeaders(context: RoyalAuthHeaderContext): Map<String, String>
}

@Singleton
class DefaultRoyalAuthHeaderProvider @Inject constructor() : RoyalAuthHeaderProvider {
    override fun createHeaders(context: RoyalAuthHeaderContext): Map<String, String> = mapOf(
        "Accept" to "application/json",
    )

    /**
     * Generates the six legacy SHA-512 / salted Base64 token values from MainActivity.W()
     * so custom Worker header names can be plugged in without changing repository code.
     */
    fun computeLegacyIboTokens(context: RoyalAuthHeaderContext): List<String> {
        val deviceTag = "${context.appType}_${context.version}"
        val now = context.timestampMillis
        return listOf(
            RoyalPayloadCodec.sha512Token("${context.androidId}$now${now * 2L}", now),
            RoyalPayloadCodec.sha512Token("${context.androidId}___$deviceTag", now),
            RoyalPayloadCodec.sha512Token("${context.androidId}___${deviceTag}__$now", now),
            RoyalPayloadCodec.sha512Token("${context.androidId}$now", now),
            RoyalPayloadCodec.sha512Token(context.androidId, now),
            RoyalPayloadCodec.saltedBase64(context.androidId),
        )
    }
}
