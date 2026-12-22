package com.m3u.tv.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalHomeUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.i18n.R.string
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun TvRoyalHomeScreen(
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
    val liveFocusRequester = remember { FocusRequester() }
    var clockText by remember { mutableStateOf(formatRoyalClock()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatRoyalClock()
            delay(30_000L)
        }
    }

    LaunchedEffect(state.showAccountDialog, state.showExitDialog) {
        if (!state.showAccountDialog && !state.showExitDialog) {
            withFrameNanos { }
            runCatching { liveFocusRequester.requestFocus() }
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
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp),
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 36.dp),
            ) {
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(260.dp)
                        .height(110.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Matches activity_home.xml: ly_live (left tall) | 2x2 middle grid | banner + 3 small actions right
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TvHomeLargeTile(
                        label = stringResource(string.feat_royal_home_live),
                        iconRes = RoyalFoundationR.drawable.tv_icon_gold,
                        badgeCount = state.liveCount,
                        focusRequester = liveFocusRequester,
                        onClick = onOpenLive,
                        modifier = Modifier
                            .width(150.dp)
                            .height(256.dp),
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_movies),
                                iconRes = RoyalFoundationR.drawable.movie_icon_gold,
                                onClick = onOpenMovies,
                                modifier = Modifier
                                    .width(124.dp)
                                    .height(121.dp),
                            )
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_series),
                                iconRes = RoyalFoundationR.drawable.icon_series_gold,
                                onClick = onOpenSeries,
                                modifier = Modifier
                                    .width(124.dp)
                                    .height(121.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_account),
                                iconRes = RoyalFoundationR.drawable.account_icon_gold,
                                onClick = onOpenAccount,
                                modifier = Modifier
                                    .width(124.dp)
                                    .height(121.dp),
                            )
                            TvHomeMediumTile(
                                label = stringResource(string.feat_royal_home_change_playlist),
                                iconRes = RoyalFoundationR.drawable.change_m3u_icon_gold,
                                onClick = onOpenChangePlaylist,
                                modifier = Modifier
                                    .width(124.dp)
                                    .height(121.dp),
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.width(308.dp),
                    ) {
                        TvHomeBannerTile(
                            state = state,
                            onClick = onOpenSports,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(184.dp),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TvHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_settings),
                                iconRes = RoyalFoundationR.drawable.ic_setting_gold,
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                            )
                            TvHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_reload),
                                iconRes = RoyalFoundationR.drawable.reload_icon_gold,
                                onClick = onReload,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                            )
                            TvHomeSmallIconTile(
                                label = stringResource(string.feat_royal_home_exit),
                                iconRes = RoyalFoundationR.drawable.exit_icon_gold,
                                onClick = onRequestExit,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(44.dp),
                ) {
                    if (state.isReloading) {
                        RoyalGifLoader(modifier = Modifier.size(40.dp))
                    }
                }
            }

            Text(
                text = "v${state.appVersion}",
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 16.dp),
            )

            if (state.showAccountDialog) {
                TvRoyalAccountDialog(
                    state = state,
                    onDismiss = onDismissAccount,
                )
            }

            if (state.showExitDialog) {
                TvRoyalHomeExitDialog(
                    onConfirmExit = onConfirmExit,
                    onDismiss = onDismissExit,
                )
            }
        }
    }
}

@Composable
private fun TvHomeLargeTile(
    label: String,
    iconRes: Int,
    badgeCount: Int,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusFrame(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(10.dp),
        focusedBorderWidth = 3.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
        modifier = modifier,
    ) { focused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .royalHomeTileSurface(focused = focused),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(14.dp),
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp),
                )
                Text(
                    text = label,
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badgeCount > 0) {
                    Text(
                        text = "$badgeCount",
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvHomeMediumTile(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        focusedBorderWidth = 3.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
        modifier = modifier,
    ) { focused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .royalHomeTileSurface(focused = focused),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(10.dp),
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = label,
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TvHomeBannerTile(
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
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        focusedBorderWidth = 3.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = title,
        modifier = modifier,
    ) { focused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .royalHomeTileSurface(focused = focused)
                .padding(18.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.icon_live),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = title,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = subtitle,
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 14.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "${stringResource(string.feat_royal_home_live)}: ${state.liveCount}",
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = TvFonts.Body,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${stringResource(string.feat_royal_home_movies)}: ${state.moviesCount}",
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = TvFonts.Body,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${stringResource(string.feat_royal_home_series)}: ${state.seriesCount}",
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = TvFonts.Body,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvHomeSmallIconTile(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        focusedBorderWidth = 3.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
        modifier = modifier,
    ) { focused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .royalHomeTileSurface(focused = focused),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun TvRoyalAccountDialog(
    state: RoyalHomeUiState,
    onDismiss: () -> Unit,
) {
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { closeFocusRequester.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            modifier = Modifier
                .width(500.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp)),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGoldColors.GoldDeep)
                    .padding(vertical = 12.dp),
            ) {
                Text(
                    text = stringResource(string.feat_royal_home_account),
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(20.dp),
            ) {
                AccountInfoRow(
                    label = stringResource(string.feat_splash_mac_label),
                    value = state.macAddress,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_splash_device_key_label),
                    value = state.deviceKey,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_account_state),
                    value = state.accountState,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_expiry_date),
                    value = state.expiryDate,
                )
                AccountInfoRow(
                    label = stringResource(string.feat_royal_home_playlist_expiry),
                    value = state.playlistExpiryDate,
                )
                Spacer(modifier = Modifier.height(6.dp))
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = onDismiss,
                    emphasized = true,
                    focusRequester = closeFocusRequester,
                )
            }
        }
    }
}

@Composable
private fun AccountInfoRow(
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
            fontFamily = TvFonts.Body,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = RoyalGoldColors.TextIvory,
            fontFamily = TvFonts.Body,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TvRoyalHomeExitDialog(
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val noFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { noFocusRequester.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .width(460.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(24.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_home_exit),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(string.feat_royal_home_exit_confirm),
                color = RoyalGoldColors.TextMuted,
                fontFamily = TvFonts.Body,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_home_yes),
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_home_no),
                    onClick = onDismiss,
                    emphasized = true,
                    focusRequester = noFocusRequester,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun Modifier.royalHomeTileSurface(
    focused: Boolean,
    cornerRadius: Dp = 10.dp,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val brush = if (focused) {
        Brush.verticalGradient(
            listOf(
                Color(0xCC704E0F),
                Color(0xE6CEAB4D),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                RoyalGoldColors.HomeItemColor,
                Color(0x55120F0C),
            ),
        )
    }
    return this
        .clip(shape)
        .background(brush)
        .border(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) RoyalGoldColors.GoldBright else RoyalGoldColors.ButtonBorder,
            shape = shape,
        )
}

private fun formatRoyalClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
