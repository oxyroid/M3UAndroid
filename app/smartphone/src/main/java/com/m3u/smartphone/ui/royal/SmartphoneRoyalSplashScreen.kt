package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

@Composable
fun SmartphoneRoyalSplashScreen(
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Surface(
                color = RoyalGoldColors.SurfaceCard.copy(alpha = 0.85f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                modifier = Modifier.align(Alignment.TopStart),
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
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            if (state.macAddress.isNotBlank() || state.deviceKey.isNotBlank()) {
                Surface(
                    color = RoyalGoldColors.SurfaceCard.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(string.feat_splash_mac_value, state.macAddress),
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                        Text(
                            text = stringResource(string.feat_splash_device_key_value, state.deviceKey),
                            color = RoyalGoldColors.GoldBright,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
            ) {
                RoyalCrownLogo(modifier = Modifier.size(96.dp))
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(string.feat_splash_brand_title),
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(string.feat_splash_brand_tagline),
                    color = RoyalGoldColors.TextMuted,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(26.dp))

                LinearProgressIndicator(
                    progress = { (state.progressPercent.coerceIn(0, 100)) / 100f },
                    color = RoyalGoldColors.GoldPrimary,
                    trackColor = RoyalGoldColors.TrackInactive,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.76f),
                ) {
                    Text(
                        text = stageLabel(state),
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = stringResource(string.feat_splash_progress_percent, state.progressPercent.coerceIn(0, 100)),
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    when (val dialog = state.dialog) {
        RoyalDialogState.None -> Unit

        is RoyalDialogState.Banned -> {
            SmartphoneBanDialog(
                dialog = dialog,
                onContact = { onOpenTelegram(dialog.supportUrl) },
                onExit = onExitApp,
            )
        }

        is RoyalDialogState.SubscriptionNotice -> {
            SmartphoneSubscriptionDialog(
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
            SmartphoneNetworkErrorDialog(
                dialog = dialog,
                onRetry = onReload,
                onContinueOffline = onContinueOffline,
                onManagePlaylists = onManagePlaylists,
                onExit = onExitApp,
            )
        }

        RoyalDialogState.ExitConfirmation -> {
            SmartphoneExitDialog(
                onConfirm = onExitApp,
                onDismiss = onDismissExitDialog,
            )
        }
    }
}

@Composable
private fun stageLabel(state: RoyalStartupUiState): String = when (state.stage) {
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
internal fun SmartphoneBanDialog(
    dialog: RoyalDialogState.Banned,
    onContact: () -> Unit,
    onExit: () -> Unit,
) {
    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            color = RoyalGoldColors.BanDark,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, RoyalGoldColors.BanCrimson),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.86f),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                RoyalGoldColors.BanCrimson.copy(alpha = 0.35f),
                                RoyalGoldColors.BanDark,
                            ),
                        ),
                    )
                    .padding(24.dp),
            ) {
                Text(
                    text = dialog.copy.title,
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = dialog.copy.description,
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    color = RoyalGoldColors.SurfaceCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalGoldColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "${dialog.copy.macLabel} ${dialog.macAddress}",
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = "${dialog.copy.keyLabel} ${dialog.deviceKey}",
                            color = RoyalGoldColors.GoldBright,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onContact,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGoldColors.GoldPrimary,
                            contentColor = RoyalGoldColors.ObsidianBg,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(dialog.copy.contactLabel, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onExit,
                        border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.TextIvory),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(dialog.copy.exitLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartphoneSubscriptionDialog(
    dialog: RoyalDialogState.SubscriptionNotice,
    onContinue: () -> Unit,
    onReload: () -> Unit,
    onOpenWebsite: () -> Unit,
    onContactTelegram: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    Dialog(
        onDismissRequest = if (dialog.canContinue) onContinue else onExit,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            color = RoyalGoldColors.SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, RoyalGoldColors.GoldPrimary),
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth(0.9f),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(22.dp),
            ) {
                if (dialog.title.isNotBlank()) {
                    Text(
                        text = dialog.title,
                        color = RoyalGoldColors.GoldBright,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = dialog.description,
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 13.sp,
                )
                Surface(
                    color = RoyalGoldColors.SurfaceCardRaised,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalGoldColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = stringResource(string.feat_splash_mac_value, dialog.macAddress),
                                color = RoyalGoldColors.TextIvory,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                            )
                            Text(
                                text = stringResource(string.feat_splash_device_key_value, dialog.deviceKey),
                                color = RoyalGoldColors.GoldBright,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = stringResource(string.feat_splash_portal_hint, ROYAL_WEBSITE_URL),
                                color = RoyalGoldColors.GoldPrimary,
                                fontSize = 11.sp,
                            )
                            Text(
                                text = stringResource(string.feat_splash_telegram_hint, ROYAL_TELEGRAM_URL),
                                color = RoyalGoldColors.TextMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (dialog.canContinue) {
                        Button(
                            onClick = onContinue,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGoldColors.GoldPrimary,
                                contentColor = RoyalGoldColors.ObsidianBg,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(string.feat_splash_action_continue), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onManagePlaylists,
                            border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.TextIvory),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(string.feat_splash_action_manage_playlists))
                        }
                    } else {
                        Button(
                            onClick = onReload,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGoldColors.GoldPrimary,
                                contentColor = RoyalGoldColors.ObsidianBg,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(string.feat_splash_action_reload), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenWebsite,
                            border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.GoldBright),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(string.feat_splash_action_open_website))
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(onClick = onContactTelegram) {
                        Text(
                            text = stringResource(string.feat_splash_action_contact_telegram),
                            color = RoyalGoldColors.GoldPrimary,
                        )
                    }
                    TextButton(onClick = onExit) {
                        Text(
                            text = stringResource(string.feat_splash_action_exit),
                            color = RoyalGoldColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartphoneNetworkErrorDialog(
    dialog: RoyalDialogState.NetworkError,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit,
    onManagePlaylists: () -> Unit,
    onExit: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            color = RoyalGoldColors.SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.86f),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(22.dp),
            ) {
                Text(
                    text = stringResource(string.feat_splash_network_error_title),
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_network_error_desc),
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 13.sp,
                )
                if (dialog.reason.isNotBlank()) {
                    Text(
                        text = dialog.reason,
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGoldColors.GoldPrimary,
                            contentColor = RoyalGoldColors.ObsidianBg,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(string.feat_splash_action_retry), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = if (dialog.hasLocalPlaylists) onContinueOffline else onManagePlaylists,
                        border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.TextIvory),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            stringResource(
                                if (dialog.hasLocalPlaylists) {
                                    string.feat_splash_action_open_home
                                } else {
                                    string.feat_splash_action_manage_playlists
                                },
                            ),
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(onClick = onManagePlaylists) {
                        Text(
                            stringResource(string.feat_splash_action_manage_playlists),
                            color = RoyalGoldColors.GoldPrimary,
                        )
                    }
                    TextButton(onClick = onExit) {
                        Text(
                            stringResource(string.feat_splash_action_exit),
                            color = RoyalGoldColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartphoneExitDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = RoyalGoldColors.SurfaceCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(20.dp),
            ) {
                Text(
                    text = stringResource(string.feat_splash_action_exit),
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.TextIvory),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(string.feat_splash_action_no))
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGoldColors.GoldPrimary,
                            contentColor = RoyalGoldColors.ObsidianBg,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(string.feat_splash_action_yes), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
