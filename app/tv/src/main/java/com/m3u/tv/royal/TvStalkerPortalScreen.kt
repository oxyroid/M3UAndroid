package com.m3u.tv.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.i18n.R.string
import com.m3u.tv.TvFonts

@Composable
fun TvStalkerPortalScreen(
    config: StalkerPortalConfig,
    onSwitchPlaylist: () -> Unit,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { primaryFocus.requestFocus() }
    }
    RoyalSplashBackdrop(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 720.dp)
                .fillMaxWidth(0.76f)
                .background(RoyalGoldColors.SurfaceCard.copy(alpha = 0.94f), RoundedCornerShape(24.dp))
                .border(BorderStroke(2.dp, RoyalGoldColors.GoldPrimary), RoundedCornerShape(24.dp))
                .padding(32.dp),
        ) {
            RoyalCrownLogo(modifier = Modifier.size(88.dp))
            Text(
                text = stringResource(string.feat_splash_stalker_ready_title),
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(string.feat_splash_stalker_ready_desc),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalGoldColors.SurfaceCardRaised, RoundedCornerShape(14.dp))
                    .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(14.dp))
                    .padding(18.dp),
            ) {
                Text(
                    text = config.portalName,
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Body,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_portal_url_value, config.portalUrl),
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_mac_value, config.macAddress),
                    color = RoyalGoldColors.GoldPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_switch_playlist),
                    onClick = onSwitchPlaylist,
                    emphasized = true,
                    focusRequester = primaryFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_open_home),
                    onClick = onOpenHome,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
