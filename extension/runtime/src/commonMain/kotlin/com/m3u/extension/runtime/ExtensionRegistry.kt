package com.m3u.extension.runtime

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import com.m3u.core.model.ProgrammeModel
import com.m3u.extension.api.ExtensionApiVersion
import com.m3u.extension.api.ExtensionCapability
import com.m3u.extension.api.ExtensionErrorCode
import com.m3u.extension.api.ExtensionHostContext
import com.m3u.extension.api.ExtensionManifest
import com.m3u.extension.api.ExtensionPlaylistRequest
import com.m3u.extension.api.ExtensionResult
import com.m3u.extension.api.M3uExtension
import com.m3u.extension.api.ResolvedMediaStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExtensionPackageDescriptor(
    val packageName: String,
    val extensionId: String,
    val entryClassName: String,
    val declaredApiVersion: Int,
    val apkPath: String,
    val nativeLibraryDir: String? = null,
    val versionName: String = "",
    val versionCode: Long = 0L,
)

interface LoadedExtensionHandle {
    val extension: M3uExtension
    fun release() {}
}

interface ExtensionLoader {
    suspend fun load(descriptor: ExtensionPackageDescriptor): LoadedExtensionHandle
}

enum class ExtensionStatus {
    ACTIVE,
    FAILED,
    INCOMPATIBLE,
}

data class RegisteredExtension(
    val descriptor: ExtensionPackageDescriptor,
    val manifest: ExtensionManifest?,
    val status: ExtensionStatus,
    val errorMessage: String? = null,
)

