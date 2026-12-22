package com.m3u.tv.royal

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.tv.material3.Text
import com.m3u.business.channel.royal.RoyalLiveCategory
import com.m3u.business.channel.royal.RoyalLiveSortOption
import com.m3u.business.channel.royal.RoyalLiveUiState
import com.m3u.business.channel.royal.RoyalLiveViewMode
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.data.database.model.Channel
import com.m3u.i18n.R.string
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TvRoyalLiveScreen(
    state: RoyalLiveUiState,
    player: Player?,
    isPlaying: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectChannel: (Channel) -> Unit,
    onEnterFullscreen: () -> Unit,
    onExitFullscreen: () -> Unit,
    onToggleChannelsOnly: () -> Unit,
    onPlayNext: () -> Unit,
    onPlayPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleFavorite: (Channel?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenSortDialog: () -> Unit,
    onDismissSortDialog: () -> Unit,
    onApplySort: (RoyalLiveSortOption) -> Unit,
    onReleasePlayer: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenCatchUp: (Channel?) -> Unit = {},
) {
    DisposableEffect(Unit) {
        onDispose { onReleasePlayer() }
    }

    BackHandler(enabled = true) {
        when {
            state.showSortDialog -> onDismissSortDialog()
            state.mode == RoyalLiveViewMode.FULLSCREEN_PLAYER -> onExitFullscreen()
            state.mode == RoyalLiveViewMode.CHANNELS_ONLY -> onToggleChannelsOnly()
            else -> onNavigateHome()
        }
    }

    if (state.mode == RoyalLiveViewMode.FULLSCREEN_PLAYER) {
        TvRoyalFullscreenLivePlayer(
            channel = state.selectedChannel,
            programmeTitle = state.currentProgramme?.title.orEmpty(),
            player = player,
            isPlaying = isPlaying,
            onPlayPause = onTogglePlayPause,
            onNext = onPlayNext,
            onPrevious = onPlayPrevious,
            onRewind = { onSeekBy(-10_000L) },
            onFastForward = { onSeekBy(10_000L) },
            onToggleFavorite = { onToggleFavorite(state.selectedChannel) },
            onExitFullscreen = onExitFullscreen,
        )
        return
    }

    val firstCategoryFocus = remember { FocusRequester() }
    LaunchedEffect(state.categories.isNotEmpty(), state.mode) {
        if (state.categories.isNotEmpty() && !state.showSortDialog) {
            withFrameNanos { }
            runCatching { firstCategoryFocus.requestFocus() }
        }
    }

    val isChannelsOnly = state.mode == RoyalLiveViewMode.CHANNELS_ONLY

    RoyalSplashBackdrop(
        useHomeBackground = true,
        applyDimScrim = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top navigation bar matching activity_live.xml / activity_live_channel.xml (10% height)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 20.dp),
                ) {
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_live_home),
                        selected = false,
                        onClick = onNavigateHome,
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_live),
                        selected = true,
                        onClick = {
                            if (isChannelsOnly) onToggleChannelsOnly()
                        },
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_movies),
                        selected = false,
                        onClick = onNavigateMovies,
                    )
                    VerticalGoldDivider()
                    TvLiveTopTab(
                        label = stringResource(string.feat_royal_home_series),
                        selected = false,
                        onClick = onNavigateSeries,
                    )
                    VerticalGoldDivider()

                    // Search box matching ly_main_search (home_search_bg_gold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .width(220.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(10.dp))
                            .background(Color(0x33000000))
                            .padding(horizontal = 10.dp),
                    ) {
                        Image(
                            painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = RoyalGoldColors.TextIvory,
                                fontSize = 13.sp,
                                fontFamily = TvFonts.Body,
                            ),
                            cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (state.searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(string.feat_royal_live_search_hint),
                                            color = RoyalGoldColors.TextMuted,
                                            fontSize = 13.sp,
                                            fontFamily = TvFonts.Body,
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    RoyalCrownLogo(
                        useAlternateLogo = !isChannelsOnly,
                        modifier = Modifier
                            .width(120.dp)
                            .height(44.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(RoyalGoldColors.ButtonBorder),
                )

                // Main split content: 23% Categories | 27% Channels | 50% Preview+EPG (or 45% | 55% in channel-only mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    if (!isChannelsOnly) {
                        LazyColumn(
                            contentPadding = PaddingValues(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(0.23f)
                                .fillMaxHeight(),
                        ) {
                            itemsIndexed(
                                items = state.categories,
                                key = { _, item -> item.id },
                            ) { index, category ->
                                TvLiveCategoryRow(
                                    category = category,
                                    selected = category.id == state.selectedCategoryId,
                                    focusRequester = if (index == 0) firstCategoryFocus else null,
                                    onClick = { onSelectCategory(category.id) },
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(RoyalGoldColors.ButtonBorder),
                        )
                    }

                    // Channel list column
                    Box(
                        modifier = Modifier
                            .weight(if (isChannelsOnly) 0.45f else 0.27f)
                            .fillMaxHeight(),
                    ) {
                        if (state.channels.isEmpty()) {
                            Text(
                                text = stringResource(string.feat_royal_live_empty),
                                color = RoyalGoldColors.TextMuted,
                                fontFamily = TvFonts.Body,
                                fontSize = 15.sp,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                itemsIndexed(
                                    items = state.channels,
                                    key = { _, channel -> channel.id },
                                ) { index, channel ->
                                    TvLiveChannelRow(
                                        index = index + 1,
                                        channel = channel,
                                        selected = channel.id == state.selectedChannel?.id,
                                        focusRequester = if (isChannelsOnly && index == 0) firstCategoryFocus else null,
                                        onClick = { onSelectChannel(channel) },
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(RoyalGoldColors.ButtonBorder),
                    )

                    // Right pane: 60% Preview Player + 40% Channel Name, EPG, Action Buttons
                    Column(
                        modifier = Modifier
                            .weight(if (isChannelsOnly) 0.55f else 0.50f)
                            .fillMaxHeight(),
                    ) {
                        // Preview player surface (ly_surface)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.6f)
                                .background(Color.Black)
                                .clickable { onEnterFullscreen() },
                        ) {
                            if (player != null && state.selectedChannel != null) {
                                PlayerSurface(
                                    player = player,
                                    surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            state.selectedChannel?.let { channel ->
                                val number = state.channels.indexOfFirst { it.id == channel.id } + 1
                                if (number > 0) {
                                    Text(
                                        text = "#$number",
                                        color = RoyalGoldColors.GoldBright,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp),
                                    )
                                }
                            }
                        }

                        // Channel name + EPG + Bottom action buttons (btn_catch_up, btn_fav, btn_search/sort)
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.4f)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = state.selectedChannel?.title ?: state.playlistTitle,
                                    color = RoyalGoldColors.TextIvory,
                                    fontFamily = TvFonts.Body,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                val programme = state.currentProgramme
                                if (programme != null) {
                                    Text(
                                        text = "${formatEpgTime(programme.start)} - ${formatEpgTime(programme.end)}  ${programme.title}",
                                        color = RoyalGoldColors.GoldBright,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = stringResource(string.feat_royal_live_no_epg),
                                        color = RoyalGoldColors.TextMuted,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 13.sp,
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_catch_up),
                                    onClick = { onOpenCatchUp(state.selectedChannel) },
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_fullscreen),
                                    onClick = onEnterFullscreen,
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_channels_mode),
                                    onClick = onToggleChannelsOnly,
                                )
                                TvLiveSmallActionButton(
                                    label = if (state.selectedChannel?.favourite == true) {
                                        stringResource(string.feat_royal_live_remove_fav)
                                    } else {
                                        stringResource(string.feat_royal_live_add_fav)
                                    },
                                    onClick = { onToggleFavorite(state.selectedChannel) },
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_live_sort),
                                    onClick = onOpenSortDialog,
                                )
                                TvLiveSmallActionButton(
                                    label = stringResource(string.feat_royal_search_title),
                                    onClick = onOpenSearch,
                                )
                            }
                        }
                    }
                }
            }

            if (state.showSortDialog) {
                TvRoyalLiveSortDialog(
                    currentOption = state.sortOption,
                    onApply = onApplySort,
                    onDismiss = onDismissSortDialog,
                )
            }
        }
    }
}

