package com.m3u.extension.api

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionApiTest {

    @Test
    fun `ExtensionApiVersion validates compatibility bounds`() {
        assertTrue(ExtensionApiVersion.isCompatible(ExtensionApiVersion.CURRENT))
        assertFalse(ExtensionApiVersion.isCompatible(1))
        assertFalse(ExtensionApiVersion.isCompatible(ExtensionApiVersion.CURRENT + 1))
    }

    @Test
    fun `ExtensionManifest serializes and deserializes cleanly`() {
        val manifest = ExtensionManifest(
            id = "com.example.demo",
            name = "Demo Extension",
            versionName = "1.0.0",
            versionCode = 100L,
            capabilities = setOf(
                ExtensionCapability.PLAYLIST_PROVIDER,
                ExtensionCapability.MEDIA_RESOLVER,
            ),
            entryClassName = "com.example.demo.DemoExtension",
        )
        val encoded = Json.encodeToString(manifest)
        val decoded = Json.decodeFromString<ExtensionManifest>(encoded)
        assertEquals(manifest, decoded)
    }
}
