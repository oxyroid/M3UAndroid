package com.m3u.business.playlist.configuration.royal

import com.m3u.core.foundation.royal.AppInfoModel
import com.m3u.core.foundation.royal.ROYAL_FIFTEEN_DAYS_MILLIS
import com.m3u.core.foundation.royal.RoyalUrlEntry
import com.m3u.core.foundation.royal.WordModels
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed interface RoyalSubscriptionDecision {
    data object ShowBanned : RoyalSubscriptionDecision
    data object ProceedToRouting : RoyalSubscriptionDecision
    data class ShowNotice(
        val kind: RoyalNoticeKind,
        val title: String,
        val description: String,
        val canContinue: Boolean,
        val remainingDays: Int = 0,
    ) : RoyalSubscriptionDecision
}

object RoyalSubscriptionEvaluator {
    private const val MILLIS_PER_DAY = 86_400_000L
    private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun evaluate(
        banned: Boolean,
        appInfo: AppInfoModel,
        words: WordModels = WordModels(),
        nowEpochMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): RoyalSubscriptionDecision {
        if (banned) return RoyalSubscriptionDecision.ShowBanned

        val expireMillis = parseExpireDateMillis(appInfo.expiredDate, zoneId)
        val remainingMillis = expireMillis - nowEpochMillis

        return when {
            remainingMillis >= ROYAL_FIFTEEN_DAYS_MILLIS -> {
                if (appInfo.urls.isNotEmpty()) {
                    RoyalSubscriptionDecision.ProceedToRouting
                } else {
                    RoyalSubscriptionDecision.ShowNotice(
                        kind = RoyalNoticeKind.NO_PLAYLIST,
                        title = "",
                        description = words.noPlaylistDescription,
                        canContinue = true,
                    )
                }
            }

            remainingMillis > 0L -> {
                val remainingDays = (remainingMillis / MILLIS_PER_DAY).toInt()
                val title = "${words.subRemaining} $remainingDays ${words.days}"
                val firstEntry = appInfo.urls.firstOrNull()
                val description = if (
                    firstEntry != null &&
                    !firstEntry.id.equals("0", ignoreCase = true)
                ) {
                    words.toAddManage
                } else {
                    words.noPlaylistDescription
                }
                RoyalSubscriptionDecision.ShowNotice(
                    kind = RoyalNoticeKind.EXPIRING_SOON,
                    title = title,
                    description = description,
                    canContinue = true,
                    remainingDays = remainingDays,
                )
            }

            else -> {
                val isTrial = appInfo.isTrial == 1
                val kind = if (isTrial) RoyalNoticeKind.TRIAL_ENDED else RoyalNoticeKind.EXPIRED
                val title = if (isTrial) words.trialEnded else words.tvMacExpired
                val description = "${words.toContinue} ${appInfo.price} ${words.viaWebsite}"
                RoyalSubscriptionDecision.ShowNotice(
                    kind = kind,
                    title = title,
                    description = description,
                    canContinue = false,
                )
            }
        }
    }

    fun resolveAutoRouteEntry(
        appInfo: AppInfoModel,
        selectedIndex: Int,
        isAmazon: Boolean,
    ): RoyalUrlEntry? {
        val urls = appInfo.urls
        if (urls.isEmpty()) return null

        val first = urls.first()
        if (!isAmazon && first.id.equals("0", ignoreCase = true) && urls.size == 1) {
            return null
        }

        val safeIndex = selectedIndex.coerceIn(0, urls.lastIndex)
        val selected = urls[safeIndex]
        if (!isAmazon && selected.id.equals("0", ignoreCase = true) && selected.url.isBlank()) {
            return null
        }
        return selected
    }

    internal fun parseExpireDateMillis(
        rawDate: String,
        zoneId: ZoneId,
    ): Long {
        val trimmed = rawDate.trim()
        if (trimmed.isEmpty()) return 0L

        runCatching {
            return Instant.parse(trimmed).toEpochMilli()
        }
        runCatching {
            val dateTime = LocalDateTime.parse(trimmed, DATE_TIME_FORMATTER)
            return dateTime.atZone(zoneId).toInstant().toEpochMilli()
        }
        runCatching {
            val date = LocalDate.parse(trimmed, DATE_FORMATTER)
            return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        }
        return 0L
    }
}
