package com.m3u.extension.api

import com.m3u.core.common.M3uLogger
import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import kotlinx.serialization.Serializable

object ExtensionApiVersion {
    const val CURRENT: Int = 2
    const val MIN_SUPPORTED: Int = 2

    fun isCompatible(extensionApiVersion: Int): Boolean =
        extensionApiVersion in MIN_SUPPORTED..CURRENT
}

@Serializable
enum class ExtensionCapability {
    PLAYLIST_PROVIDER,
    EPG_PROVIDER,
    MEDIA_RESOLVER,
    SEARCH_PROVIDER,
}

@Serializable
data class ExtensionManifest(
    val id: String,
    val name: String,
    val versionName: String,
    val versionCode: Long,
    val apiVersion: Int = ExtensionApiVersion.CURRENT,
    val author: String = "",
    val description: String = "",
    val capabilities: Set<ExtensionCapability> = emptySet(),
    val entryClassName: String = "",
)

@Serializable
enum class ExtensionErrorCode {
    TIMEOUT,
    CIRCUIT_OPEN,
    INCOMPATIBLE_API,
    LOAD_FAILED,
    EXECUTION_ERROR,
    CAPABILITY_UNSUPPORTED,
    NOT_FOUND,
}

sealed interface ExtensionResult<out T> {
    data class Success<T>(val data: T) : ExtensionResult<T>

    data class Error(
        val code: ExtensionErrorCode,
        val message: String,
        val cause: Throwable? = null,
    ) : ExtensionResult<Nothing>
}

@Serializable
data class ExtensionPlaylistRequest(
    val query: String = "",
    val options: Map<String, String> = emptyMap(),
)

@Serializable
data class ResolvedMediaStream(
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val drmScheme: String? = null,
    val drmLicenseUrl: String? = null,
    val mimeType: String? = null,
)

@Serializable
data class ExtensionHttpResponse(
    val statusCode: Int,
    val body: String,
    val headers: Map<String, String> = emptyMap(),
)

interface ExtensionHttpClient {
    suspend fun get(
        url: String,
        headers: Map<String, String> = emptyMap(),
    ): ExtensionHttpResponse

    suspend fun post(
        url: String,
        body: String,
        contentType: String = "application/json",
        headers: Map<String, String> = emptyMap(),
    ): ExtensionHttpResponse
}

interface ExtensionKeyValueStore {
    suspend fun getString(key: String): String?
    suspend fun putString(key: String, value: String)
    suspend fun remove(key: String)
}

interface ExtensionHostContext {
    val hostVersionName: String
    val hostApiVersion: Int
    val logger: M3uLogger
    val httpClient: ExtensionHttpClient
    val store: ExtensionKeyValueStore
}

interface ExtensionPlaylistProvider {
    suspend fun fetchPlaylists(request: ExtensionPlaylistRequest = ExtensionPlaylistRequest()): List<PlaylistModel>
    suspend fun fetchChannels(playlistUrl: String): List<ChannelModel>
}

interface ExtensionEpgProvider {
    suspend fun fetchProgrammes(epgUrl: String, channelIds: Set<String> = emptySet()): List<ProgrammeModel>
}

interface ExtensionMediaResolver {
    suspend fun resolveStream(channel: ChannelModel): ResolvedMediaStream?
}

/**
 * Entry-point contract implemented by an external extension APK and instantiated
 * by the host via in-process PathClassLoader using a public no-arg constructor.
 */
interface M3uExtension {
    val manifest: ExtensionManifest

    suspend fun initialize(hostContext: ExtensionHostContext) {}

    suspend fun shutdown() {}

    val playlistProvider: ExtensionPlaylistProvider?
        get() = null

    val epgProvider: ExtensionEpgProvider?
        get() = null

    val mediaResolver: ExtensionMediaResolver?
        get() = null
}
