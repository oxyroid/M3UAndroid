package com.m3u.tv.royal

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.business.playlist.configuration.royal.RoyalCategoryVisibilityItem
import com.m3u.business.playlist.configuration.royal.RoyalSettingsUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.i18n.R.string
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts

private data class TvSettingActionRow(
    val title: String,
    val value: String,
    val onClick: () -> Unit,
)

@Composable
fun TvRoyalSettingsScreen(
    state: RoyalSettingsUiState,
    onBack: () -> Unit,
    onOpenChangePlaylist: () -> Unit,
    onOpenParentPin: () -> Unit,
    onDismissParentPin: () -> Unit,
    onSaveParentPin: (Boolean, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleStreamFormat: () -> Unit,
    onToggleExternalPlayer: () -> Unit,
    onToggleAutoRefresh: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onOpenSubtitleDialog: () -> Unit,
    onDismissSubtitleDialog: () -> Unit,
    onSaveSubtitleStyle: (Int, String, String) -> Unit,
    onOpenHideCategories: () -> Unit,
    onDismissHideCategories: () -> Unit,
    onToggleCategoryHidden: (RoyalCategoryVisibilityItem) -> Unit,
    onClearWatchHistory: () -> Unit,
    onCycleDeviceType: () -> Unit,
    onStatusMessageShown: () -> Unit,
) {
    val context = LocalContext.current
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
    }

    LaunchedEffect(
        state.showParentPinDialog,
        state.showSubtitleDialog,
        state.showHideCategoriesDialog,
    ) {
        if (!state.showParentPinDialog && !state.showSubtitleDialog && !state.showHideCategoriesDialog) {
            withFrameNanos { }
            runCatching { firstFocus.requestFocus() }
        }
    }

    BackHandler(enabled = true) {
        when {
            state.showParentPinDialog -> onDismissParentPin()
            state.showSubtitleDialog -> onDismissSubtitleDialog()
            state.showHideCategoriesDialog -> onDismissHideCategories()
            else -> onBack()
        }
    }

    val enabledText = stringResource(string.feat_royal_settings_enabled)
    val disabledText = stringResource(string.feat_royal_settings_disabled)

    val rows = listOf(
        TvSettingActionRow(
            title = stringResource(string.feat_royal_home_change_playlist),
            value = state.activePlaylist?.title.orEmpty().ifBlank { "-" },
            onClick = onOpenChangePlaylist,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_parent_control),
            value = if (state.settings.parentControlEnabled) enabledText else disabledText,
            onClick = onOpenParentPin,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_language),
            value = state.settings.languageCode.uppercase(),
            onClick = onCycleLanguage,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_hide_categories),
            value = "${state.activePlaylist?.hiddenCategories?.size ?: 0}",
            onClick = onOpenHideCategories,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_stream_format),
            value = state.settings.streamFormat.label,
            onClick = onToggleStreamFormat,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_external_player),
            value = state.settings.externalPlayer.label,
            onClick = onToggleExternalPlayer,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_auto_refresh),
            value = if (state.settings.autoRefreshPlaylist) enabledText else disabledText,
            onClick = onToggleAutoRefresh,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_time_format),
            value = if (state.settings.use24HourTime) "24H" else "12H",
            onClick = onToggleTimeFormat,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_subtitle),
            value = "${state.settings.subtitleTextSizeSp}sp",
            onClick = onOpenSubtitleDialog,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_clear_history),
            value = "",
            onClick = onClearWatchHistory,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_device_type),
            value = state.settings.deviceFormFactor.name,
            onClick = onCycleDeviceType,
        ),
        TvSettingActionRow(
            title = stringResource(string.feat_royal_settings_update),
            value = "v${state.appVersion}",
            onClick = {
                val url = state.apkUpdateLink
                if (url.isNotBlank()) {
                    openExternalUrlSafely(context, url)
                } else {
                    Toast.makeText(context, "v${state.appVersion}", Toast.LENGTH_SHORT).show()
                }
            },
        ),
    )

    RoyalSplashBackdrop(
        useHomeBackground = true,
        applyDimScrim = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FocusFrame(
                            onClick = onBack,
                            shape = RoundedCornerShape(8.dp),
                            focusedBorderWidth = 2.dp,
                            focusedBorderColor = RoyalGoldColors.GoldBright,
                            semanticRole = Role.Button,
                            semanticsLabel = stringResource(string.feat_royal_live_back),
                        ) { focused ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (focused) RoyalGoldColors.GoldDeep else Color(0x66000000)),
                            ) {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                                    contentDescription = stringResource(string.feat_royal_live_back),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Text(
                            text = stringResource(string.feat_royal_settings_title),
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = TvFonts.Body,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = "${stringResource(string.feat_splash_mac_label)}: ${state.macAddress}   •   ${stringResource(string.feat_splash_device_key_label)}: ${state.deviceKey}",
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(rows) { index, row ->
                        FocusFrame(
                            onClick = row.onClick,
                            focusRequester = if (index == 0) firstFocus else null,
                            shape = RoundedCornerShape(10.dp),
                            focusedBorderWidth = 3.dp,
                            focusedBorderColor = RoyalGoldColors.GoldBright,
                            semanticRole = Role.Button,
                            semanticsLabel = row.title,
                            modifier = Modifier.fillMaxWidth(),
                        ) { focused ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (focused) RoyalGoldColors.GoldDeep else RoyalGoldColors.SurfaceCard)
                                    .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                            ) {
                                Text(
                                    text = row.title,
                                    color = RoyalGoldColors.TextIvory,
                                    fontFamily = TvFonts.Body,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (row.value.isNotBlank()) {
                                    Text(
                                        text = row.value,
                                        color = RoyalGoldColors.GoldBright,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.showParentPinDialog) {
                TvParentControlDialog(
                    enabled = state.settings.parentControlEnabled,
                    initialPin = state.settings.parentControlPin,
                    onSave = onSaveParentPin,
                    onDismiss = onDismissParentPin,
                )
            }

            if (state.showSubtitleDialog) {
                TvSubtitleSettingsDialog(
                    initialSize = state.settings.subtitleTextSizeSp,
                    initialTextColor = state.settings.subtitleTextColorHex,
                    initialBgColor = state.settings.subtitleBackgroundColorHex,
                    onSave = onSaveSubtitleStyle,
                    onDismiss = onDismissSubtitleDialog,
                )
            }

            if (state.showHideCategoriesDialog) {
                TvHideCategoriesDialog(
                    items = state.categories,
                    onToggle = onToggleCategoryHidden,
                    onDismiss = onDismissHideCategories,
                )
            }
        }
    }
}

@Composable
private fun TvParentControlDialog(
    enabled: Boolean,
    initialPin: String,
    onSave: (Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingEnabled by remember(enabled) { mutableStateOf(enabled) }
    var pin by remember(initialPin) { mutableStateOf(initialPin) }
    val saveFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { saveFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(440.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_parent_control),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            TvGoldActionButton(
                label = if (pendingEnabled) {
                    stringResource(string.feat_royal_settings_enabled)
                } else {
                    stringResource(string.feat_royal_settings_disabled)
                },
                onClick = { pendingEnabled = !pendingEnabled },
            )
            TvGoldTextField(
                label = stringResource(string.feat_royal_settings_pin_hint),
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                isPassword = true,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(pendingEnabled, pin) },
                    emphasized = true,
                    focusRequester = saveFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvSubtitleSettingsDialog(
    initialSize: Int,
    initialTextColor: String,
    initialBgColor: String,
    onSave: (Int, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val textColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_colors)
    val bgColors = stringArrayResource(id = RoyalFoundationR.array.royal_subtitle_background_colors)
    var sizeSp by remember(initialSize) { mutableIntStateOf(initialSize) }
    var textColorIdx by remember(initialTextColor) {
        mutableIntStateOf(textColors.indexOfFirst { it.equals(initialTextColor, ignoreCase = true) }.coerceAtLeast(0))
    }
    var bgColorIdx by remember(initialBgColor) {
        mutableIntStateOf(bgColors.indexOfFirst { it.equals(initialBgColor, ignoreCase = true) }.coerceAtLeast(0))
    }
    val okFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { okFocus.requestFocus() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(460.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_subtitle),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_size)}: ${sizeSp}sp",
                onClick = { sizeSp = if (sizeSp >= 30) 14 else sizeSp + 2 },
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_color)}: ${textColors[textColorIdx]}",
                onClick = { textColorIdx = (textColorIdx + 1) % textColors.size },
            )
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_settings_subtitle_bg)}: ${bgColors[bgColorIdx]}",
                onClick = { bgColorIdx = (bgColorIdx + 1) % bgColors.size },
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(sizeSp, textColors[textColorIdx], bgColors[bgColorIdx]) },
                    emphasized = true,
                    focusRequester = okFocus,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TvHideCategoriesDialog(
    items: List<RoyalCategoryVisibilityItem>,
    onToggle: (RoyalCategoryVisibilityItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { closeFocus.requestFocus() }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(480.dp)
                .height(420.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_hide_categories),
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(items) { _, item ->
                    FocusFrame(
                        onClick = { onToggle(item) },
                        shape = RoundedCornerShape(8.dp),
                        focusedBorderWidth = 2.dp,
                        focusedBorderColor = RoyalGoldColors.GoldBright,
                        semanticRole = Role.Button,
                        semanticsLabel = item.categoryName,
                        modifier = Modifier.fillMaxWidth(),
                    ) { focused ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (focused) RoyalGoldColors.GoldDeep else Color(0x44000000))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = item.categoryName,
                                color = RoyalGoldColors.TextIvory,
                                fontFamily = TvFonts.Body,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (item.hidden) "HIDDEN" else "VISIBLE",
                                color = if (item.hidden) RoyalGoldColors.GoldBright else RoyalGoldColors.TextMuted,
                                fontFamily = TvFonts.Body,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
            TvGoldActionButton(
                label = stringResource(string.feat_royal_live_ok),
                onClick = onDismiss,
                emphasized = true,
                focusRequester = closeFocus,
            )
        }
    }
}
