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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.business.playlist.configuration.royal.RoyalCategoryVisibilityItem
import com.m3u.business.playlist.configuration.royal.RoyalSettingsUiState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.core.foundation.royal.ui.openExternalUrlSafely
import com.m3u.i18n.R.string

private data class MobileSettingRow(
    val title: String,
    val value: String,
    val onClick: () -> Unit,
)

@Composable
fun SmartphoneRoyalSettingsScreen(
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

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        onStatusMessageShown()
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
        MobileSettingRow(
            title = stringResource(string.feat_royal_home_change_playlist),
            value = state.activePlaylist?.title.orEmpty().ifBlank { "-" },
            onClick = onOpenChangePlaylist,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_parent_control),
            value = if (state.settings.parentControlEnabled) enabledText else disabledText,
            onClick = onOpenParentPin,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_language),
            value = state.settings.languageCode.uppercase(),
            onClick = onCycleLanguage,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_hide_categories),
            value = "${state.activePlaylist?.hiddenCategories?.size ?: 0}",
            onClick = onOpenHideCategories,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_stream_format),
            value = state.settings.streamFormat.label,
            onClick = onToggleStreamFormat,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_external_player),
            value = state.settings.externalPlayer.label,
            onClick = onToggleExternalPlayer,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_auto_refresh),
            value = if (state.settings.autoRefreshPlaylist) enabledText else disabledText,
            onClick = onToggleAutoRefresh,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_time_format),
            value = if (state.settings.use24HourTime) "24H" else "12H",
            onClick = onToggleTimeFormat,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_subtitle),
            value = "${state.settings.subtitleTextSizeSp}sp",
            onClick = onOpenSubtitleDialog,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_clear_history),
            value = "",
            onClick = onClearWatchHistory,
        ),
        MobileSettingRow(
            title = stringResource(string.feat_royal_settings_device_type),
            value = state.settings.deviceFormFactor.name,
            onClick = onCycleDeviceType,
        ),
        MobileSettingRow(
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

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x66000000))
                                .clickable(onClick = onBack),
                        ) {
                            Image(
                                painter = painterResource(id = RoyalFoundationR.drawable.image_back_icon),
                                contentDescription = stringResource(string.feat_royal_live_back),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = stringResource(string.feat_royal_settings_title),
                            color = RoyalGoldColors.TextIvory,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "${state.macAddress} • ${state.deviceKey}",
                        color = RoyalGoldColors.GoldBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(rows) { row ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoyalGoldColors.SurfaceCard)
                                .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                                .clickable(onClick = row.onClick)
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                        ) {
                            Text(
                                text = row.title,
                                color = RoyalGoldColors.TextIvory,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (row.value.isNotBlank()) {
                                Text(
                                    text = row.value,
                                    color = RoyalGoldColors.GoldBright,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }

            if (state.showParentPinDialog) {
                MobileParentPinDialog(
                    enabled = state.settings.parentControlEnabled,
                    initialPin = state.settings.parentControlPin,
                    onSave = onSaveParentPin,
                    onDismiss = onDismissParentPin,
                )
            }

            if (state.showSubtitleDialog) {
                MobileSubtitleSettingsDialog(
                    initialSize = state.settings.subtitleTextSizeSp,
                    initialTextColor = state.settings.subtitleTextColorHex,
                    initialBgColor = state.settings.subtitleBackgroundColorHex,
                    onSave = onSaveSubtitleStyle,
                    onDismiss = onDismissSubtitleDialog,
                )
            }

            if (state.showHideCategoriesDialog) {
                MobileHideCategoriesDialog(
                    items = state.categories,
                    onToggle = onToggleCategoryHidden,
                    onDismiss = onDismissHideCategories,
                )
            }
        }
    }
}

@Composable
private fun MobileParentPinDialog(
    enabled: Boolean,
    initialPin: String,
    onSave: (Boolean, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingEnabled by remember(enabled) { mutableStateOf(enabled) }
    var pin by remember(initialPin) { mutableStateOf(initialPin) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(340.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .clickable(enabled = false) { }
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_parent_control),
                color = RoyalGoldColors.TextIvory,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            MobileDialogActionChip(
                label = if (pendingEnabled) {
                    stringResource(string.feat_royal_settings_enabled)
                } else {
                    stringResource(string.feat_royal_settings_disabled)
                },
                onClick = { pendingEnabled = !pendingEnabled },
            )
            BasicTextField(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                textStyle = TextStyle(color = RoyalGoldColors.TextIvory, fontSize = 14.sp),
                cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x44000000))
                    .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                    .padding(10.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MobileDialogActionChip(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(pendingEnabled, pin) },
                    modifier = Modifier.weight(1f),
                )
                MobileDialogActionChip(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MobileSubtitleSettingsDialog(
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

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50)
            .clickable(onClick = onDismiss),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .clickable(enabled = false) { }
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_subtitle),
                color = RoyalGoldColors.TextIvory,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            MobileDialogActionChip(
                label = "${stringResource(string.feat_royal_settings_subtitle_size)}: ${sizeSp}sp",
                onClick = { sizeSp = if (sizeSp >= 30) 14 else sizeSp + 2 },
            )
            MobileDialogActionChip(
                label = "${stringResource(string.feat_royal_settings_subtitle_color)}: ${textColors[textColorIdx]}",
                onClick = { textColorIdx = (textColorIdx + 1) % textColors.size },
            )
            MobileDialogActionChip(
                label = "${stringResource(string.feat_royal_settings_subtitle_bg)}: ${bgColors[bgColorIdx]}",
                onClick = { bgColorIdx = (bgColorIdx + 1) % bgColors.size },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MobileDialogActionChip(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onSave(sizeSp, textColors[textColorIdx], bgColors[bgColorIdx]) },
                    modifier = Modifier.weight(1f),
                )
                MobileDialogActionChip(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MobileHideCategoriesDialog(
    items: List<RoyalCategoryVisibilityItem>,
    onToggle: (RoyalCategoryVisibilityItem) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(380.dp)
                .height(300.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .clickable(enabled = false) { }
                .padding(14.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_settings_hide_categories),
                color = RoyalGoldColors.TextIvory,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(items) { item ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x44000000))
                            .clickable { onToggle(item) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = item.categoryName,
                            color = RoyalGoldColors.TextIvory,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = if (item.hidden) "HIDDEN" else "VISIBLE",
                            color = if (item.hidden) RoyalGoldColors.GoldBright else RoyalGoldColors.TextMuted,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            MobileDialogActionChip(
                label = stringResource(string.feat_royal_live_ok),
                onClick = onDismiss,
            )
        }
    }
}

@Composable
private fun MobileDialogActionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(RoyalGoldColors.GoldDeep)
            .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = RoyalGoldColors.TextIvory,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
