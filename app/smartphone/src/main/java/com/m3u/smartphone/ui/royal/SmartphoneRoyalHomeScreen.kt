package com.m3u.smartphone.ui.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.business.playlist.configuration.royal.RoyalHomeUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.i18n.R.string
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun SmartphoneRoyalHomeScreen(
    state: RoyalHomeUiState,
    onOpenLive: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenSports: () -> Unit,
    onOpenChangePlaylist: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onDismissAccount: () -> Unit,
    onReload: () -> Unit,
    onRequestExit: () -> Unit,
    onDismissExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onStatusMessageShown: () -> Unit,
) {
    val context = LocalContext.current
    var clockText by remember { mutableStateOf(formatMobileClock()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatMobileClock()
            delay(30_000L)
        }
    }

    LaunchedEffect(state.statusMessage) {
        val message = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
    }

    BackHandler(enabled = true) {
        when {
            state.showAccountDialog -> onDismissAccount()
            state.showExitDialog -> onDismissExit()
            else -> onRequestExit()
        }
    }

    RoyalSplashBackdrop(
        useHomeBackground = true,
        applyDimScrim = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x4D000000)),
        ) {
            Text(
                text = clockText,
                color = RoyalGoldColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 20.dp),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(190.dp)
                        .height(74.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Matches activity_home.xml in landscape for phone/tablet
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MobileHomeLargeTile(
                        label = stringResource(string.feat_royal_home_live),
                        iconRes = RoyalFoundationR.drawable.tv_icon_gold,
                        badgeCount = state.liveCount,
                        onClick = onOpenLive,
                        modifier = Modifier
                            .width(116.dp)
                            .height(194.dp),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_movies),
                                iconRes = RoyalFoundationR.drawable.movie_icon_gold,
                                onClick = onOpenMovies,
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(92.dp),
                            )
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_series),
                                iconRes = RoyalFoundationR.drawable.icon_series_gold,
                                onClick = onOpenSeries,
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(92.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_account),
                                iconRes = RoyalFoundationR.drawable.account_icon_gold,
                                onClick = onOpenAccount,
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(92.dp),
                            )
                            MobileHomeMediumTile(
                                label = stringResource(string.feat_royal_home_change_playlist),
                                iconRes = RoyalFoundationR.drawable.change_m3u_icon_gold,
                                onClick = onOpenChangePlaylist,
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(92.dp),
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.width(236.dp),
                    ) {
                        MobileHomeBannerTile(
                            state = state,
                            onClick = onOpenSports,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(138.dp),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_settings),
                                iconRes = RoyalFoundationR.drawable.ic_setting_gold,
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            )
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_reload),
                                iconRes = RoyalFoundationR.drawable.reload_icon_gold,
                                onClick = onReload,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            )
                            MobileHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_exit),
                                iconRes = RoyalFoundationR.drawable.exit_icon_gold,
                                onClick = onRequestExit,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(34.dp),
                ) {
                    if (state.isReloading) {
                        RoyalGifLoader(modifier = Modifier.size(30.dp))
                    }
                }
            }

            Text(
                text = "v${state.appVersion}",
                color = RoyalGoldColors.TextIvory,
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 10.dp),
            )

            if (state.showAccountDialog) {
                MobileRoyalAccountDialog(
                    state = state,
                    onDismiss = onDismissAccount,
                )
            }

            if (state.showExitDialog) {
                MobileRoyalHomeExitDialog(
                    onConfirmExit = onConfirmExit,
                    onDismiss = onDismissExit,
                )
            }
        }
    }
}

@Composable
private fun MobileHomeLargeTile(
    label: String,
    iconRes: Int,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .mobileGoldTileSurface()
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(64.dp),
            )
            Text(
                text = label,
                color = RoyalGoldColors.TextIvory,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (badgeCount > 0) {
                Text(
                    text = "$badgeCount",
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun MobileHomeMediumTile(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .mobileGoldTileSurface()
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = label,
                color = RoyalGoldColors.TextIvory,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MobileHomeBannerTile(
    state: RoyalHomeUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = state.bannerMessageTitle.ifBlank {
        state.activePlaylistTitle.ifBlank { stringResource(string.feat_royal_home_sports) }
    }
    val subtitle = state.bannerMessageBody.ifBlank {
        "${state.accountState} • ${stringResource(string.feat_royal_home_expiry_date)}: ${state.expiryDate}"
    }
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .mobileGoldTileSurface()
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                color = RoyalGoldColors.GoldBright,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = subtitle,
            color = RoyalGoldColors.TextIvory,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "${stringResource(string.feat_royal_home_live)}: ${state.liveCount}",
                color = RoyalGoldColors.TextMuted,
                fontSize = 11.sp,
            )
            Text(
                text = "${stringResource(string.feat_royal_home_movies)}: ${state.moviesCount}",
                color = RoyalGoldColors.TextMuted,
                fontSize = 11.sp,
            )
            Text(
                text = "${stringResource(string.feat_royal_home_series)}: ${state.seriesCount}",
                color = RoyalGoldColors.TextMuted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun MobileHomeSmallIconTile(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .mobileGoldTileSurface()
            .clickable(onClick = onClick),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun MobileRoyalAccountDialog(
    state: RoyalHomeUiState,
    onDismiss: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            modifier = Modifier
                .width(380.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .clickable(enabled = false) { },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGoldColors.GoldDeep)
                    .padding(vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(string.feat_royal_home_account),
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                MobileAccountRow(stringResource(string.feat_splash_mac_label), state.macAddress)
                MobileAccountRow(stringResource(string.feat_splash_device_key_label), state.deviceKey)
                MobileAccountRow(stringResource(string.feat_royal_home_account_state), state.accountState)
                MobileAccountRow(stringResource(string.feat_royal_home_expiry_date), state.expiryDate)
                MobileAccountRow(stringResource(string.feat_royal_home_playlist_expiry), state.playlistExpiryDate)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(RoyalGoldColors.GoldDeep)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(string.feat_royal_live_ok),
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileAccountRow(
    label: String,
    value: String,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = RoyalGoldColors.TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = RoyalGoldColors.TextIvory,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MobileRoyalHomeExitDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .clickable(enabled = false) { }
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_home_exit),
                color = RoyalGoldColors.TextIvory,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_royal_home_exit_confirm),
                color = RoyalGoldColors.TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RoyalGoldColors.SurfaceCardRaised)
                        .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                        .clickable(onClick = onConfirmExit)
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(string.feat_royal_home_yes),
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RoyalGoldColors.GoldDeep)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(string.feat_royal_home_no),
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private fun Modifier.mobileGoldTileSurface(): Modifier {
    val shape = RoundedCornerShape(10.dp)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    RoyalGoldColors.HomeItemColor,
                    Color(0x55120F0C),
                ),
            ),
        )
        .border(1.dp, RoyalGoldColors.ButtonBorder, shape)
}

private fun formatMobileClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
