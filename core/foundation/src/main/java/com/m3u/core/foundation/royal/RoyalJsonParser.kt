package com.m3u.core.foundation.royal

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

object RoyalJsonParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseAuthResponse(rawBody: String): RoyalAuthResponse {
        val outer = json.parseToJsonElement(rawBody) as? JsonObject
            ?: error("Auth response is not a JSON object.")
        val dataElement = outer["data"]
        val payload = when (dataElement) {
            is JsonObject -> dataElement
            is JsonPrimitive -> {
                val rawData = dataElement.contentOrNull.orEmpty().trim()
                if (rawData.isEmpty()) {
                    outer
                } else {
                    val decoded = runCatching {
                        RoyalPayloadCodec.decodeObfuscated(rawData)
                    }.getOrElse {
                        if (rawData.startsWith("{")) rawData else throw it
                    }
                    json.parseToJsonElement(decoded) as? JsonObject
                        ?: error("Decoded auth payload is not a JSON object.")
                }
            }

            else -> outer
        }

        val banned = payload.optBoolean("banned", false)
        val notice = RoyalServerNotice(
            msgActive = payload.optBoolean("msg_active", false),
            msgTitle = payload.optString("msg_title", ""),
            msgBody = payload.optString("msg_body", ""),
            tgActive = payload.optBoolean("tg_active", false),
            tgUrl = payload.optString("tg_url", ""),
        )
        val appInfo = parseAppInfoObject(payload)
        return RoyalAuthResponse(
            banned = banned,
            appInfo = appInfo,
            notice = notice,
        )
    }

    fun encodeAppInfo(model: AppInfoModel): String = buildJsonObject {
        put("apk_link", model.apkLink)
        put("app_version", model.appVersion)
        put("device_key", model.deviceKey)
        put("expire_date", model.expiredDate)
        put("is_google_pay", model.isGooglePay)
        put("is_trial", model.isTrial)
        put("lock", model.lock)
        put("mac_address", model.macAddress)
        put("parent_control", model.parentControl)
        put("parent_synced", model.parentSynced)
        put("pin", model.pinCode)
        put("plan_id", model.planId)
        put("price", model.price)
        put("subtitle_url", model.subtitleUrl)
        put("mac_registered", model.macRegistered)
        put(
            "android_testing",
            buildJsonObject {
                put("ibo", model.testingModel.isIbo)
                put("vu", model.testingModel.isVu)
            },
        )
        put(
            "urls",
            buildJsonArray {
                model.urls.forEach { entry ->
                    add(
                        buildJsonObject {
                            put("id", entry.id)
                            put("name", entry.name)
                            put("url", entry.url)
                            entry.type?.let { put("type", it) }
                            put("is_protected", entry.isProtected)
                        },
                    )
                }
            },
        )
    }.toString()

    fun decodeAppInfoOrNull(rawJson: String?): AppInfoModel? {
        if (rawJson.isNullOrBlank()) return null
        return runCatching {
            val obj = json.parseToJsonElement(rawJson) as? JsonObject ?: return null
            parseAppInfoObject(obj)
        }.getOrNull()
    }

    private fun parseAppInfoObject(obj: JsonObject): AppInfoModel {
        val testingObj = obj["android_testing"] as? JsonObject
        val urlsArray = obj["urls"] as? JsonArray
        val urls = urlsArray?.mapNotNull { element ->
            val item = element as? JsonObject ?: return@mapNotNull null
            RoyalUrlEntry(
                id = item.optString("id", ""),
                name = item.optString("name", ""),
                url = item.optString("url", ""),
                type = item.optNullableString("type"),
                isProtected = item.optString("is_protected", "0").ifEmpty { "0" },
            )
        }.orEmpty()

        return AppInfoModel(
            apkLink = obj.optString("apk_link", ""),
            appVersion = obj.optString("app_version", ROYAL_APP_VERSION)
                .ifEmpty { ROYAL_APP_VERSION },
            deviceKey = obj.optString("device_key", ""),
            expiredDate = obj.optString("expire_date", ""),
            isGooglePay = obj.optBoolean("is_google_pay", false),
            isTrial = obj.optInt("is_trial", 0),
            lock = obj.optInt("lock", 0),
            macAddress = obj.optString("mac_address", ""),
            parentControl = obj.optString("parent_control", "0000").ifEmpty { "0000" },
            parentSynced = obj.optInt("parent_synced", 0),
            pinCode = obj.optString("pin", "0000").ifEmpty { "0000" },
            planId = obj.optString("plan_id", ""),
            price = obj.optString("price", "3.99$ | 1000 DA/دج")
                .ifEmpty { "3.99$ | 1000 DA/دج" },
            urls = urls,
            subtitleUrl = obj.optString("subtitle_url", ROYAL_DEFAULT_SUBTITLE_URL)
                .ifEmpty { ROYAL_DEFAULT_SUBTITLE_URL },
            macRegistered = obj.optBoolean("mac_registered", false),
            testingModel = AndroidTestingModel(
                isIbo = testingObj?.optBoolean("ibo", false) ?: false,
                isVu = testingObj?.optBoolean("vu", false) ?: false,
            ),
        )
    }

    private fun JsonObject.optString(key: String, defaultValue: String): String {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        return primitive.contentOrNull ?: defaultValue
    }

    private fun JsonObject.optNullableString(key: String): String? {
        val element: JsonElement = this[key] ?: return null
        val primitive = element as? JsonPrimitive ?: return null
        return primitive.contentOrNull?.takeIf(String::isNotBlank)
    }

    private fun JsonObject.optInt(key: String, defaultValue: Int): Int {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        return primitive.intOrNull
            ?: primitive.contentOrNull?.toIntOrNull()
            ?: if (primitive.booleanOrNull == true) 1 else defaultValue
    }

    private fun JsonObject.optBoolean(key: String, defaultValue: Boolean): Boolean {
        val primitive = this[key] as? JsonPrimitive ?: return defaultValue
        primitive.booleanOrNull?.let { return it }
        primitive.intOrNull?.let { return it != 0 }
        return when (primitive.contentOrNull?.trim()?.lowercase()) {
            "true", "1", "yes" -> true
            "false", "0", "no" -> false
            else -> defaultValue
        }
    }
}
