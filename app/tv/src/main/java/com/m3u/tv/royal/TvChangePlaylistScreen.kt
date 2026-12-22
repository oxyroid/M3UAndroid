package com.m3u.tv.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistUiState
import com.m3u.business.playlist.configuration.royal.RoyalManualSourceInput
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.data.database.model.Playlist
import com.m3u.i18n.R.string
import com.m3u.tv.BuildConfig
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts

@Composable
fun TvChangePlaylistScreen(
    state: RoyalChangePlaylistUiState,
    onReload: () -> Unit,
    onActivateRemote: (Int) -> Unit,
    onOpenLocal: (Playlist) -> Unit,
    onAddManualSource: (RoyalManualSourceInput) -> Unit,
    onOpenHome: () -> Unit,
    onOpenTelegram: (String) -> Unit,
    onExitApp: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddModal by remember { mutableStateOf(false) }
    val reloadFocus = remember { FocusRequester() }
    val firstPortalFocus = remember { FocusRequester() }

    LaunchedEffect(state.remoteUrls.isNotEmpty(), showAddModal) {
        if (!showAddModal && state.bannedDialog == null) {
            withFrameNanos { }
            if (state.remoteUrls.isNotEmpty()) {
                runCatching { firstPortalFocus.requestFocus() }
            } else {
                runCatching { reloadFocus.requestFocus() }
            }
        }
    }

    val goldCardGradient = remember {
        Brush.linearGradient(
            colors = listOf(RoyalGoldColors.GoldDeep, RoyalGoldColors.ObsidianBg),
        )
    }

    RoyalSplashBackdrop(
        applyDimScrim = true,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            // Left 70% pane matching activity_change_playlist.xml (vertical_line = 0.7)
            Box(
                modifier = Modifier
                    .weight(0.70f)
                    .fillMaxHeight()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoyalCrownLogo(modifier = Modifier.size(width = 72.dp, height = 44.dp))
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .height(28.dp)
                                .background(Color.White),
                        )
                        Text(
                            text = stringResource(string.feat_splash_change_playlist_title),
                            color = Color.White,
                            fontFamily = TvFonts.Body,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_add_source),
                            onClick = { showAddModal = true },
                            enabled = !state.isBusy,
                            modifier = Modifier.widthIn(min = 160.dp, max = 210.dp),
                        )
                        if (state.localPlaylists.isNotEmpty()) {
                            TvGoldActionButton(
                                label = stringResource(string.feat_splash_action_open_home),
                                onClick = onOpenHome,
                                modifier = Modifier.widthIn(min = 140.dp, max = 180.dp),
                            )
                        }
                    }

                    state.errorMessage?.let { rawError ->
                        FocusFrame(
                            onClick = onDismissError,
                            shape = RoundedCornerShape(10.dp),
                            focusedBorderColor = RoyalGoldColors.GoldBright,
                            semanticRole = Role.Button,
                            semanticsLabel = rawError,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (rawError == "invalid_input") {
                                    stringResource(string.feat_splash_error_invalid_input)
                                } else {
                                    rawError
                                },
                                color = Color.White,
                                fontFamily = TvFonts.Body,
                                fontSize = 15.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(RoyalGoldColors.BanCrimson.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                            )
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        if (state.remoteUrls.isEmpty() && state.localPlaylists.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(goldCardGradient, RoundedCornerShape(12.dp))
                                        .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(12.dp))
                                        .padding(20.dp),
                                ) {
                                    Text(
                                        text = stringResource(string.feat_splash_empty_portals, ROYAL_WEBSITE_URL),
                                        color = RoyalGoldColors.TextMuted,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 16.sp,
                                    )
                                }
                            }
                        }

                        if (state.remoteUrls.isNotEmpty()) {
                            itemsIndexed(state.remoteUrls) { index, entry ->
                                val target = remember(entry, state.macAddress) {
                                    RoyalUrlClassifier.classify(entry, state.macAddress)
                                }
                                val typeLabel = when (target) {
                                    is RoyalPlaylistTarget.Stalker -> stringResource(string.feat_splash_source_stalker)
                                    is RoyalPlaylistTarget.Xtream -> stringResource(string.feat_splash_source_xtream)
                                    is RoyalPlaylistTarget.M3u,
                                    is RoyalPlaylistTarget.Invalid,
                                    -> stringResource(string.feat_splash_source_m3u)
                                }
                                val isSelected = index == state.selectedIndex
                                FocusFrame(
                                    onClick = { onActivateRemote(index) },
                                    enabled = !state.isBusy,
                                    selected = isSelected,
                                    shape = RoundedCornerShape(12.dp),
                                    focusRequester = if (index == 0) firstPortalFocus else null,
                                    focusedBorderWidth = 3.dp,
                                    focusedBorderColor = RoyalGoldColors.GoldBright,
                                    semanticRole = Role.Button,
                                    semanticsLabel = entry.name.ifBlank { typeLabel },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { focused ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(goldCardGradient, RoundedCornerShape(12.dp))
                                            .border(
                                                BorderStroke(
                                                    width = if (focused || isSelected) 2.dp else 1.dp,
                                                    color = if (focused) Color.White else RoyalGoldColors.BorderStrong,
                                                ),
                                                RoundedCornerShape(12.dp),
                                            )
                                            .padding(horizontal = 18.dp, vertical = 14.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.change_m3u_icon_gold),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(34.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.name.ifBlank { typeLabel },
                                                color = Color.White,
                                                fontFamily = TvFonts.Body,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "$typeLabel · ${entry.url}",
                                                color = RoyalGoldColors.TextMuted,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (isSelected) {
                                            Text(
                                                text = stringResource(string.feat_splash_badge_active),
                                                color = RoyalGoldColors.GoldBright,
                                                fontFamily = TvFonts.Body,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (state.localPlaylists.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(string.feat_splash_section_local_playlists),
                                    color = RoyalGoldColors.GoldBright,
                                    fontFamily = TvFonts.Body,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            items(state.localPlaylists, key = { it.url }) { playlist ->
                                FocusFrame(
                                    onClick = { onOpenLocal(playlist) },
                                    shape = RoundedCornerShape(12.dp),
                                    focusedBorderWidth = 3.dp,
                                    focusedBorderColor = RoyalGoldColors.GoldBright,
                                    semanticRole = Role.Button,
                                    semanticsLabel = playlist.title,
                                    modifier = Modifier.fillMaxWidth(),
                                ) { focused ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(goldCardGradient, RoundedCornerShape(12.dp))
                                            .border(
                                                BorderStroke(
                                                    width = if (focused) 2.dp else 1.dp,
                                                    color = if (focused) Color.White else RoyalGoldColors.BorderStrong,
                                                ),
                                                RoundedCornerShape(12.dp),
                                            )
                                            .padding(horizontal = 18.dp, vertical = 14.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = RoyalFoundationR.drawable.tv_icon_gold),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(32.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = playlist.title,
                                                color = Color.White,
                                                fontFamily = TvFonts.Body,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = playlist.source.value.uppercase(),
                                                color = RoyalGoldColors.GoldBright,
                                                fontFamily = TvFonts.Body,
                                                fontSize = 13.sp,
                                            )
                                        }
                                        Text(
                                            text = stringResource(string.feat_splash_action_activate_source),
                                            color = RoyalGoldColors.GoldBright,
                                            fontFamily = TvFonts.Body,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Reload button + server notification matching btn_reload_fast, notiTitle, notiContent
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TvGoldActionButton(
                            label = stringResource(string.feat_splash_action_reload),
                            onClick = onReload,
                            enabled = !state.isBusy,
                            emphasized = true,
                            focusRequester = reloadFocus,
                            modifier = Modifier.widthIn(min = 180.dp, max = 240.dp),
                        )
                        if (state.noticeTitle.isNotBlank()) {
                            Text(
                                text = state.noticeTitle,
                                color = Color.White,
                                fontFamily = TvFonts.Body,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (state.noticeBody.isNotBlank()) {
                            Text(
                                text = state.noticeBody,
                                color = RoyalGoldColors.TextMuted,
                                fontFamily = TvFonts.Body,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                if (state.isBusy) {
                    RoyalGifLoader(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp),
                    )
                }
            }

            // White vertical divider matching divider_view in activity_change_playlist.xml
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(Color.White),
            )

            // Right 30% pane matching activity_change_playlist.xml (QR, link, MAC, Device Key, version)
            Box(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(120.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = ROYAL_WEBSITE_URL,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(string.feat_splash_change_playlist_subtitle, ROYAL_WEBSITE_URL),
                        color = Color.White,
                        fontFamily = TvFonts.Body,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(string.feat_splash_mac_label),
                        color = Color.White,
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = state.macAddress,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(string.feat_splash_device_key_label),
                        color = Color.White,
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = state.deviceKey,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = Color.White,
                    fontFamily = TvFonts.Body,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
        }

        if (showAddModal) {
            TvAddSourceModal(
                defaultMac = state.macAddress,
                onDismiss = { showAddModal = false },
                onSubmit = { input ->
                    showAddModal = false
                    onAddManualSource(input)
                },
            )
        }

        state.bannedDialog?.let { banDialog ->
            TvRoyalBanModal(
                dialog = banDialog,
                onContact = { onOpenTelegram(banDialog.supportUrl) },
                onExit = onExitApp,
            )
        }
    }
}

@Composable
private fun TvAddSourceModal(
    defaultMac: String,
    onDismiss: () -> Unit,
    onSubmit: (RoyalManualSourceInput) -> Unit,
) {
    var mode by remember { mutableStateOf("m3u") }
    var name by remember { mutableStateOf("") }
    var m3uUrl by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var portalUrl by remember { mutableStateOf("") }
    var stalkerMac by remember { mutableStateOf(defaultMac) }
    val firstChipFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { firstChipFocus.requestFocus() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.88f)),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth(0.78f)
                .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(24.dp))
                .border(BorderStroke(2.dp, RoyalGoldColors.GoldPrimary), RoundedCornerShape(24.dp))
                .padding(28.dp),
        ) {
            Text(
                text = stringResource(string.feat_splash_action_add_source),
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_source_m3u),
                    onClick = { mode = "m3u" },
                    emphasized = mode == "m3u",
                    focusRequester = firstChipFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_source_xtream),
                    onClick = { mode = "xtream" },
                    emphasized = mode == "xtream",
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_source_stalker),
                    onClick = { mode = "stalker" },
                    emphasized = mode == "stalker",
                    modifier = Modifier.weight(1f),
                )
            }
            TvGoldTextField(
                label = stringResource(string.feat_splash_field_name),
                value = name,
                onValueChange = { name = it },
            )
            when (mode) {
                "m3u" -> {
                    TvGoldTextField(
                        label = stringResource(string.feat_splash_field_m3u_url),
                        value = m3uUrl,
                        onValueChange = { m3uUrl = it },
                        monospace = true,
                    )
                }

                "xtream" -> {
                    TvGoldTextField(
                        label = stringResource(string.feat_splash_field_server_url),
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        monospace = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_username),
                            value = username,
                            onValueChange = { username = it },
                            modifier = Modifier.weight(1f),
                        )
                        TvGoldTextField(
                            label = stringResource(string.feat_splash_field_password),
                            value = password,
                            onValueChange = { password = it },
                            isPassword = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                else -> {
                    TvGoldTextField(
                        label = stringResource(string.feat_splash_field_portal_url),
                        value = portalUrl,
                        onValueChange = { portalUrl = it },
                        monospace = true,
                    )
                    TvGoldTextField(
                        label = stringResource(string.feat_splash_field_stalker_mac),
                        value = stalkerMac,
                        onValueChange = { stalkerMac = it },
                        monospace = true,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_splash_action_save_and_connect),
                    onClick = {
                        val input = when (mode) {
                            "m3u" -> RoyalManualSourceInput.M3u(name, m3uUrl)
                            "xtream" -> RoyalManualSourceInput.Xtream(name, serverUrl, username, password)
                            else -> RoyalManualSourceInput.Stalker(name, portalUrl, stalkerMac)
                        }
                        onSubmit(input)
                    },
                    emphasized = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
