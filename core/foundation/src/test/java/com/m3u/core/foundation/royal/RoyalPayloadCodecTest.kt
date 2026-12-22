package com.m3u.core.foundation.royal

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

class RoyalPayloadCodecTest {
    @Test
    fun `encode and decode round trip preserves plain text`() {
        val sample = """{"mac_address":"abc123def456","parent_control":"0000","app_type":"tv","version":"5.1"}"""
        val encoded = RoyalPayloadCodec.encodeObfuscated(sample, Random(42))
        val decoded = RoyalPayloadCodec.decodeObfuscated(encoded)
        assertEquals(sample, decoded)
    }

    @Test
    fun `auth query payload encodes expected fields`() {
        val payload = RoyalPayloadCodec.buildAuthQueryPayload(
            androidId = "9774d56d682e549c",
            appType = "tv",
            version = "5.1",
            random = Random(7),
        )
        val decoded = RoyalPayloadCodec.decodeObfuscated(payload)
        val json = Json.parseToJsonElement(decoded) as JsonObject
        assertEquals("9774d56d682e549c", json["mac_address"]?.jsonPrimitive?.content)
        assertEquals("0000", json["parent_control"]?.jsonPrimitive?.content)
        assertEquals("tv", json["app_type"]?.jsonPrimitive?.content)
        assertEquals("5.1", json["version"]?.jsonPrimitive?.content)
    }

    @Test
    fun `auth post body wraps obfuscated device info in data field`() {
        val body = RoyalPayloadCodec.buildAuthPostBodyJson(
            androidId = "9774d56d682e549c",
            appType = "mobile",
            version = "5.1",
            isPaid = false,
            random = Random(11),
        )
        val outer = Json.parseToJsonElement(body) as JsonObject
        val data = outer["data"]?.jsonPrimitive?.content.orEmpty()
        val inner = Json.parseToJsonElement(RoyalPayloadCodec.decodeObfuscated(data)) as JsonObject
        assertEquals("mobile", inner["app_type"]?.jsonPrimitive?.content)
        assertEquals("5.1", inner["version"]?.jsonPrimitive?.content)
        assertTrue(inner["app_device_id"]?.jsonPrimitive?.content?.isNotBlank() == true)
    }

    @Test
    fun `sha512 token produces stable obfuscated output`() {
        val token = RoyalPayloadCodec.sha512Token("seed-123", 1_700_000_000_000L)
        assertTrue(token.length > 64)
        assertTrue(!token.contains('\n'))
    }

    @Test
    fun `decodes real reference endpoints and auth path`() {
        assertEquals(
            "https://api.royalpro.cyou",
            RoyalPayloadCodec.decodeObfuscated("12345aHR0cHM6Ly9hcGkucm95YWxwcm8uY3lvdQ==af"),
        )
        assertEquals(
            "https://royal-api.oefamily372.workers.dev",
            RoyalPayloadCodec.decodeObfuscated("aHxyzAR0cHM6Ly9yb3lhbC1hcGkub2VmYW1pbHkzNzIud29ya2Vycy5kZXY=ce"),
        )
        assertEquals(
            "/auth/?payload=",
            RoyalPayloadCodec.decodeObfuscated("LQWE2F1dGgvP3BheWxvYWQ9bd"),
        )
        assertEquals(
            "https://api.royalpro.cyou/update",
            RoyalPayloadCodec.decodeObfuscated("aHR0cHM6LyASD9hcGkucm95YWxwcm8uY3lvdS91cGRhdGU=kd"),
        )
    }
}