@Composable
private fun TvRoyalFullscreenLivePlayer(
    channel: Channel?,
    programmeTitle: String,
    player: Player?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRewind: () -> Unit,
    onFastForward: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExitFullscreen: () -> Unit,
) {
    val playPauseFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { playPauseFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (player != null) {
            PlayerSurface(
                player = player,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Top info bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color(0x99000000))
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            Column {
                Text(
                    text = channel?.title.orEmpty(),
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (programmeTitle.isNotBlank()) {
                    Text(
                        text = programmeTitle,
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                    )
                }
            }
            RoyalCrownLogo(
                useAlternateLogo = true,
                modifier = Modifier
                    .width(96.dp)
                    .height(36.dp),
            )
        }

        // Center controls matching exo_styled_player_control_view.xml
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x99000000))
                .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            TvExoControlIcon(
                iconRes = RoyalFoundationR.drawable.ic_previous,
                contentDescription = "Previous",
                onClick = onPrevious,
            )
            TvExoControlIcon(
                iconRes = RoyalFoundationR.drawable.ic_rewind_30,
                contentDescription = "Rewind",
                onClick = onRewind,
            )
            TvExoControlIcon(
                iconRes = if (isPlaying) RoyalFoundationR.drawable.ic_pause else RoyalFoundationR.drawable.ic_play,
                contentDescription = "Play or Pause",
                focusRequester = playPauseFocus,
                onClick = onPlayPause,
            )
            TvExoControlIcon(
                iconRes = RoyalFoundationR.drawable.ic_reply_10,
                contentDescription = "Forward",
                onClick = onFastForward,
            )
            TvExoControlIcon(
                iconRes = RoyalFoundationR.drawable.ic_next,
                contentDescription = "Next",
                onClick = onNext,
            )
        }

        // Bottom bar matching exo_bottom_bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xB3000000))
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.live_blink),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(string.feat_royal_home_live),
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Body,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvExoControlIcon(
                    iconRes = if (channel?.favourite == true) {
                        RoyalFoundationR.drawable.ic_star_selected
                    } else {
                        RoyalFoundationR.drawable.ic_star
                    },
                    contentDescription = "Favorite",
                    onClick = onToggleFavorite,
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.image_audio,
                    contentDescription = "Audio",
                    onClick = { },
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.image_subtitle,
                    contentDescription = "Subtitles",
                    onClick = { },
                )
                TvExoControlIcon(
                    iconRes = RoyalFoundationR.drawable.image_resolution,
                    contentDescription = "Resolution",
                    onClick = { },
                )
                TvLiveSmallActionButton(
                    label = stringResource(string.feat_royal_live_back),
                    onClick = onExitFullscreen,
                )
            }
        }
    }
}

