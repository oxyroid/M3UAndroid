package com.m3u.data.royal

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_DEFAULT_SPORT_URL
import com.m3u.core.foundation.royal.ROYAL_DEFAULT_SUBTITLE_URL
import com.m3u.core.foundation.royal.RoyalAuthResponse
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.RoyalDeviceIdentity
import com.m3u.core.foundation.royal.RoyalExternalPlayerOption
import com.m3u.core.foundation.royal.RoyalIdentityGenerator
import com.m3u.core.foundation.royal.RoyalJsonParser
import com.m3u.core.foundation.royal.RoyalResumePoint
import com.m3u.core.foundation.royal.RoyalServerNotice
import com.m3u.core.foundation.royal.RoyalSettingsState
import com.m3u.core.foundation.royal.RoyalStreamFormat
import com.m3u.core.foundation.royal.StalkerPortalConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class RoyalPreferencesStore @Inject constructor(
    @ApplicationContext context: Context,
    private val deviceDetector: RoyalDeviceDetector,
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _identityFlow = MutableStateFlow(resolveOrCreateDeviceIdentity())
    val identityFlow: StateFlow<RoyalDeviceIdentity> = _identityFlow.asStateFlow()

    private val _settingsFlow = MutableStateFlow(readSettingsState())
    val settingsFlow: StateFlow<RoyalSettingsState> = _settingsFlow.asStateFlow()

    fun ensureDeviceIdentity(): RoyalDeviceIdentity =
        resolveOrCreateDeviceIdentity().also { identity ->
            _identityFlow.value = identity
        }

    private fun resolveOrCreateDeviceIdentity(): RoyalDeviceIdentity {
        val rawAndroidId = deviceDetector.readAndroidId()
        val seed = rawAndroidId.ifBlank { getOrCreateFallbackSeed() }

        val storedMac = prefs.getString(KEY_MAC_ADDRESS, null)?.trim().orEmpty()
        val macAddress = storedMac.ifBlank {
            RoyalIdentityGenerator.deriveMacAddress(seed).also { derived ->
                prefs.edit { putString(KEY_MAC_ADDRESS, derived) }
            }
        }

        val storedKey = prefs.getString(KEY_DEVICE_KEY, null)?.trim().orEmpty()
        val deviceKey = storedKey.ifBlank {
            RoyalIdentityGenerator.deriveDeviceKey(seed).also { derived ->
                prefs.edit { putString(KEY_DEVICE_KEY, derived) }
            }
        }

        val formFactor = deviceDetector.detectFormFactor()
        val densityLabel = deviceDetector.readDensityLabel()
        val storedLang = prefs.getString(KEY_LANGUAGE_CODE, null)?.trim().orEmpty()
        val storedSubtitleUrl = prefs.getString(KEY_SUBTITLE_URL, null)?.trim().orEmpty()

        prefs.edit {
            putString(KEY_DEVICE_TYPE, formFactor.apiAppType)
            putString(KEY_DEVICE_FORM_FACTOR, formFactor.storageValue)
            if (storedLang.isEmpty()) {
                putString(KEY_LANGUAGE_CODE, Locale.getDefault().language.ifBlank { "en" })
            }
            if (storedSubtitleUrl.isEmpty()) {
                putString(KEY_SUBTITLE_URL, ROYAL_DEFAULT_SUBTITLE_URL)
            }
        }

        return RoyalDeviceIdentity(
            androidId = seed,
            macAddress = macAddress,
            deviceKey = deviceKey,
            formFactor = formFactor,
            densityLabel = densityLabel,
        )
    }

    fun getLanguageCode(): String =
        prefs.getString(KEY_LANGUAGE_CODE, null)?.takeIf(String::isNotBlank)
            ?: Locale.getDefault().language.ifBlank { "en" }

    fun getSelectedPlaylistIndex(): Int =
        prefs.getInt(KEY_SELECTED_PLAYLIST_INDEX, 0).coerceAtLeast(0)

    fun setSelectedPlaylistIndex(index: Int) {
        prefs.edit { putInt(KEY_SELECTED_PLAYLIST_INDEX, index.coerceAtLeast(0)) }
    }

    fun getSubtitleUrl(): String =
        prefs.getString(KEY_SUBTITLE_URL, null)?.takeIf(String::isNotBlank)
            ?: ROYAL_DEFAULT_SUBTITLE_URL

    fun syncFromAuthResponse(response: RoyalAuthResponse): RoyalDeviceIdentity {
        val currentIdentity = _identityFlow.value
        val syncedMac = response.appInfo.macAddress.trim().ifBlank { currentIdentity.macAddress }
        val syncedKey = response.appInfo.deviceKey.trim().ifBlank { currentIdentity.deviceKey }
        val syncedSubtitleUrl =
            response.appInfo.subtitleUrl.trim().ifBlank { ROYAL_DEFAULT_SUBTITLE_URL }
        val syncedAppInfo = response.appInfo.copy(
            macAddress = syncedMac,
            deviceKey = syncedKey,
            subtitleUrl = syncedSubtitleUrl,
        )
        val encodedAppInfo = RoyalJsonParser.encodeAppInfo(syncedAppInfo)

        prefs.edit {
            putString(KEY_MAC_ADDRESS, syncedMac)
            putString(KEY_DEVICE_KEY, syncedKey)
            putString(KEY_SUBTITLE_URL, syncedSubtitleUrl)
            putBoolean(KEY_FIRST_LAUNCH, false)
            putBoolean(KEY_MSG_ACTIVE, response.notice.msgActive)
            putString(KEY_MSG_TITLE, response.notice.msgTitle)
            putString(KEY_MSG_BODY, response.notice.msgBody)
            putBoolean(KEY_TG_ACTIVE, response.notice.tgActive)
            putString(KEY_TG_URL, response.notice.tgUrl)
            putString(KEY_APP_INFO_JSON, encodedAppInfo)
        }

        val updatedIdentity = currentIdentity.copy(
            macAddress = syncedMac,
            deviceKey = syncedKey,
        )
        _identityFlow.value = updatedIdentity
        return updatedIdentity
    }

    fun readCachedAppInfo(): AppInfoModel? =
        RoyalJsonParser.decodeAppInfoOrNull(prefs.getString(KEY_APP_INFO_JSON, null))

    fun readServerNotice(): RoyalServerNotice = RoyalServerNotice(
        msgActive = prefs.getBoolean(KEY_MSG_ACTIVE, false),
        msgTitle = prefs.getString(KEY_MSG_TITLE, "").orEmpty(),
        msgBody = prefs.getString(KEY_MSG_BODY, "").orEmpty(),
        tgActive = prefs.getBoolean(KEY_TG_ACTIVE, false),
        tgUrl = prefs.getString(KEY_TG_URL, "").orEmpty(),
    )

    fun saveStalkerPortal(config: StalkerPortalConfig) {
        prefs.edit {
            putString(KEY_STALKER_PORTAL_NAME, config.portalName)
            putString(KEY_STALKER_PORTAL_URL, config.portalUrl)
            putString(KEY_STALKER_MAC, config.macAddress)
            putLong(KEY_STALKER_UPDATED_AT, config.updatedAtEpochMillis)
        }
    }

    fun clearStalkerPortal() {
        prefs.edit {
            remove(KEY_STALKER_PORTAL_NAME)
            remove(KEY_STALKER_PORTAL_URL)
            remove(KEY_STALKER_MAC)
            remove(KEY_STALKER_UPDATED_AT)
        }
    }

    fun readStalkerPortal(): StalkerPortalConfig? {
        val url = prefs.getString(KEY_STALKER_PORTAL_URL, null)?.trim().orEmpty()
        if (url.isEmpty()) return null
        val mac = prefs.getString(KEY_STALKER_MAC, null)?.trim().orEmpty()
        val name = prefs.getString(KEY_STALKER_PORTAL_NAME, null)?.trim().orEmpty()
            .ifEmpty { "Stalker Portal" }
        val updatedAt = prefs.getLong(KEY_STALKER_UPDATED_AT, 0L)
        return StalkerPortalConfig(
            portalName = name,
            portalUrl = url,
            macAddress = mac,
            updatedAtEpochMillis = updatedAt,
        )
    }

    fun updateActiveSourceMeta(
        serverUrl: String,
        isM3u: Boolean,
        sourceId: String,
    ) {
        prefs.edit {
            putString(KEY_SERVER_URL, serverUrl)
            putBoolean(KEY_IS_M3U, isM3u)
            putString(KEY_USER_ID, sourceId)
        }
    }

    fun getActiveSourceId(): String = prefs.getString(KEY_USER_ID, "").orEmpty()

    fun markPlaylistSynced(epochSeconds: Long = System.currentTimeMillis() / 1_000L) {
        prefs.edit { putLong(KEY_LAST_PLAYLIST_DATE, epochSeconds) }
    }

    fun isPlaylistCacheFresh(
        maxAgeSeconds: Long = DEFAULT_PLAYLIST_CACHE_TTL_SECONDS,
        nowSeconds: Long = System.currentTimeMillis() / 1_000L,
    ): Boolean {
        val lastSynced = prefs.getLong(KEY_LAST_PLAYLIST_DATE, 0L)
        if (lastSynced <= 0L) return false
        return (nowSeconds - lastSynced) in 0L..maxAgeSeconds
    }

    fun getStoredFormFactor(): RoyalDeviceFormFactor =
        RoyalDeviceFormFactor.fromStorageValue(prefs.getString(KEY_DEVICE_FORM_FACTOR, null))
            ?: deviceDetector.detectFormFactor()

    fun readSettingsState(): RoyalSettingsState = RoyalSettingsState(
        parentControlEnabled = prefs.getBoolean(KEY_PARENT_CONTROL_ENABLED, false),
        parentControlPin = prefs.getString(KEY_PARENT_CONTROL_PIN, null)?.ifBlank { "0000" } ?: "0000",
        languageCode = getLanguageCode(),
        streamFormat = RoyalStreamFormat.fromStorageValue(prefs.getString(KEY_STREAM_FORMAT, null)),
        externalPlayer = RoyalExternalPlayerOption.fromStorageValue(prefs.getString(KEY_EXTERNAL_PLAYER, null)),
        autoRefreshPlaylist = prefs.getBoolean(KEY_AUTO_REFRESH_PLAYLIST, true),
        use24HourTime = prefs.getBoolean(KEY_TIME_FORMAT_24H, true),
        subtitleTextSizeSp = prefs.getInt(KEY_SUBTITLE_TEXT_SIZE, 18).coerceIn(12, 34),
        subtitleTextColorHex = prefs.getString(KEY_SUBTITLE_TEXT_COLOR, null)?.ifBlank { "#ffffff" } ?: "#ffffff",
        subtitleBackgroundColorHex = prefs.getString(KEY_SUBTITLE_BG_COLOR, null)?.ifBlank { "#80000000" }
            ?: "#80000000",
        deviceFormFactor = getStoredFormFactor(),
        sportUrl = prefs.getString(KEY_SPORT_URL, null)?.ifBlank { ROYAL_DEFAULT_SPORT_URL }
            ?: ROYAL_DEFAULT_SPORT_URL,
    )

    fun updateSettings(transform: (RoyalSettingsState) -> RoyalSettingsState): RoyalSettingsState {
        val updated = transform(_settingsFlow.value)
        prefs.edit {
            putBoolean(KEY_PARENT_CONTROL_ENABLED, updated.parentControlEnabled)
            putString(KEY_PARENT_CONTROL_PIN, updated.parentControlPin.ifBlank { "0000" })
            putString(KEY_LANGUAGE_CODE, updated.languageCode)
            putString(KEY_STREAM_FORMAT, updated.streamFormat.storageValue)
            putString(KEY_EXTERNAL_PLAYER, updated.externalPlayer.storageValue)
            putBoolean(KEY_AUTO_REFRESH_PLAYLIST, updated.autoRefreshPlaylist)
            putBoolean(KEY_TIME_FORMAT_24H, updated.use24HourTime)
            putInt(KEY_SUBTITLE_TEXT_SIZE, updated.subtitleTextSizeSp.coerceIn(12, 34))
            putString(KEY_SUBTITLE_TEXT_COLOR, updated.subtitleTextColorHex)
            putString(KEY_SUBTITLE_BG_COLOR, updated.subtitleBackgroundColorHex)
            putString(KEY_DEVICE_FORM_FACTOR, updated.deviceFormFactor.storageValue)
            putString(KEY_SPORT_URL, updated.sportUrl.ifBlank { ROYAL_DEFAULT_SPORT_URL })
        }
        _settingsFlow.value = updated
        return updated
    }

    fun saveResumePoint(point: RoyalResumePoint) {
        if (point.mediaKey.isBlank()) return
        val key = "$KEY_RESUME_PREFIX${point.mediaKey.hashCode()}"
        prefs.edit {
            putString(key, "${point.positionMs}|${point.seasonPos}|${point.episodePos}")
        }
    }

    fun readResumePoint(mediaKey: String): RoyalResumePoint? {
        if (mediaKey.isBlank()) return null
        val raw = prefs.getString("$KEY_RESUME_PREFIX${mediaKey.hashCode()}", null) ?: return null
        val parts = raw.split('|')
        val position = parts.getOrNull(0)?.toLongOrNull() ?: return null
        if (position <= 0L) return null
        return RoyalResumePoint(
            mediaKey = mediaKey,
            positionMs = position,
            seasonPos = parts.getOrNull(1)?.toIntOrNull() ?: 0,
            episodePos = parts.getOrNull(2)?.toIntOrNull() ?: 0,
        )
    }

    fun clearAllResumePoints() {
        val resumeKeys = prefs.all.keys.filter { it.startsWith(KEY_RESUME_PREFIX) }
        if (resumeKeys.isEmpty()) return
        prefs.edit {
            resumeKeys.forEach(::remove)
        }
    }

    private fun getOrCreateFallbackSeed(): String {
        val existing = prefs.getString(KEY_FALLBACK_DEVICE_SEED, null)?.trim().orEmpty()
        if (existing.isNotEmpty()) return existing
        return UUID.randomUUID().toString().also { generated ->
            prefs.edit { putString(KEY_FALLBACK_DEVICE_SEED, generated) }
        }
    }

    companion object {
        const val PREFS_NAME = "royal_prefs"
        const val KEY_MAC_ADDRESS = "mac_address"
        const val KEY_DEVICE_KEY = "device_key"
        const val KEY_SUBTITLE_URL = "subtitle_url"
        const val KEY_DEVICE_TYPE = "device_type"
        const val KEY_DEVICE_FORM_FACTOR = "device_form_factor"
        const val KEY_LANGUAGE_CODE = "language_code"
        const val KEY_SELECTED_PLAYLIST_INDEX = "selected_playlist_index"
        const val KEY_APP_INFO_JSON = "app_info_json"
        const val KEY_FIRST_LAUNCH = "first_lunch"
        const val KEY_LAST_PLAYLIST_DATE = "last_playlist_date"
        const val KEY_FALLBACK_DEVICE_SEED = "fallback_device_seed"
        const val KEY_MSG_ACTIVE = "msg_active"
        const val KEY_MSG_TITLE = "msg_title"
        const val KEY_MSG_BODY = "msg_body"
        const val KEY_TG_ACTIVE = "tg_active"
        const val KEY_TG_URL = "tg_url"
        const val KEY_STALKER_PORTAL_NAME = "stalker_portal_name"
        const val KEY_STALKER_PORTAL_URL = "stalker_portal_url"
        const val KEY_STALKER_MAC = "stalker_mac"
        const val KEY_STALKER_UPDATED_AT = "stalker_updated_at"
        const val KEY_IS_M3U = "is_m3u"
        const val KEY_SERVER_URL = "server_url"
        const val KEY_USER_ID = "user_id"
        const val KEY_PARENT_CONTROL_ENABLED = "parent_control_enabled"
        const val KEY_PARENT_CONTROL_PIN = "parent_control_pin"
        const val KEY_STREAM_FORMAT = "live_stream_format"
        const val KEY_EXTERNAL_PLAYER = "external_player"
        const val KEY_AUTO_REFRESH_PLAYLIST = "auto_refresh_playlist"
        const val KEY_TIME_FORMAT_24H = "time_format_24h"
        const val KEY_SUBTITLE_TEXT_SIZE = "subtitle_text_size"
        const val KEY_SUBTITLE_TEXT_COLOR = "subtitle_text_color"
        const val KEY_SUBTITLE_BG_COLOR = "subtitle_bg_color"
        const val KEY_SPORT_URL = "sport_url"
        const val KEY_RESUME_PREFIX = "resume_point_"

        private const val DEFAULT_PLAYLIST_CACHE_TTL_SECONDS = 6L * 3_600L
    }
}