class ExtensionRegistry(
    private val loader: ExtensionLoader,
    private val hostContextFactory: (extensionId: String) -> ExtensionHostContext,
    private val sandbox: ExtensionSandbox = ExtensionSandbox(),
) {
    private val handles = linkedMapOf<String, LoadedExtensionHandle>()
    private val records = linkedMapOf<String, RegisteredExtension>()
    private val _extensions = MutableStateFlow<List<RegisteredExtension>>(emptyList())
    val extensions: StateFlow<List<RegisteredExtension>> = _extensions.asStateFlow()

    suspend fun load(descriptor: ExtensionPackageDescriptor): ExtensionResult<ExtensionManifest> {
        val id = descriptor.extensionId
        if (!ExtensionApiVersion.isCompatible(descriptor.declaredApiVersion)) {
            val message = "Extension '$id' requires API ${descriptor.declaredApiVersion}, " +
                "host supports ${ExtensionApiVersion.MIN_SUPPORTED}..${ExtensionApiVersion.CURRENT}"
            records[id] = RegisteredExtension(
                descriptor = descriptor,
                manifest = null,
                status = ExtensionStatus.INCOMPATIBLE,
                errorMessage = message,
            )
            publish()
            return ExtensionResult.Error(ExtensionErrorCode.INCOMPATIBLE_API, message)
        }

        unload(id)

        val loadResult = sandbox.execute(id) {
            val handle = loader.load(descriptor)
            val manifest = handle.extension.manifest
            if (!ExtensionApiVersion.isCompatible(manifest.apiVersion)) {
                handle.release()
                throw IllegalStateException(
                    "Manifest API version ${manifest.apiVersion} is incompatible with host",
                )
            }
            handle.extension.initialize(hostContextFactory(id))
            handle
        }

        return when (loadResult) {
            is ExtensionResult.Success -> {
                val handle = loadResult.data
                handles[id] = handle
                records[id] = RegisteredExtension(
                    descriptor = descriptor,
                    manifest = handle.extension.manifest,
                    status = ExtensionStatus.ACTIVE,
                )
                publish()
                ExtensionResult.Success(handle.extension.manifest)
            }

            is ExtensionResult.Error -> {
                val mappedCode = if (loadResult.cause is IllegalStateException &&
                    loadResult.message.contains("incompatible", ignoreCase = true)
                ) {
                    ExtensionErrorCode.INCOMPATIBLE_API
                } else {
                    ExtensionErrorCode.LOAD_FAILED
                }
                records[id] = RegisteredExtension(
                    descriptor = descriptor,
                    manifest = null,
                    status = if (mappedCode == ExtensionErrorCode.INCOMPATIBLE_API) {
                        ExtensionStatus.INCOMPATIBLE
                    } else {
                        ExtensionStatus.FAILED
                    },
                    errorMessage = loadResult.message,
                )
                publish()
                ExtensionResult.Error(mappedCode, loadResult.message, loadResult.cause)
            }
        }
    }

    suspend fun unload(extensionId: String) {
        val existing = handles.remove(extensionId)
        if (existing != null) {
            sandbox.execute(extensionId) { existing.extension.shutdown() }
            existing.release()
        }
        records.remove(extensionId)
        publish()
    }

    suspend fun shutdownAll() {
        val ids = handles.keys.toList()
        for (id in ids) {
            unload(id)
        }
    }

    fun findByCapability(capability: ExtensionCapability): List<RegisteredExtension> =
        records.values.filter { record ->
            record.status == ExtensionStatus.ACTIVE &&
                record.manifest?.capabilities?.contains(capability) == true
        }

    suspend fun fetchPlaylists(
        extensionId: String,
        request: ExtensionPlaylistRequest = ExtensionPlaylistRequest(),
    ): ExtensionResult<List<PlaylistModel>> = withExtension(extensionId) { ext ->
        val provider = ext.playlistProvider
            ?: return@withExtension ExtensionResult.Error(
                code = ExtensionErrorCode.CAPABILITY_UNSUPPORTED,
                message = "Extension '$extensionId' does not expose a playlistProvider",
            )
        sandbox.execute(extensionId) { provider.fetchPlaylists(request) }
    }

    suspend fun fetchChannels(
        extensionId: String,
        playlistUrl: String,
    ): ExtensionResult<List<ChannelModel>> = withExtension(extensionId) { ext ->
        val provider = ext.playlistProvider
            ?: return@withExtension ExtensionResult.Error(
                code = ExtensionErrorCode.CAPABILITY_UNSUPPORTED,
                message = "Extension '$extensionId' does not expose a playlistProvider",
            )
        sandbox.execute(extensionId) { provider.fetchChannels(playlistUrl) }
    }

    suspend fun fetchProgrammes(
        extensionId: String,
        epgUrl: String,
        channelIds: Set<String> = emptySet(),
    ): ExtensionResult<List<ProgrammeModel>> = withExtension(extensionId) { ext ->
        val provider = ext.epgProvider
            ?: return@withExtension ExtensionResult.Error(
                code = ExtensionErrorCode.CAPABILITY_UNSUPPORTED,
                message = "Extension '$extensionId' does not expose an epgProvider",
            )
        sandbox.execute(extensionId) { provider.fetchProgrammes(epgUrl, channelIds) }
    }

    suspend fun resolveStream(
        extensionId: String,
        channel: ChannelModel,
    ): ExtensionResult<ResolvedMediaStream?> = withExtension(extensionId) { ext ->
        val resolver = ext.mediaResolver
            ?: return@withExtension ExtensionResult.Error(
                code = ExtensionErrorCode.CAPABILITY_UNSUPPORTED,
                message = "Extension '$extensionId' does not expose a mediaResolver",
            )
        sandbox.execute(extensionId) { resolver.resolveStream(channel) }
    }

    private suspend fun <T> withExtension(
        extensionId: String,
        action: suspend (M3uExtension) -> ExtensionResult<T>,
    ): ExtensionResult<T> {
        val handle = handles[extensionId]
            ?: return ExtensionResult.Error(
                code = ExtensionErrorCode.NOT_FOUND,
                message = "Extension '$extensionId' is not loaded",
            )
        return action(handle.extension)
    }

    private fun publish() {
        _extensions.value = records.values.toList()
    }
}
