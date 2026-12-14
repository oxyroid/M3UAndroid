package com.m3u.extension.runtime

import com.m3u.core.common.M3uLogger
import com.m3u.core.common.NoOpLogger
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.extension.api.ExtensionApiVersion
import com.m3u.extension.api.ExtensionCapability
import com.m3u.extension.api.ExtensionErrorCode
import com.m3u.extension.api.ExtensionHostContext
import com.m3u.extension.api.ExtensionHttpClient
import com.m3u.extension.api.ExtensionHttpResponse
import com.m3u.extension.api.ExtensionKeyValueStore
import com.m3u.extension.api.ExtensionManifest
import com.m3u.extension.api.ExtensionPlaylistProvider
import com.m3u.extension.api.ExtensionPlaylistRequest
import com.m3u.extension.api.ExtensionResult
import com.m3u.extension.api.M3uExtension
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionRegistryTest {

    private fun hostContext(): ExtensionHostContext = object : ExtensionHostContext {
        override val hostVersionName: String = "2.0.0"
        override val hostApiVersion: Int = ExtensionApiVersion.CURRENT
        override val logger: M3uLogger = NoOpLogger
        override val httpClient: ExtensionHttpClient = object : ExtensionHttpClient {
            override suspend fun get(url: String, headers: Map<String, String>) =
                ExtensionHttpResponse(200, "")
            override suspend fun post(url: String, body: String, contentType: String, headers: Map<String, String>) =
                ExtensionHttpResponse(200, "")
        }
        override val store: ExtensionKeyValueStore = object : ExtensionKeyValueStore {
            private val data = mutableMapOf<String, String>()
            override suspend fun getString(key: String): String? = data[key]
            override suspend fun putString(key: String, value: String) { data[key] = value }
            override suspend fun remove(key: String) { data.remove(key) }
        }
    }

    @Test
    fun `registry rejects incompatible API version before loading`() = runTest {
        var loaderCalled = false
        val registry = ExtensionRegistry(
            loader = object : ExtensionLoader {
                override suspend fun load(descriptor: ExtensionPackageDescriptor): LoadedExtensionHandle {
                    loaderCalled = true
                    error("should not be called")
                }
            },
            hostContextFactory = { hostContext() },
        )

        val descriptor = ExtensionPackageDescriptor(
            packageName = "com.example.old",
            extensionId = "ext.old",
            entryClassName = "com.example.old.Entry",
            declaredApiVersion = 1,
            apkPath = "/data/app/old.apk",
        )
        val result = registry.load(descriptor)
        assertTrue(result is ExtensionResult.Error && result.code == ExtensionErrorCode.INCOMPATIBLE_API)
        assertTrue(!loaderCalled)
        assertEquals(ExtensionStatus.INCOMPATIBLE, registry.extensions.value.single().status)
    }

    @Test
    fun `registry loads active extension, executes playlist provider, and shuts down cleanly`() = runTest {
        var initialized = false
        var shutDown = false
        var released = false

        val fakeExtension = object : M3uExtension {
            override val manifest = ExtensionManifest(
                id = "ext.demo",
                name = "Demo",
                versionName = "1.0",
                versionCode = 1L,
                capabilities = setOf(ExtensionCapability.PLAYLIST_PROVIDER),
            )

            override suspend fun initialize(hostContext: ExtensionHostContext) {
                initialized = true
            }

            override suspend fun shutdown() {
                shutDown = true
            }

            override val playlistProvider = object : ExtensionPlaylistProvider {
                override suspend fun fetchPlaylists(request: ExtensionPlaylistRequest): List<PlaylistModel> =
                    listOf(PlaylistModel(title = "Ext List", url = "ext://demo/list"))

                override suspend fun fetchChannels(playlistUrl: String): List<ChannelModel> =
                    listOf(ChannelModel(url = "http://host.local/s1", category = "Live", title = "S1", playlistUrl = playlistUrl))
            }
        }

        val registry = ExtensionRegistry(
            loader = object : ExtensionLoader {
                override suspend fun load(descriptor: ExtensionPackageDescriptor) = object : LoadedExtensionHandle {
                    override val extension: M3uExtension = fakeExtension
                    override fun release() { released = true }
                }
            },
            hostContextFactory = { hostContext() },
        )

        val descriptor = ExtensionPackageDescriptor(
            packageName = "com.example.demo",
            extensionId = "ext.demo",
            entryClassName = "com.example.demo.Entry",
            declaredApiVersion = ExtensionApiVersion.CURRENT,
            apkPath = "/data/app/demo.apk",
        )

        val loadRes = registry.load(descriptor)
        assertTrue(loadRes is ExtensionResult.Success)
        assertTrue(initialized)
        assertEquals(1, registry.findByCapability(ExtensionCapability.PLAYLIST_PROVIDER).size)

        val playlists = registry.fetchPlaylists("ext.demo")
        assertTrue(playlists is ExtensionResult.Success && playlists.data.single().title == "Ext List")

        val unsupported = registry.fetchProgrammes("ext.demo", "ext://demo/epg")
        assertTrue(unsupported is ExtensionResult.Error && unsupported.code == ExtensionErrorCode.CAPABILITY_UNSUPPORTED)

        registry.shutdownAll()
        assertTrue(shutDown)
        assertTrue(released)
        assertTrue(registry.extensions.value.isEmpty())
    }
}
