package com.m3u.smartphone.ui.royal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.m3u.business.playlist.configuration.royal.RoyalChangePlaylistUiState
import com.m3u.business.playlist.configuration.royal.RoyalManualSourceInput
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ROYAL_WEBSITE_URL
import com.m3u.core.foundation.royal.RoyalPlaylistTarget
import com.m3u.core.foundation.royal.RoyalUrlClassifier
import com.m3u.core.foundation.royal.StalkerPortalSessionState
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.data.database.model.Playlist
import com.m3u.i18n.R.string
import com.m3u.smartphone.BuildConfig

@Composable
fun SmartphoneChangePlaylistScreen(
    state: RoyalChangePlaylistUiState,
    onReload: () -> Unit,
    onActivateRemote: (Int) -> Unit,
    onOpenLocal: (Playlist) -> Unit,
    onAddManualSource: (RoyalManualSourceInput) -> Unit,
    onOpenHome: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onOpenTelegram: (String) -> Unit,
    onExitApp: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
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
            // Left 70% pane matching activity_change_playlist_mobile.xml (vertical_line = 0.7)
            Box(
                modifier = Modifier
                    .weight(0.70f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RoyalCrownLogo(modifier = Modifier.size(width = 56.dp, height = 34.dp))
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .height(22.dp)
                                .background(Color.White),
                        )
                        Text(
                            text = stringResource(string.feat_splash_change_playlist_title),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            enabled = !state.isBusy,
                            border = BorderStroke(1.dp, RoyalGoldColors.BorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGoldColors.GoldBright),
                        ) {
                            Text(stringResource(string.feat_splash_action_add_source), fontSize = 12.sp)
                        }
                        if (state.localPlaylists.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onOpenHome,
                                border = BorderStroke(1.dp, RoyalGoldColors.BorderSubtle),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            ) {
                                Text(stringResource(string.feat_splash_action_open_home), fontSize = 12.sp)
                            }
                        }
                    }

                    state.errorMessage?.let { rawError ->
                        Surface(
                            color = RoyalGoldColors.BanCrimson.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalGoldColors.BanCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onDismissError),
                        ) {
                            Text(
                                text = if (rawError == "invalid_input") {
                                    stringResource(string.feat_splash_error_invalid_input)
                                } else {
                                    rawError
                                },
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        if (state.remoteUrls.isEmpty() && state.localPlaylists.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(goldCardGradient, RoundedCornerShape(10.dp))
                                        .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(10.dp))
                                        .padding(14.dp),
                                ) {
                                    Text(
                                        text = stringResource(string.feat_splash_empty_portals, ROYAL_WEBSITE_URL),
                                        color = RoyalGoldColors.TextMuted,
                                        fontSize = 13.sp,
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(goldCardGradient, RoundedCornerShape(10.dp))
                                        .border(
                                            BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) RoyalGoldColors.GoldBright else RoyalGoldColors.BorderStrong,
                                            ),
                                            RoundedCornerShape(10.dp),
                                        )
                                        .clickable(enabled = !state.isBusy) { onActivateRemote(index) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = RoyalFoundationR.drawable.change_m3u_icon_gold),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.name.ifBlank { typeLabel },
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "$typeLabel · ${entry.url}",
                                            color = RoyalGoldColors.TextMuted,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isSelected) {
                                        Text(
                                            text = stringResource(string.feat_splash_badge_active),
                                            color = RoyalGoldColors.GoldBright,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        val stalkerState = state.stalkerState
                        if (stalkerState is StalkerPortalSessionState.Configured) {
                            val stalkerConfig = stalkerState.config
                            item {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(goldCardGradient, RoundedCornerShape(10.dp))
                                        .border(BorderStroke(1.dp, RoyalGoldColors.GoldBright), RoundedCornerShape(10.dp))
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = "${stringResource(string.feat_splash_source_stalker)} · ${stalkerConfig.portalName}",
                                        color = RoyalGoldColors.GoldBright,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = stringResource(string.feat_splash_stalker_portal_url_value, stalkerConfig.portalUrl),
                                        color = RoyalGoldColors.TextMuted,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }

                        if (state.localPlaylists.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(string.feat_splash_section_local_playlists),
                                    color = RoyalGoldColors.GoldBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            items(state.localPlaylists, key = { it.url }) { playlist ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(goldCardGradient, RoundedCornerShape(10.dp))
                                        .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(10.dp))
                                        .clickable { onOpenLocal(playlist) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = RoyalFoundationR.drawable.tv_icon_gold),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playlist.title,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = playlist.source.value.uppercase(),
                                            color = RoyalGoldColors.GoldBright,
                                            fontSize = 11.sp,
                                        )
                                    }
                                    Text(
                                        text = stringResource(string.feat_splash_action_activate_source),
                                        color = RoyalGoldColors.GoldBright,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Reload button + server notification matching btn_reload_fast, notiTitle, notiContent
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = onReload,
                            enabled = !state.isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGoldColors.GoldDeep,
                                contentColor = Color.White,
                            ),
                            border = BorderStroke(1.dp, RoyalGoldColors.GoldBright),
                        ) {
                            Image(
                                painter = painterResource(id = RoyalFoundationR.drawable.reload_icon_gold),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(string.feat_splash_action_reload), fontWeight = FontWeight.Bold)
                        }
                        if (state.noticeTitle.isNotBlank()) {
                            Text(
                                text = state.noticeTitle,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (state.noticeBody.isNotBlank()) {
                            Text(
                                text = state.noticeBody,
                                color = RoyalGoldColors.TextMuted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                if (state.isBusy) {
                    RoyalGifLoader(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp),
                    )
                }
            }

            // White vertical divider matching divider_view in activity_change_playlist_mobile.xml
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(Color.White),
            )

            // Right 30% pane matching activity_change_playlist_mobile.xml (QR, Open website, link, MAC, Device Key, version)
            Box(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.image_qrcode),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { onOpenWebsite(ROYAL_WEBSITE_URL) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGoldColors.GoldDeep,
                            contentColor = Color.White,
                        ),
                        border = BorderStroke(1.dp, RoyalGoldColors.GoldBright),
                    ) {
                        Text(
                            text = stringResource(string.feat_splash_action_open_website),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ROYAL_WEBSITE_URL,
                        color = RoyalGoldColors.GoldBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(string.feat_splash_change_playlist_subtitle, ROYAL_WEBSITE_URL),
                        color = Color.White,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(string.feat_splash_mac_label),
                        color = Color.White,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = state.macAddress,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(string.feat_splash_device_key_label),
                        color = Color.White,
                        fontSize = 11.sp,
                    )
                    Text(
                        text = state.deviceKey,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
        }
    }

    if (showAddDialog) {
        AddRoyalSourceDialog(
            defaultMac = state.macAddress,
            onDismiss = { showAddDialog = false },
            onSubmit = { input ->
                showAddDialog = false
                onAddManualSource(input)
            },
        )
    }

    state.bannedDialog?.let { banDialog ->
        SmartphoneBanDialog(
            dialog = banDialog,
            onContact = { onOpenTelegram(banDialog.supportUrl) },
            onExit = onExitApp,
        )
    }
}

