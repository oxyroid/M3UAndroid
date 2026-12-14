package com.m3u.business.extension

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.extension.host.AndroidExtensionHost
import com.m3u.extension.runtime.ExtensionStatus
import com.m3u.extension.runtime.RegisteredExtension
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class App(
    val name: String,
    val icon: Drawable,
    val packageName: String,
    val mainClassName: String,
    val version: String,
    val description: String,
)

@HiltViewModel
class ExtensionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val extensionHost: AndroidExtensionHost,
) : ViewModel() {

    init {
        refreshExtensions()
    }

    val applications: StateFlow<List<App>> = extensionHost.extensions
        .map { registered ->
            registered.mapNotNull { it.toAppOrNull(context) }
        }
        .stateIn(
            scope = viewModelScope,
            initialValue = emptyList(),
            started = SharingStarted.WhileSubscribed(5_000L),
        )

    fun refreshExtensions() {
        viewModelScope.launch {
            extensionHost.refreshAll()
        }
    }

    fun runExtension(app: App) {
        viewModelScope.launch {
            val target = extensionHost.extensions.value
                .firstOrNull { it.descriptor.packageName == app.packageName }
                ?: return@launch
            if (target.status != ExtensionStatus.ACTIVE) {
                extensionHost.registry.load(target.descriptor)
            } else {
                extensionHost.registry.fetchPlaylists(target.descriptor.extensionId)
            }
        }
    }
}

private fun RegisteredExtension.toAppOrNull(context: Context): App? {
    val pm = context.packageManager
    val appInfo = runCatching { pm.getApplicationInfo(descriptor.packageName, 0) }.getOrNull()
        ?: return null
    val icon = runCatching { pm.getApplicationIcon(appInfo) }.getOrNull() ?: return null
    val label = manifest?.name?.takeIf { it.isNotBlank() }
        ?: pm.getApplicationLabel(appInfo).toString()
    val version = manifest?.versionName?.takeIf { it.isNotBlank() }
        ?: descriptor.versionName
    val description = when (status) {
        ExtensionStatus.ACTIVE -> manifest?.description.orEmpty()
        ExtensionStatus.INCOMPATIBLE -> errorMessage ?: "Incompatible extension API version"
        ExtensionStatus.FAILED -> errorMessage ?: "Failed to load extension"
    }
    return App(
        name = label,
        icon = icon,
        packageName = descriptor.packageName,
        mainClassName = descriptor.entryClassName,
        version = version,
        description = description,
    )
}
