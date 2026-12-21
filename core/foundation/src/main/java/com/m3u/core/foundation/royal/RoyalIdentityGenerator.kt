package com.m3u.core.foundation.royal

import java.security.MessageDigest
import java.util.Locale

object RoyalIdentityGenerator {
    private val MAC_REGEX = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")
    private const val DEFAULT_SEED = "royal-default-seed"
    private const val MAC_DOMAIN = "royal_pro_mac_v1:"
    private const val KEY_DOMAIN = "royal_pro_key_v1:"
    private const val DEVICE_KEY_MODULO = 1_000_000L

    fun deriveMacAddress(seed: String): String {
        val normalized = normalizeSeed(seed)
        val digest = sha256("$MAC_DOMAIN$normalized")
        val firstOctet = (digest[0].toInt() and 0xFE) or 0x02
        return String.format(
            Locale.ROOT,
            "%02X:%02X:%02X:%02X:%02X:%02X",
            firstOctet and 0xFF,
            digest[1].toInt() and 0xFF,
            digest[2].toInt() and 0xFF,
            digest[3].toInt() and 0xFF,
            digest[4].toInt() and 0xFF,
            digest[5].toInt() and 0xFF,
        )
    }

    fun deriveDeviceKey(seed: String): String {
        val normalized = normalizeSeed(seed)
        val digest = sha256("$KEY_DOMAIN$normalized")
        val unsignedInt =
            ((digest[0].toLong() and 0xFFL) shl 24) or
                ((digest[1].toLong() and 0xFFL) shl 16) or
                ((digest[2].toLong() and 0xFFL) shl 8) or
                (digest[3].toLong() and 0xFFL)
        val keyValue = unsignedInt % DEVICE_KEY_MODULO
        return String.format(Locale.ROOT, "%06d", keyValue)
    }

    fun isValidMacAddress(candidate: String?): Boolean {
        val trimmed = candidate?.trim().orEmpty()
        return MAC_REGEX.matches(trimmed)
    }

    private fun normalizeSeed(seed: String): String =
        seed.trim().lowercase(Locale.ROOT).ifEmpty { DEFAULT_SEED }

    private fun sha256(value: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
}
