package com.m3u.extension.host

import android.content.Context
import com.m3u.core.common.M3uLogger
import com.m3u.core.common.NoOpLogger
import com.m3u.extension.api.ExtensionHostContext
import com.m3u.extension.api.ExtensionManifest
import com.m3u.extension.api.ExtensionResult
import com.m3u.extension.runtime.ExtensionRegistry
import com.m3u.extension.runtime.ExtensionSandbox
import com.m3u.extension.runtime.RegisteredExtension
import com.m3u.extension.runtime.SandboxConfig
import kotlinx.coroutines.flow.StateFlow

/**
 * High-level Android host facade coordinating APK discovery, PathClassLoader loading,
 * and sandboxed execution via [ExtensionRegistry].
 */
class AndroidExtensionHost(
    context: Context,
    hostContextFactory: (extensionId: String) -> ExtensionHostContext,
    sandboxConfig: SandboxConfig = SandboxConfig(),
    logger: M3uLogger = NoOpLogger,
) {
    private val discovery = AndroidExtensionDiscovery(context.applicationContext)
    private val loader = PathClassLoaderExtensionLoader()
    private val sandbox = ExtensionSandbox(
        config = sandboxConfig,
        clockMillis = { System.currentTimeMillis() },
        logger = logger,
    )

    val registry: ExtensionRegistry = ExtensionRegistry(
        loader = loader,
        hostContextFactory = hostContextFactory,
        sandbox = sandbox,
    )

    val extensions: StateFlow<List<RegisteredExtension>>
        get() = registry.extensions

    suspend fun refreshAll(): Map<String, ExtensionResult<ExtensionManifest>> {
        val discovered = discovery.discoverInstalled()
        val discoveredIds = discovered.mapTo(mutableSetOf()) { it.extensionId }
        val staleIds = registry.extensions.value
            .map { it.descriptor.extensionId }
            .filter { it !in discoveredIds }
        for (staleId in staleIds) {
            registry.unload(staleId)
        }
        return buildMap {
            for (descriptor in discovered) {
                put(descriptor.extensionId, registry.load(descriptor))
            }
        }
    }

    suspend fun shutdown() {
        registry.shutdownAll()
    }
}
