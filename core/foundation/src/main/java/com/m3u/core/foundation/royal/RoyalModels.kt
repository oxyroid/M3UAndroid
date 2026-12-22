package com.m3u.core.foundation.royal

import androidx.compose.runtime.Immutable

const val ROYAL_APP_VERSION = "5.1"
const val ROYAL_DEFAULT_SUBTITLE_URL = "https://osubhub.9xtream4k.com"
const val ROYAL_WEBSITE_URL = "https://royalpro.bond"
const val ROYAL_TELEGRAM_URL = "https://t.me/royalpro_support"
const val ROYAL_PRIMARY_API_URL = "https://api.royalpro.cyou"
const val ROYAL_FALLBACK_API_URL = "https://royal-api.oefamily372.workers.dev"
const val ROYAL_UPDATE_API_URL = "https://api.royalpro.cyou/update"
const val ROYAL_AUTH_PATH_PREFIX = "/auth/?payload="
const val ROYAL_FIFTEEN_DAYS_MILLIS = 1_296_000_000L

enum class RoyalDeviceFormFactor(
    val storageValue: String,
    val apiAppType: String,
) {
    MOBILE(storageValue = "mobile", apiAppType = "mobile"),
    TABLET(storageValue = "tablet", apiAppType = "mobile"),
    TV(storageValue = "tv", apiAppType = "tv"),
    AMAZON_TV(storageValue = "amazon", apiAppType = "amazon"),
    ;

    val isTvLike: Boolean
        get() = this == TV || this == AMAZON_TV

    companion object {
        fun fromStorageValue(value: String?): RoyalDeviceFormFactor? =
            entries.firstOrNull { entry -> entry.storageValue.equals(value, ignoreCase = true) }
    }
}

@Immutable
data class RoyalDeviceIdentity(
    val androidId: String,
    val macAddress: String,
    val deviceKey: String,
    val formFactor: RoyalDeviceFormFactor,
    val densityLabel: String,
)

@Immutable
data class RoyalUrlEntry(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val type: String? = null,
    val isProtected: String = "0",
)

@Immutable
data class AndroidTestingModel(
    val isIbo: Boolean = false,
    val isVu: Boolean = false,
)

@Immutable
data class AppInfoModel(
    val apkLink: String = "",
    val appVersion: String = ROYAL_APP_VERSION,
    val deviceKey: String = "",
    val expiredDate: String = "",
    val isGooglePay: Boolean = false,
    val isTrial: Int = 0,
    val lock: Int = 0,
    val macAddress: String = "",
    val parentControl: String = "0000",
    val parentSynced: Int = 0,
    val pinCode: String = "0000",
    val planId: String = "",
    val price: String = "3.99$ | 1000 DA/دج",
    val urls: List<RoyalUrlEntry> = emptyList(),
    val subtitleUrl: String = ROYAL_DEFAULT_SUBTITLE_URL,
    val macRegistered: Boolean = false,
    val testingModel: AndroidTestingModel = AndroidTestingModel(),
)

@Immutable
data class WordModels(
    val noPlaylistDescription: String =
        "You have not uploaded your playlist yet, you can continue with our demo content or upload your playlist in following website",
    val subRemaining: String = "Your subscription remaining",
    val days: String = "days",
    val toAddManage: String =
        "To add/manage the playlists, use following values on website.",
    val trialEnded: String = "Trial is ended",
    val tvMacExpired: String = "Your MAC is expired.",
    val toContinue: String = "To continue the app, please pay",
    val viaWebsite: String = "via website.",
    val exit: String = "Exit",
    val exitDescription: String = "Click Yes to exit the app. Click No to cancel.",
    val strYes: String = "Yes",
    val no: String = "No",
    val playlistIsNotWorking: String = "Playlist is not working.",
    val strContinue: String = "Continue",
    val cancel: String = "Cancel",
    val deviceKey: String = "Device Key",
    val ok: String = "Ok",
    val openWebsite: String = "Open Website",
    val macAddress: String = "Mac Address",
)

@Immutable
data class LanguageModel(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val words: WordModels = WordModels(),
)

@Immutable
data class RoyalServerNotice(
    val msgActive: Boolean = false,
    val msgTitle: String = "",
    val msgBody: String = "",
    val tgActive: Boolean = false,
    val tgUrl: String = "",
)

@Immutable
data class RoyalAuthResponse(
    val banned: Boolean,
    val appInfo: AppInfoModel,
    val notice: RoyalServerNotice,
)

@Immutable
data class RoyalBanLocalizedCopy(
    val title: String,
    val description: String,
    val macLabel: String,
    val keyLabel: String,
    val contactLabel: String,
    val exitLabel: String,
) {
    companion object {
        fun forLanguage(languageCode: String?): RoyalBanLocalizedCopy {
            val normalized = languageCode?.lowercase()?.substringBefore('-')?.substringBefore('_')
            return when (normalized) {
                "ar" -> RoyalBanLocalizedCopy(
                    title = "تم تعليق الحساب",
                    description = "تم حظر جهازك من الوصول إلى خدماتنا. يرجى التواصل مع الدعم.",
                    macLabel = "عنوان الماك:",
                    keyLabel = "مفتاح الجهاز:",
                    contactLabel = "الدعم",
                    exitLabel = "خروج",
                )

                "fr" -> RoyalBanLocalizedCopy(
                    title = "COMPTE SUSPENDU",
                    description = "Votre appareil a été banni de nos services. Veuillez contacter l'assistance.",
                    macLabel = "Adresse MAC :",
                    keyLabel = "Clé de l'appareil :",
                    contactLabel = "Contacter",
                    exitLabel = "Quitter",
                )

                else -> RoyalBanLocalizedCopy(
                    title = "ACCOUNT SUSPENDED",
                    description = "Your device has been banned from accessing our services. Please contact support.",
                    macLabel = "MAC Address:",
                    keyLabel = "Device Key:",
                    contactLabel = "Contact",
                    exitLabel = "Exit App",
                )
            }
        }
    }
}
