package com.m3u.extension.host

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.m3u.extension.runtime.ExtensionPackageDescriptor

/**
 * Discovers installed third-party extension APKs declaring M3U extension meta-data in their manifest.
 */
class AndroidExtensionDiscovery(
    private val context: Context,
) {
    fun discoverInstalled(): List<ExtensionPackageDescriptor> {
        val pm = context.packageManager
        val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(
                PackageManager.PackageInfoFlags.of(PackageManager.GET_META_DATA.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(PackageManager.GET_META_DATA)
        }

        return packages.mapNotNull { pkgInfo ->
            val appInfo = pkgInfo.applicationInfo ?: return@mapNotNull null
            val metaData = appInfo.metaData ?: return@mapNotNull null
            val entryClass = metaData.getString(META_ENTRY_CLASS)?.trim().orEmpty()
            if (entryClass.isEmpty()) return@mapNotNull null

            val extensionId = metaData.getString(META_EXTENSION_ID)?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: pkgInfo.packageName
            val apiVersion = metaData.getInt(META_API_VERSION, 0)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }

            ExtensionPackageDescriptor(
                packageName = pkgInfo.packageName,
                extensionId = extensionId,
                entryClassName = entryClass,
                declaredApiVersion = apiVersion,
                apkPath = appInfo.sourceDir,
                nativeLibraryDir = appInfo.nativeLibraryDir,
                versionName = pkgInfo.versionName.orEmpty(),
                versionCode = versionCode,
            )
        }
    }

    companion object {
        const val ACTION_EXTENSION = "com.m3u.extension.ACTION_EXTENSION"
        const val META_EXTENSION_ID = "com.m3u.extension.ID"
        const val META_ENTRY_CLASS = "com.m3u.extension.ENTRY_CLASS"
        const val META_API_VERSION = "com.m3u.extension.API_VERSION"
    }
}
