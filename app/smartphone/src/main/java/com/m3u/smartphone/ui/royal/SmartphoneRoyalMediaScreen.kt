package com.m3u.smartphone.ui.royal

import android.content.Intent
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.media3.common.Player as Media3Player
import coil.compose.AsyncImage
import com.m3u.business.channel.royal.RoyalMediaUiState
import com.m3u.business.channel.royal.RoyalVodKind
import com.m3u.business.channel.royal.RoyalVodStage
import com.m3u.business.channel.royal.RoyalVodTrackOption
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalCrownLogo
import com.m3u.core.foundation.royal.ui.RoyalGifLoader
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.data.database.model.Channel
import com.m3u.data.parser.xtream.XtreamEpisodeInfo
import com.m3u.i18n.R.string
import com.m3u.smartphone.ui.material.components.Player
import com.m3u.smartphone.ui.material.components.rememberPlayerState

@Composable
fun SmartphoneRoyalMediaScreen(
    state: RoyalMediaUiState,
    player: Media3Player?,
    isPlaying: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateLive: () -> Unit,
    onSwitchKind: (RoyalVodKind) -> Unit,
    onOpenSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenInfo: (Channel) -> Unit,
    onOpenSeasons: () -> Unit,
    onPlayMovie: (Boolean) -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
    onNextEpisode: () -> Unit,
    onPrevEpisode: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenTrackDialog: () -> Unit,
    onDismissTrackDialog: () -> Unit,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNavigateBackStage: () -> Boolean,
    onReleasePlayer: () -> Unit,
) {
    DisposableEffect(Unit) {
        onDispose { onReleasePlayer() }
    }

    BackHandler(enabled = true) {
        if (!onNavigateBackStage()) {
            onNavigateHome()
        }
    }

    when (state.stage) {
        RoyalVodStage.BROWSE -> MobileVodBrowseStage(
            state = state,
            onNavigateHome = onNavigateHome,
            onNavigateLive = onNavigateLive,
            onSwitchKind = onSwitchKind,
            onOpenSearch = onOpenSearch,
            onSelectCategory = onSelectCategory,
            onSearchQueryChange = onSearchQueryChange,
            onCycleSort = onCycleSort,
            onOpenInfo = onOpenInfo,
        )

        RoyalVodStage.INFO -> MobileVodInfoStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlay = { onPlayMovie(false) },
            onResume = { onPlayMovie(true) },
            onOpenSeasons = onOpenSeasons,
            onToggleFavorite = onToggleFavorite,
        )

        RoyalVodStage.SEASONS -> MobileSeriesSeasonsStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlayEpisode = onPlayEpisode,
        )

        RoyalVodStage.PLAYER -> MobileVodPlayerStage(
            state = state,
            player = player,
            isPlaying = isPlaying,
            onPlayPause = onTogglePlayPause,
            onRewind = { onSeekBy(-10_000L) },
            onForward = { onSeekBy(10_000L) },
            onNextEpisode = onNextEpisode,
            onPrevEpisode = onPrevEpisode,
            onCycleSpeed = onCycleSpeed,
            onOpenTrackDialog = onOpenTrackDialog,
            onDismissTrackDialog = onDismissTrackDialog,
            onSelectTrack = onSelectTrack,
            onDisableSubtitles = onDisableSubtitles,
            onToggleFavorite = onToggleFavorite,
            onExitPlayer = { onNavigateBackStage() },
        )
    }
}

