package com.m3u.tv.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalDialogState
import com.m3u.business.playlist.configuration.royal.RoyalSplashStage
import com.m3u.business.playlist.configuration.royal.RoyalStartupUiState
import com.m3u.core.foundation.royal.ROYAL_TELEGRAM_URL
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalDeviceFormFactor
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.i18n.R.string
import com.m3u.tv.TvFonts

@Composable
fun TvRoyalSplashScreen(
    state: RoyalStartupUiState,
    onContinueFromNotice: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onOpenTelegram: (String) -> Unit,
    onManagePlaylists: () -> Unit,
    onContinueOffline: () -> Unit,
    onExitApp: () -> Unit,
    onDismissExitDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalSplashBackdrop(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 48.dp, vertical = 32.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .background(RoyalGoldColors.SurfaceCard.copy(alpha = 0.9f), RoundedCornerShape(20.dp))
                    .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                val deviceLabel = when (state.formFactor) {
                    RoyalDeviceFormFactor.AMAZON_TV -> stringResource(string.feat_splash_device_amazon)
                    RoyalDeviceFormFactor.TV -> stringResource(string.feat_splash_device_tv)
                    RoyalDeviceFormFactor.TABLET -> stringResource(string.feat_splash_device_tablet)
                    RoyalDeviceFormFactor.MOBILE -> stringResource(string.feat_splash_device_mobile)
                }
                val badgeText = if (state.densityLabel.isNotBlank()) {
                    "$deviceLabel · ${state.densityLabel}"
                } else {
                    deviceLabel
                }
                Text(
                    text = badgeText,
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Body,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (state.macAddress.isNotBlank() || state.deviceKey.isNotBlank()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(RoyalGoldColors.SurfaceCard.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = stringResource(string.feat_splash_mac_value, state.macAddress),
                        color = RoyalGoldColors.TextIvory,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_device_key_value, state.deviceKey),
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
            ) {
                RoyalCrownLogo(modifier = Modifier.size(128.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(string.feat_splash_brand_title),
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Accent,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(string.feat_splash_brand_tagline),
                    color = RoyalGoldColors.TextMuted,
                    fontFamily = TvFonts.Body,
                    fontSize = 18.sp,
                )
                Spacer(Modifier.height(32.dp))

                val fraction = (state.progressPercent.coerceIn(0, 100)) / 100f
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RoyalGoldColors.TrackInactive),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        RoyalGoldColors.GoldDeep,
                                        RoyalGoldColors.GoldPrimary,
                                        RoyalGoldColors.GoldBright,
                                    ),
                                ),
                            ),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.8f),
                ) {
                    Text(
                        text = tvStageLabel(state),
                        color = RoyalGoldColors.TextIvory,
                        fontFamily = TvFonts.Body,
                        fontSize = 18.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_progress_percent, state.progressPercent.coerceIn(0, 100)),
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        when (val dialog = state.dialog) {
            RoyalDialogState.None -> Unit

            is RoyalDialogState.Banned -> {
                TvRoyalBanModal(
                    dialog = dialog,
                    onContact = { onOpenTelegram(dialog.supportUrl) },
                    onExit = onExitApp,
                )
            }

            is RoyalDialogState.SubscriptionNotice -> {
                TvRoyalSubscriptionModal(
                    dialog = dialog,
                    onContinue = onContinueFromNotice,
                    onReload = onReload,
                    onOpenWebsite = { onOpenWebsite(dialog.websiteUrl) },
                    onContactTelegram = { onOpenTelegram(dialog.telegramUrl) },
                    onManagePlaylists = onManagePlaylists,
                    onExit = onExitApp,
                )
            }

            is RoyalDialogState.NetworkError -> {
                TvRoyalNetworkErrorModal(
                    dialog = dialog,
                    onRetry = onReload,
                    onContinueOffline = onContinueOffline,
                    onManagePlaylists = onManagePlaylists,
                    onExit = onExitApp,
                )
            }

            RoyalDialogState.ExitConfirmation -> {
                TvRoyalExitModal(
                    onConfirm = onExitApp,
                    onDismiss = onDismissExitDialog,
                )
            }
        }
    }
}

