package com.m3u.extension.host

import com.m3u.extension.api.M3uExtension
import com.m3u.extension.runtime.ExtensionLoader
import com.m3u.extension.runtime.ExtensionPackageDescriptor
import com.m3u.extension.runtime.LoadedExtensionHandle
import dalvik.system.PathClassLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads installed extension APKs in-process using [PathClassLoader], delegating shared
 * `:extension:api` and `:core:model` contracts to [parentClassLoader].
 */
class PathClassLoaderExtensionLoader(
    private val parentClassLoader: ClassLoader = M3uExtension::class.java.classLoader
        ?: ClassLoader.getSystemClassLoader(),
) : ExtensionLoader {

    override suspend fun load(descriptor: ExtensionPackageDescriptor): LoadedExtensionHandle =
        withContext(Dispatchers.IO) {
            require(descriptor.apkPath.isNotBlank()) {
                "Extension '${descriptor.extensionId}' has an empty apkPath"
            }
            val classLoader = PathClassLoader(
                descriptor.apkPath,
                descriptor.nativeLibraryDir,
                parentClassLoader,
            )
            val loadedClass = classLoader.loadClass(descriptor.entryClassName)
            val instance = loadedClass.getDeclaredConstructor().newInstance()
            val extension = instance as? M3uExtension
                ?: error(
                    "Entry class '${descriptor.entryClassName}' does not implement ${M3uExtension::class.qualifiedName}",
                )

            object : LoadedExtensionHandle {
                override val extension: M3uExtension = extension
            }
        }
}