@Composable
private fun MobileVodBrowseStage(
    state: RoyalMediaUiState,
    onNavigateHome: () -> Unit,
    onNavigateLive: () -> Unit,
    onSwitchKind: (RoyalVodKind) -> Unit,
    onOpenSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCycleSort: () -> Unit,
    onOpenInfo: (Channel) -> Unit,
) {
    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .padding(horizontal = 12.dp),
            ) {
                MobileVodTab(stringResource(string.feat_royal_live_home), false, onNavigateHome)
                MobileVodTab(stringResource(string.feat_royal_home_live), false, onNavigateLive)
                MobileVodTab(
                    stringResource(string.feat_royal_home_movies),
                    state.kind == RoyalVodKind.MOVIE,
                ) { onSwitchKind(RoyalVodKind.MOVIE) }
                MobileVodTab(
                    stringResource(string.feat_royal_home_series),
                    state.kind == RoyalVodKind.SERIES,
                ) { onSwitchKind(RoyalVodKind.SERIES) }
                MobileVodTab(stringResource(string.feat_royal_search_title), false, onOpenSearch)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .width(150.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                        .background(Color(0x33000000))
                        .padding(horizontal = 8.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                    )
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = RoyalGoldColors.TextIvory, fontSize = 11.sp),
                        cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                        modifier = Modifier.weight(1f),
                    )
                }

                MobileVodTab(stringResource(string.feat_royal_live_sort), false, onCycleSort)
                Spacer(modifier = Modifier.weight(1f))
                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(82.dp)
                        .height(30.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(RoyalGoldColors.ButtonBorder),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(0.25f)
                        .fillMaxHeight(),
                ) {
                    items(state.categories, key = { it.id }) { cat ->
                        val selected = cat.id == state.selectedCategoryId
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) Color(0x88704E0F) else Color(0x44000000))
                                .clickable { onSelectCategory(cat.id) }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = cat.title,
                                color = if (selected) RoyalGoldColors.TextIvory else RoyalGoldColors.TextMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${cat.count}",
                                color = RoyalGoldColors.GoldBright,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .fillMaxHeight()
                        .background(RoyalGoldColors.ButtonBorder),
                )

                Box(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                ) {
                    if (state.items.isEmpty()) {
                        Text(
                            text = if (state.kind == RoyalVodKind.MOVIE) {
                                stringResource(string.feat_royal_vod_empty_movies)
                            } else {
                                stringResource(string.feat_royal_vod_empty_series)
                            },
                            color = RoyalGoldColors.TextMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 116.dp),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(166.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(RoyalGoldColors.SurfaceCard)
                                        .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                                        .clickable { onOpenInfo(item) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .background(Color.Black),
                                    ) {
                                        if (!item.cover.isNullOrBlank()) {
                                            AsyncImage(
                                                model = item.cover,
                                                contentDescription = item.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Image(
                                                painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                                                contentDescription = item.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.title,
                                        color = RoyalGoldColors.TextIvory,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileVodInfoStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onResume: () -> Unit,
    onOpenSeasons: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val item = state.selectedItem ?: return

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(230.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(10.dp))
                    .background(Color.Black),
            ) {
                if (!item.cover.isNullOrBlank()) {
                    AsyncImage(
                        model = item.cover,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.def_image),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.title,
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.category.ifBlank { "-" },
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 13.sp,
                )
                if (state.kind == RoyalVodKind.SERIES) {
                    val episodesError = state.episodesError
                    Text(
                        text = when {
                            state.isLoadingEpisodes -> stringResource(string.feat_royal_vod_loading_episodes)
                            state.episodes.isNotEmpty() -> "${state.episodes.size} episodes"
                            !episodesError.isNullOrBlank() -> episodesError
                            else -> stringResource(string.feat_royal_vod_empty_episodes)
                        },
                        color = RoyalGoldColors.TextMuted,
                        fontSize = 12.sp,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.kind == RoyalVodKind.MOVIE) {
                        MobileVodActionPill(stringResource(string.feat_royal_vod_play), onPlay)
                        if (state.resumePositionMs > 5_000L) {
                            MobileVodActionPill(stringResource(string.feat_royal_vod_resume), onResume)
                        }
                        MobileVodActionPill(stringResource(string.feat_royal_vod_external)) {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(item.url.toUri(), "video/*")
                                }
                                context.startActivity(intent)
                            }
                        }
                    } else {
                        MobileVodActionPill(stringResource(string.feat_royal_vod_episodes), onOpenSeasons)
                    }
                    MobileVodActionPill(
                        if (item.favourite) {
                            stringResource(string.feat_royal_live_remove_fav)
                        } else {
                            stringResource(string.feat_royal_live_add_fav)
                        },
                        onToggleFavorite,
                    )
                    MobileVodActionPill(stringResource(string.feat_royal_live_back), onBack)
                }
            }
        }
    }
}

@Composable
private fun MobileSeriesSeasonsStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
) {
    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MobileVodActionPill(stringResource(string.feat_royal_live_back), onBack)
                Text(
                    text = state.selectedItem?.title.orEmpty(),
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            when {
                state.isLoadingEpisodes -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        RoyalGifLoader(modifier = Modifier.size(36.dp))
                    }
                }

                state.episodes.isEmpty() -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = state.episodesError ?: stringResource(string.feat_royal_vod_empty_episodes),
                            color = RoyalGoldColors.TextMuted,
                            fontSize = 13.sp,
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(state.episodes) { index, episode ->
                            val epLabel = listOfNotNull(
                                episode.episodeNum?.takeIf(String::isNotBlank)?.let { "E$it" },
                                episode.title?.takeIf(String::isNotBlank),
                            ).joinToString(" • ").ifBlank { "Episode ${index + 1}" }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoyalGoldColors.SurfaceCard)
                                    .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                                    .clickable { onPlayEpisode(episode) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = epLabel,
                                    color = RoyalGoldColors.TextIvory,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Image(
                                    painter = painterResource(id = RoyalFoundationR.drawable.ic_play),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileVodPlayerStage(
    state: RoyalMediaUiState,
    player: Media3Player?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onRewind: () -> Unit,
    onForward: () -> Unit,
    onNextEpisode: () -> Unit,
    onPrevEpisode: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenTrackDialog: () -> Unit,
    onDismissTrackDialog: () -> Unit,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExitPlayer: () -> Unit,
) {
    var controlsVisible by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { controlsVisible = !controlsVisible },
    ) {
        if (player != null) {
            val playerState = rememberPlayerState(player = player)
            Player(
                state = playerState,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (controlsVisible) {
            val headerTitle = state.activeEpisode?.title?.takeIf(String::isNotBlank)
                ?: state.selectedItem?.title.orEmpty()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0x99000000))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = headerTitle,
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${state.playbackSpeed}x",
                    color = RoyalGoldColors.GoldBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xB3000000))
                    .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                if (state.kind == RoyalVodKind.SERIES) {
                    MobileVodActionPill("Prev", onPrevEpisode)
                }
                MobileVodActionPill("-10s", onRewind)
                MobileVodActionPill(if (isPlaying) "Pause" else "Play", onPlayPause)
                MobileVodActionPill("+10s", onForward)
                if (state.kind == RoyalVodKind.SERIES) {
                    MobileVodActionPill("Next", onNextEpisode)
                }
                MobileVodActionPill("${state.playbackSpeed}x", onCycleSpeed)
                MobileVodActionPill(stringResource(string.feat_royal_vod_subtitle_track), onOpenTrackDialog)
                MobileVodActionPill(if (state.selectedItem?.favourite == true) "★" else "☆", onToggleFavorite)
                MobileVodActionPill(stringResource(string.feat_royal_live_back), onExitPlayer)
            }
        }

        if (state.showTrackDialog) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(RoyalGoldColors.Black50)
                    .clickable(onClick = onDismissTrackDialog),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .width(340.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                        .clickable(enabled = false) { }
                        .padding(14.dp),
                ) {
                    Text(
                        text = "${stringResource(string.feat_royal_vod_audio_track)} / ${stringResource(string.feat_royal_vod_subtitle_track)}",
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    state.audioTracks.take(4).forEach { track ->
                        MobileVodActionPill(track.label) { onSelectTrack(track) }
                    }
                    MobileVodActionPill(
                        "${stringResource(string.feat_royal_vod_subtitle_track)}: ${stringResource(string.feat_royal_vod_off)}",
                        onDisableSubtitles,
                    )
                    state.subtitleTracks.take(4).forEach { track ->
                        MobileVodActionPill(track.label) { onSelectTrack(track) }
                    }
                    MobileVodActionPill(stringResource(string.feat_royal_live_cancel), onDismissTrackDialog)
                }
            }
        }
    }
}

@Composable
private fun MobileVodTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        color = if (selected) RoyalGoldColors.GoldBright else RoyalGoldColors.TextMuted,
        fontSize = 12.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    )
}

@Composable
private fun MobileVodActionPill(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RoyalGoldColors.GoldDeep)
            .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = RoyalGoldColors.TextIvory,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