@Composable
private fun TvExoControlIcon(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    FocusFrame(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(10.dp),
        focusedBorderWidth = 3.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = contentDescription,
    ) { focused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (focused) RoyalGoldColors.GoldDeep else Color(0x66000000)),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun TvLiveTopTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        focusedBorderWidth = 2.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
    ) { focused ->
        Text(
            text = label,
            color = when {
                focused -> RoyalGoldColors.TextIvory
                selected -> RoyalGoldColors.GoldBright
                else -> RoyalGoldColors.TextMuted
            },
            fontFamily = TvFonts.Body,
            fontSize = 15.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (focused) RoyalGoldColors.GoldDeep else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun VerticalGoldDivider() {
    Box(
        modifier = Modifier
            .width(1.5.dp)
            .height(22.dp)
            .background(RoyalGoldColors.ButtonBorder),
    )
}

@Composable
private fun TvLiveCategoryRow(
    category: RoyalLiveCategory,
    selected: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    FocusFrame(
        onClick = onClick,
        selected = selected,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(6.dp),
        focusedBorderWidth = 2.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = category.title,
        modifier = Modifier.fillMaxWidth(),
    ) { focused ->
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(
                    when {
                        focused -> RoyalGoldColors.GoldDeep
                        selected -> Color(0x66704E0F)
                        else -> Color(0x44000000)
                    },
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = category.title,
                color = if (focused || selected) RoyalGoldColors.TextIvory else RoyalGoldColors.TextMuted,
                fontFamily = TvFonts.Body,
                fontSize = 14.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${category.count}",
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun TvLiveChannelRow(
    index: Int,
    channel: Channel,
    selected: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    FocusFrame(
        onClick = onClick,
        selected = selected,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(6.dp),
        focusedBorderWidth = 2.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = channel.title,
        modifier = Modifier.fillMaxWidth(),
    ) { focused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(
                    when {
                        focused -> RoyalGoldColors.GoldDeep
                        selected -> Color(0x66704E0F)
                        else -> Color(0x44000000)
                    },
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Text(
                text = "$index",
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(30.dp),
            )
            Text(
                text = channel.title,
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 14.sp,
                fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (channel.favourite) {
                Image(
                    painter = painterResource(id = RoyalFoundationR.drawable.live_fav_icon),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TvLiveSmallActionButton(
    label: String,
    onClick: () -> Unit,
) {
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        focusedBorderWidth = 2.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
    ) { focused ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (focused) RoyalGoldColors.GoldPrimary else RoyalGoldColors.GoldDeep)
                .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = label,
                color = if (focused) RoyalGoldColors.ObsidianBg else RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TvRoyalLiveSortDialog(
    currentOption: RoyalLiveSortOption,
    onApply: (RoyalLiveSortOption) -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingOption by remember(currentOption) { mutableStateOf(currentOption) }
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { firstFocus.requestFocus() }
    }

    val options = listOf(
        RoyalLiveSortOption.DEFAULT to stringResource(string.feat_royal_live_sort_default),
        RoyalLiveSortOption.A_TO_Z to stringResource(string.feat_royal_live_sort_az),
        RoyalLiveSortOption.Z_TO_A to stringResource(string.feat_royal_live_sort_za),
        RoyalLiveSortOption.FAVORITES_FIRST to stringResource(string.feat_royal_live_sort_fav),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalGoldColors.Black50),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .width(420.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(18.dp),
        ) {
            Text(
                text = stringResource(string.feat_royal_live_sort_title),
                color = RoyalGoldColors.TextMuted,
                fontFamily = TvFonts.Body,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RoyalGoldColors.ButtonBorder),
            )
            options.forEachIndexed { index, (option, label) ->
                val selected = option == pendingOption
                FocusFrame(
                    onClick = { pendingOption = option },
                    selected = selected,
                    focusRequester = if (index == 0) firstFocus else null,
                    shape = RoundedCornerShape(8.dp),
                    focusedBorderWidth = 2.dp,
                    focusedBorderColor = RoyalGoldColors.GoldBright,
                    semanticRole = Role.Button,
                    semanticsLabel = label,
                    modifier = Modifier.fillMaxWidth(),
                ) { focused ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (focused || selected) RoyalGoldColors.GoldDeep else Color.Transparent)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = label,
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = TvFonts.Body,
                            fontSize = 15.sp,
                        )
                        if (selected) {
                            Text(
                                text = "●",
                                color = RoyalGoldColors.GoldBright,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvLiveSmallActionButton(
                    label = stringResource(string.feat_royal_live_ok),
                    onClick = { onApply(pendingOption) },
                )
                TvLiveSmallActionButton(
                    label = stringResource(string.feat_royal_live_cancel),
                    onClick = onDismiss,
                )
            }
        }
    }
}

private fun formatEpgTime(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