@Composable
private fun AddRoyalSourceDialog(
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = RoyalGoldColors.SurfaceCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, RoyalGoldColors.GoldPrimary),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.9f),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Text(
                    text = stringResource(string.feat_splash_action_add_source),
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == "m3u",
                        onClick = { mode = "m3u" },
                        label = { Text(stringResource(string.feat_splash_source_m3u)) },
                    )
                    FilterChip(
                        selected = mode == "xtream",
                        onClick = { mode = "xtream" },
                        label = { Text(stringResource(string.feat_splash_source_xtream)) },
                    )
                    FilterChip(
                        selected = mode == "stalker",
                        onClick = { mode = "stalker" },
                        label = { Text(stringResource(string.feat_splash_source_stalker)) },
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(string.feat_splash_field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                when (mode) {
                    "m3u" -> {
                        OutlinedTextField(
                            value = m3uUrl,
                            onValueChange = { m3uUrl = it },
                            label = { Text(stringResource(string.feat_splash_field_m3u_url)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    "xtream" -> {
                        OutlinedTextField(
                            value = serverUrl,
                            onValueChange = { serverUrl = it },
                            label = { Text(stringResource(string.feat_splash_field_server_url)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text(stringResource(string.feat_splash_field_username)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(stringResource(string.feat_splash_field_password)) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = portalUrl,
                            onValueChange = { portalUrl = it },
                            label = { Text(stringResource(string.feat_splash_field_portal_url)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = stalkerMac,
                            onValueChange = { stalkerMac = it },
                            label = { Text(stringResource(string.feat_splash_field_stalker_mac)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(
                                text = stringResource(string.feat_splash_action_cancel),
                                color = Color.LightGray,
                            )
                        }
                        Button(
                            onClick = {
                                val input = when (mode) {
                                    "m3u" -> RoyalManualSourceInput.M3u(name, m3uUrl)
                                    "xtream" -> RoyalManualSourceInput.Xtream(name, serverUrl, username, password)
                                    else -> RoyalManualSourceInput.Stalker(name, portalUrl, stalkerMac)
                                }
                                onSubmit(input)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGoldColors.GoldPrimary,
                                contentColor = RoyalGoldColors.ObsidianBg,
                            ),
                        ) {
                            Text(stringResource(string.feat_splash_action_save_and_connect), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
