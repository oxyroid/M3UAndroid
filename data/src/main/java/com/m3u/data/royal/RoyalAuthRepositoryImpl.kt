package com.m3u.data.royal

import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_APP_VERSION
import com.m3u.core.foundation.royal.ROYAL_AUTH_PATH_PREFIX
import com.m3u.core.foundation.royal.ROYAL_FALLBACK_API_URL
import com.m3u.core.foundation.royal.ROYAL_PRIMARY_API_URL
import com.m3u.core.foundation.royal.RoyalAuthResponse
import com.m3u.core.foundation.royal.RoyalJsonParser
import com.m3u.core.foundation.royal.RoyalPayloadCodec
import com.m3u.data.api.OkhttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber

@Singleton
internal class RoyalAuthRepositoryImpl @Inject constructor(
    @OkhttpClient(true) okHttpClient: OkHttpClient,
    private val preferencesStore: RoyalPreferencesStore,
    private val headerProvider: RoyalAuthHeaderProvider,
) : RoyalAuthRepository {
    private val timber = Timber.tag("RoyalAuthRepository")
    private val client: OkHttpClient = okHttpClient.newBuilder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val endpoints = listOf(
        ROYAL_PRIMARY_API_URL,
        ROYAL_FALLBACK_API_URL,
    )

    override suspend fun authenticate(
        onAttemptProgress: (attempt: Int, maxAttempts: Int) -> Unit,
    ): RoyalAuthOutcome = withContext(Dispatchers.IO) {
        val identity = preferencesStore.ensureDeviceIdentity()
        val languageCode = preferencesStore.getLanguageCode()
        var lastError = "Unable to connect to Royal Pro server."

        for (attemptIndex in 0 until MAX_ATTEMPTS) {
            onAttemptProgress(attemptIndex + 1, MAX_ATTEMPTS)
            val baseUrl = endpoints[attemptIndex % endpoints.size].trimEnd('/')
            try {
                val queryPayload = RoyalPayloadCodec.buildAuthQueryPayload(
                    androidId = identity.androidId,
                    appType = identity.formFactor.apiAppType,
                    version = ROYAL_APP_VERSION,
                )
                val encodedPayload = URLEncoder.encode(queryPayload, StandardCharsets.UTF_8.name())
                val encodedLang = URLEncoder.encode(languageCode, StandardCharsets.UTF_8.name())
                val url = "$baseUrl$ROYAL_AUTH_PATH_PREFIX$encodedPayload&lang=$encodedLang"
                val postBodyJson = RoyalPayloadCodec.buildAuthPostBodyJson(
                    androidId = identity.androidId,
                    appType = identity.formFactor.apiAppType,
                    version = ROYAL_APP_VERSION,
                    isPaid = false,
                )
                val headers = headerProvider.createHeaders(
                    RoyalAuthHeaderContext(
                        androidId = identity.androidId,
                        appType = identity.formFactor.apiAppType,
                        version = ROYAL_APP_VERSION,
                        timestampMillis = System.currentTimeMillis(),
                    ),
                )
                val requestBuilder = Request.Builder()
                    .url(url)
                    .post(postBodyJson.toRequestBody(JSON_MEDIA_TYPE))
                headers.forEach { (name, value) ->
                    requestBuilder.header(name, value)
                }

                client.newCall(requestBuilder.build()).execute().use { response ->
                    // ApiModule interceptor converts exceptions into synthetic HTTP 999 responses.
                    if (!response.isSuccessful) {
                        lastError = "HTTP ${response.code}: ${response.message}"
                        timber.w("Auth attempt %d failed against %s: %s", attemptIndex + 1, baseUrl, lastError)
                    } else {
                        val rawBody = response.body.string()
                        if (rawBody.isBlank()) {
                            lastError = "Empty auth response."
                        } else {
                            val parsed = RoyalJsonParser.parseAuthResponse(rawBody)
                            if (!parsed.banned) {
                                preferencesStore.syncFromAuthResponse(parsed)
                            }
                            return@withContext RoyalAuthOutcome.Authenticated(
                                response = parsed,
                                fromCache = false,
                            )
                        }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                lastError = exception.message ?: exception::class.java.simpleName
                timber.w(exception, "Auth attempt %d threw against %s", attemptIndex + 1, baseUrl)
            }
        }

        val cached = preferencesStore.readCachedAppInfo()
        if (cached != null) {
            RoyalAuthOutcome.Authenticated(
                response = RoyalAuthResponse(
                    banned = false,
                    appInfo = cached,
                    notice = preferencesStore.readServerNotice(),
                ),
                fromCache = true,
            )
        } else {
            RoyalAuthOutcome.Failed(lastError)
        }
    }

    override fun getCachedAppInfo(): AppInfoModel? = preferencesStore.readCachedAppInfo()

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val CONNECT_TIMEOUT_SECONDS = 10L
        const val READ_TIMEOUT_SECONDS = 15L
        const val CALL_TIMEOUT_SECONDS = 20L
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