@Composable
private fun tvStageLabel(state: RoyalStartupUiState): String = when (state.stage) {
    RoyalSplashStage.IDENTITY -> stringResource(string.feat_splash_stage_identity)
    RoyalSplashStage.AUTH -> stringResource(string.feat_splash_stage_auth)
    RoyalSplashStage.SUBSCRIPTION -> stringResource(string.feat_splash_stage_subscription)
    RoyalSplashStage.SYNC -> {
        if (state.syncedChannelCount > 0) {
            stringResource(string.feat_splash_stage_sync_count, state.syncedChannelCount)
        } else {
            stringResource(string.feat_splash_stage_sync)
        }
    }

    RoyalSplashStage.READY -> stringResource(string.feat_splash_stage_ready)
}

@Composable
internal fun TvRoyalBanModal(
    dialog: RoyalDialogState.Banned,
    onContact: () -> Unit,
    onExit: () -> Unit,
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.86f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.75f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            RoyalGoldColors.BanCrimson.copy(alpha = 0.45f),
                            RoyalGoldColors.BanDark,
                        ),
                    ),
                    RoundedCornerShape(24.dp),
                )
                .border(BorderStroke(2.dp, RoyalGoldColors.BanCrimson), RoundedCornerShape(24.dp))
                .padding(32.dp),
        ) {
            Text(
                text = dialog.copy.title,
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = dialog.copy.description,
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(14.dp))
                    .border(BorderStroke(1.dp, RoyalGoldColors.BorderSubtle), RoundedCornerShape(14.dp))
                    .padding(16.dp),
            ) {
                Text(
                    text = "${dialog.copy.macLabel} ${dialog.macAddress}",
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                )
                Text(
                    text = "${dialog.copy.keyLabel} ${dialog.deviceKey}",
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = dialog.copy.contactLabel,
                    onClick = onContact,
                    emphasized = true,
                    focusRequester = primaryFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = dialog.copy.exitLabel,
                    onClick = onExit,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvRoyalSubscriptionModal(
    dialog: RoyalDialogState.SubscriptionNotice,
    onContinue: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: () -> Unit,
    onContactTelegram: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(dialog) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.86f)),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(0.82f)
                .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(24.dp))
                .border(BorderStroke(2.dp, RoyalGoldColors.GoldPrimary), RoundedCornerShape(24.dp))
                .padding(32.dp),
        ) {
            if (dialog.title.isNotBlank()) {
                Text(
                    text = dialog.title,
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Body,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = dialog.description,
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGoldColors.SurfaceCardRaised, RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(16.dp))
                    .padding(20.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(string.feat_splash_mac_value, dialog.macAddress),
                        color = RoyalGoldColors.TextIvory,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 17.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_device_key_value, dialog.deviceKey),
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(string.feat_splash_portal_hint, ROYAL_WEBSITE_URL),
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(string.feat_splash_telegram_hint, ROYAL_TELEGRAM_URL),
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = TvFonts.Body,
                        fontSize = 16.sp,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (dialog.canContinue) {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_continue),
                        onClick = onContinue,
                        emphasized = true,
                        focusRequester = primaryFocus,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_manage_playlists),
                        onClick = onManagePlaylists,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_exit),
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_reload),
                        onClick = onReload,
                        emphasized = true,
                        focusRequester = primaryFocus,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_open_website),
                        onClick = onOpenWebsite,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_contact_telegram),
                        onClick = onContactTelegram,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_exit),
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TvRoyalNetworkErrorModal(
    dialog: RoyalDialogState.NetworkError,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.86f)),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(0.76f)
                .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(24.dp))
                .border(BorderStroke(2.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(24.dp))
                .padding(32.dp),
        ) {
            Text(
                text = stringResource(string.feat_splash_network_error_title),
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_splash_network_error_desc),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
            )
            if (dialog.reason.isNotBlank()) {
                Text(
                    text = dialog.reason,
                    color = RoyalGoldColors.TextMuted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_retry),
                    onClick = onRetry,
                    emphasized = true,
                    focusRequester = primaryFocus,
                    modifier = Modifier.weight(1f),
                )
                if (dialog.hasLocalPlaylists) {
                    TvGoldActionButton(
                        label = stringResource(string.feat_splash_action_open_home),
                        onClick = onContinueOffline,
                        modifier = Modifier.weight(1f),
                    )
                }
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_manage_playlists),
                    onClick = onManagePlaylists,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_exit),
                    onClick = onExit,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvRoyalExitModal(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cancelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { cancelFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.86f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 500.dp)
                .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(20.dp))
                .border(BorderStroke(2.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(20.dp))
                .padding(28.dp),
        ) {
            Text(
                text = stringResource(string.feat_splash_action_exit),
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_no),
                    onClick = onDismiss,
                    emphasized = true,
                    focusRequester = cancelFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_yes),
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
