package com.m3u.extension.host

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.m3u.core.common.M3uLogger
import com.m3u.extension.api.ExtensionApiVersion
import com.m3u.extension.api.ExtensionHostContext
import com.m3u.extension.api.ExtensionHttpClient
import com.m3u.extension.api.ExtensionHttpResponse
import com.m3u.extension.api.ExtensionKeyValueStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ExtensionHostModule {

    @Provides
    @Singleton
    fun provideAndroidExtensionHost(
        @ApplicationContext context: Context,
    ): AndroidExtensionHost {
        val logger = AndroidLogcatLogger()
        val httpClient = UrlConnectionExtensionHttpClient()
        val hostVersionName = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        }.getOrDefault("")

        return AndroidExtensionHost(
            context = context,
            hostContextFactory = { extensionId ->
                val prefs = context.getSharedPreferences(
                    "m3u_ext_${extensionId.replace(Regex("[^A-Za-z0-9._-]"), "_")}",
                    Context.MODE_PRIVATE,
                )
                DefaultExtensionHostContext(
                    hostVersionName = hostVersionName,
                    hostApiVersion = ExtensionApiVersion.CURRENT,
                    logger = logger,
                    httpClient = httpClient,
                    store = SharedPrefsKeyValueStore(prefs),
                )
            },
            logger = logger,
        )
    }
}

private class DefaultExtensionHostContext(
    override val hostVersionName: String,
    override val hostApiVersion: Int,
    override val logger: M3uLogger,
    override val httpClient: ExtensionHttpClient,
    override val store: ExtensionKeyValueStore,
) : ExtensionHostContext

private class AndroidLogcatLogger : M3uLogger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        Log.w(tag, message, throwable)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }
}

private class SharedPrefsKeyValueStore(
    private val prefs: SharedPreferences,
) : ExtensionKeyValueStore {
    override suspend fun getString(key: String): String? =
        withContext(Dispatchers.IO) { prefs.getString(key, null) }

    override suspend fun putString(key: String, value: String) {
        withContext(Dispatchers.IO) { prefs.edit().putString(key, value).apply() }
    }

    override suspend fun remove(key: String) {
        withContext(Dispatchers.IO) { prefs.edit().remove(key).apply() }
    }
}

private class UrlConnectionExtensionHttpClient : ExtensionHttpClient {
    override suspend fun get(
        url: String,
        headers: Map<String, String>,
    ): ExtensionHttpResponse = execute("GET", url, null, null, headers)

    override suspend fun post(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String>,
    ): ExtensionHttpResponse = execute("POST", url, body, contentType, headers)

    private suspend fun execute(
        method: String,
        url: String,
        body: String?,
        contentType: String?,
        headers: Map<String, String>,
    ): ExtensionHttpResponse = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 15_000
            for ((k, v) in headers) {
                setRequestProperty(k, v)
            }
            if (body != null) {
                doOutput = true
                if (contentType != null) {
                    setRequestProperty("Content-Type", contentType)
                }
                outputStream.bufferedWriter().use { it.write(body) }
            }
        }
        try {
            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val responseHeaders = connection.headerFields
                .filterKeys { it != null }
                .mapValues { (_, values) -> values.joinToString(", ") }
            ExtensionHttpResponse(
                statusCode = statusCode,
                body = responseBody,
                headers = responseHeaders,
            )
        } finally {
            connection.disconnect()
        }
    }
}
