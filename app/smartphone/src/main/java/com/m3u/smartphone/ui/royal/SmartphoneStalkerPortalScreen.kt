package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.core.foundation.royal.StalkerPortalConfig
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.i18n.R.string

@Composable
fun SmartphoneStalkerPortalScreen(
    config: StalkerPortalConfig,
    onSwitchPlaylist: () -> Unit,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoyalSplashBackdrop(modifier = modifier) {
        Surface(
            color = RoyalGoldColors.SurfaceCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, RoyalGoldColors.GoldPrimary),
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(28.dp),
            ) {
                RoyalCrownLogo(modifier = Modifier.size(68.dp))
                Text(
                    text = stringResource(string.feat_splash_stalker_ready_title),
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(string.feat_splash_stalker_ready_desc),
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    color = RoyalGoldColors.SurfaceCardRaised,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RoyalGoldColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = config.portalName,
                            color = RoyalGoldColors.GoldBright,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(string.feat_splash_stalker_portal_url_value, config.portalUrl),
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = stringResource(string.feat_splash_stalker_mac_value, config.macAddress),
                            color = RoyalGoldColors.GoldPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onSwitchPlaylist,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGoldColors.GoldPrimary,
                            contentColor = RoyalGoldColors.ObsidianBg,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(string.feat_splash_action_switch_playlist), fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenHome,
                        border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.TextIvory),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(string.feat_splash_action_open_home))
                    }
                }
            }
        }
    }
}
