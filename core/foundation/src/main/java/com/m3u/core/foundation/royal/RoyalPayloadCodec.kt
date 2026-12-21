package com.m3u.core.foundation.royal

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object RoyalPayloadCodec {
    private const val ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890"
    private const val MAX_INSERT_LENGTH = 20
    private const val MAX_INSERT_POSITION = 42
    private const val PREFIX_SALT = "jI9NanD1ro8id"
    private const val SUFFIX_SALT = "Gold4Ibo1pRo0"
    private val NEWLINE_REGEX = Regex("[\\n\\r]")
    private val NON_ASCII_REGEX = Regex("[^\\p{ASCII}]")

    private val AES_KEY_CODE_POINTS = intArrayOf(
        0x24, 0x4D, 0x30, 0x33, 0x43, 0x63, 0x23, 0x74,
        0x67, 0x79, 0x78, 0x47, 0x44, 0x57, 0x77, 0x70,
        0x62, 0x6B, 0x71, 0x61, 0x4B, 0x62, 0x53, 0x73,
        0x53, 0x6C, 0x47, 0x73, 0x6E, 0x75, 0x32, 0x71,
    )

    fun encodeObfuscated(
        plainText: String,
        random: Random = Random.Default,
    ): String {
        val base64 = Base64.getEncoder()
            .encodeToString(plainText.toByteArray(StandardCharsets.UTF_8))
            .trim()
        if (base64.isEmpty()) return "aa"

        val insertLength = random.nextInt(MAX_INSERT_LENGTH)
        val insertPosition = minOf(random.nextInt(base64.length), MAX_INSERT_POSITION)
        val noise = buildString(insertLength) {
            repeat(insertLength) {
                append(ALPHABET[random.nextInt(ALPHABET.length)])
            }
        }
        return buildString(base64.length + insertLength + 2) {
            append(base64, 0, insertPosition)
            append(noise)
            append(base64, insertPosition, base64.length)
            append(ALPHABET[insertPosition])
            append(ALPHABET[insertLength])
        }
    }

    fun decodeObfuscated(encoded: String): String {
        require(encoded.length >= 2) { "Obfuscated payload is too short." }
        val offset = ALPHABET.indexOf(encoded[encoded.length - 2])
        val count = ALPHABET.indexOf(encoded[encoded.length - 1])
        val body = encoded.substring(0, encoded.length - 2)
        require(offset >= 0 && count >= 0 && offset + count <= body.length) {
            "Obfuscated payload suffix is out of bounds."
        }
        val base64 = body.substring(0, offset) + body.substring(offset + count)
        val decoded = Base64.getMimeDecoder().decode(base64)
        return String(decoded, StandardCharsets.UTF_8).trim()
    }

    fun buildAuthQueryPayload(
        androidId: String,
        parentControl: String = "0000",
        appType: String,
        version: String = ROYAL_APP_VERSION,
        random: Random = Random.Default,
    ): String {
        val json = buildJsonObject {
            put("mac_address", androidId)
            put("parent_control", parentControl)
            put("app_type", appType)
            put("version", version)
        }.toString()
        return encodeObfuscated(json, random)
    }

    fun buildAuthPostBodyJson(
        androidId: String,
        appType: String,
        version: String = ROYAL_APP_VERSION,
        isPaid: Boolean = false,
        random: Random = Random.Default,
    ): String {
        val encodedDeviceId = Base64.getEncoder()
            .encodeToString(androidId.toByteArray(StandardCharsets.UTF_8))
            .trim()
        val innerJson = buildJsonObject {
            put("app_device_id", encodedDeviceId)
            put("app_type", appType)
            put("version", version)
            put("is_paid", isPaid)
        }.toString()
        val obfuscatedData = encodeObfuscated(innerJson, random)
            .replace(NEWLINE_REGEX, "")
            .trim()
        return buildJsonObject {
            put("data", obfuscatedData)
        }.toString()
    }

    fun saltedTransform(value: String): String = when {
        value.length >= 6 -> buildString {
            append(value, 0, 3)
            append(PREFIX_SALT)
            append(value, 3, value.length - 3)
            append(SUFFIX_SALT)
            append(value, value.length - 3, value.length)
        }

        value.length >= 3 -> buildString {
            append(value, 0, 3)
            append(PREFIX_SALT)
            append(value, 3, value.length)
        }

        else -> value + SUFFIX_SALT
    }

    fun saltedBase64(value: String): String {
        val firstPass = saltedTransform(value.replace(NEWLINE_REGEX, ""))
            .replace(NEWLINE_REGEX, "")
        val encoded = Base64.getEncoder()
            .encodeToString(firstPass.toByteArray(StandardCharsets.UTF_8))
            .trim()
            .replace(NEWLINE_REGEX, "")
        return saltedTransform(encoded).replace(NEWLINE_REGEX, "")
    }

    fun sha512Token(
        seed: String,
        timestampMillis: Long,
    ): String {
        val timestamp = timestampMillis.toString()
        val normalized = Normalizer.normalize(
            saltedBase64(seed + timestamp),
            Normalizer.Form.NFD,
        )
            .replace(NON_ASCII_REGEX, "")
            .replace(NEWLINE_REGEX, "")
            .trim()
        val digest = MessageDigest.getInstance("SHA-512")
            .digest(normalized.toByteArray(StandardCharsets.UTF_8))
        val hex = buildString(digest.size * 2) {
            for (byte in digest) {
                val value = byte.toInt() and 0xFF
                if (value < 0x10) append('0')
                append(Integer.toHexString(value))
            }
        }.replace(NEWLINE_REGEX, "")
        return saltedBase64(hex + timestamp)
    }

    fun decryptAesCbcOrNull(cipherBytes: ByteArray): String? = runCatching {
        val keyString = buildString(AES_KEY_CODE_POINTS.size) {
            for (codePoint in AES_KEY_CODE_POINTS) {
                append(codePoint.toChar())
            }
        }
        val keySpec = SecretKeySpec(keyString.toByteArray(StandardCharsets.UTF_8), "AES")
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        val zeroIv = IvParameterSpec(ByteArray(cipher.blockSize))
        cipher.init(Cipher.DECRYPT_MODE, keySpec, zeroIv)
        String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
    }.getOrNull()
}
