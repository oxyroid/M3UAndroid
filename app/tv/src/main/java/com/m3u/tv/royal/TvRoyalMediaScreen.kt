package com.m3u.tv.royal

import android.content.Intent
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.tv.material3.Text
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
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts

@Composable
fun TvRoyalMediaScreen(
    state: RoyalMediaUiState,
    player: Player?,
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
        RoyalVodStage.BROWSE -> TvVodBrowseStage(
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

        RoyalVodStage.INFO -> TvVodInfoStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlay = { onPlayMovie(false) },
            onResume = { onPlayMovie(true) },
            onOpenSeasons = onOpenSeasons,
            onToggleFavorite = onToggleFavorite,
        )

        RoyalVodStage.SEASONS -> TvSeriesSeasonsStage(
            state = state,
            onBack = { onNavigateBackStage() },
            onPlayEpisode = onPlayEpisode,
        )

        RoyalVodStage.PLAYER -> TvVodPlayerStage(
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
private fun TvVodBrowseStage(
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
    val firstCategoryFocus = remember { FocusRequester() }
    LaunchedEffect(state.categories.isNotEmpty(), state.kind) {
        if (state.categories.isNotEmpty()) {
            withFrameNanos { }
            runCatching { firstCategoryFocus.requestFocus() }
        }
    }

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50),
        ) {
            // Top bar matching activity_movie.xml / activity_series.xml
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 20.dp),
            ) {
                TvVodNavTab(stringResource(string.feat_royal_live_home), false, onNavigateHome)
                TvVodNavTab(stringResource(string.feat_royal_home_live), false, onNavigateLive)
                TvVodNavTab(
                    label = stringResource(string.feat_royal_home_movies),
                    selected = state.kind == RoyalVodKind.MOVIE,
                    onClick = { onSwitchKind(RoyalVodKind.MOVIE) },
                )
                TvVodNavTab(
                    label = stringResource(string.feat_royal_home_series),
                    selected = state.kind == RoyalVodKind.SERIES,
                    onClick = { onSwitchKind(RoyalVodKind.SERIES) },
                )
                TvVodNavTab(stringResource(string.feat_royal_search_title), false, onOpenSearch)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .width(200.dp)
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
                        textStyle = TextStyle(color = RoyalGoldColors.TextIvory, fontSize = 13.sp, fontFamily = TvFonts.Body),
                        cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                        modifier = Modifier.weight(1f),
                    )
                }

                TvVodNavTab("${stringResource(string.feat_royal_live_sort)}: ${state.sortOption.name}", false, onCycleSort)

                Spacer(modifier = Modifier.weight(1f))

                RoyalCrownLogo(
                    useAlternateLogo = true,
                    modifier = Modifier
                        .width(110.dp)
                        .height(40.dp),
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
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(0.24f)
                        .fillMaxHeight(),
                ) {
                    itemsIndexed(state.categories, key = { _, c -> c.id }) { index, cat ->
                        val selected = cat.id == state.selectedCategoryId
                        FocusFrame(
                            onClick = { onSelectCategory(cat.id) },
                            selected = selected,
                            focusRequester = if (index == 0) firstCategoryFocus else null,
                            shape = RoundedCornerShape(6.dp),
                            focusedBorderWidth = 2.dp,
                            focusedBorderColor = RoyalGoldColors.GoldBright,
                            semanticRole = Role.Button,
                            semanticsLabel = cat.title,
                            modifier = Modifier.fillMaxWidth(),
                        ) { focused ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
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
                                    text = cat.title,
                                    color = RoyalGoldColors.TextIvory,
                                    fontFamily = TvFonts.Body,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${cat.count}",
                                    color = RoyalGoldColors.GoldBright,
                                    fontFamily = TvFonts.Body,
                                    fontSize = 12.sp,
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

                Box(
                    modifier = Modifier
                        .weight(0.76f)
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
                            fontFamily = TvFonts.Body,
                            fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(state.items, key = { _, item -> item.id }) { _, item ->
                                FocusFrame(
                                    onClick = { onOpenInfo(item) },
                                    shape = RoundedCornerShape(10.dp),
                                    focusedBorderWidth = 3.dp,
                                    focusedBorderColor = RoyalGoldColors.GoldBright,
                                    semanticRole = Role.Button,
                                    semanticsLabel = item.title,
                                ) { focused ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(212.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (focused) RoyalGoldColors.GoldDeep else RoyalGoldColors.SurfaceCard)
                                            .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(10.dp)),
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
                                            fontFamily = TvFonts.Body,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(8.dp),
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
}

@Composable
private fun TvVodInfoStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onResume: () -> Unit,
    onOpenSeasons: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val item = state.selectedItem ?: return
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(item.id) {
        withFrameNanos { }
        runCatching { playFocus.requestFocus() }
    }

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(28.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(230.dp)
                    .height(330.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.title,
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.category.ifBlank { "-" },
                    color = RoyalGoldColors.GoldBright,
                    fontFamily = TvFonts.Body,
                    fontSize = 15.sp,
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
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.kind == RoyalVodKind.MOVIE) {
                        TvGoldActionButton(
                            label = stringResource(string.feat_royal_vod_play),
                            onClick = onPlay,
                            emphasized = true,
                            focusRequester = playFocus,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.resumePositionMs > 5_000L) {
                            TvGoldActionButton(
                                label = stringResource(string.feat_royal_vod_resume),
                                onClick = onResume,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        TvGoldActionButton(
                            label = stringResource(string.feat_royal_vod_external),
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(item.url.toUri(), "video/*")
                                    }
                                    context.startActivity(intent)
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        TvGoldActionButton(
                            label = stringResource(string.feat_royal_vod_episodes),
                            onClick = onOpenSeasons,
                            emphasized = true,
                            focusRequester = playFocus,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    TvGoldActionButton(
                        label = if (item.favourite) {
                            stringResource(string.feat_royal_live_remove_fav)
                        } else {
                            stringResource(string.feat_royal_live_add_fav)
                        },
                        onClick = onToggleFavorite,
                        modifier = Modifier.weight(1f),
                    )
                    TvGoldActionButton(
                        label = stringResource(string.feat_royal_live_back),
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TvSeriesSeasonsStage(
    state: RoyalMediaUiState,
    onBack: () -> Unit,
    onPlayEpisode: (XtreamEpisodeInfo) -> Unit,
) {
    val firstEpFocus = remember { FocusRequester() }
    LaunchedEffect(state.episodes.isNotEmpty()) {
        if (state.episodes.isNotEmpty()) {
            withFrameNanos { }
            runCatching { firstEpFocus.requestFocus() }
        }
    }

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TvVodNavTab(stringResource(string.feat_royal_live_back), false, onBack)
                Text(
                    text = state.selectedItem?.title.orEmpty(),
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                state.isLoadingEpisodes -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        RoyalGifLoader(modifier = Modifier.size(48.dp))
                    }
                }

                state.episodes.isEmpty() -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = state.episodesError ?: stringResource(string.feat_royal_vod_empty_episodes),
                            color = RoyalGoldColors.TextMuted,
                            fontFamily = TvFonts.Body,
                            fontSize = 16.sp,
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(state.episodes) { index, episode ->
                            val epLabel = listOfNotNull(
                                episode.episodeNum?.takeIf(String::isNotBlank)?.let { "E$it" },
                                episode.title?.takeIf(String::isNotBlank),
                            ).joinToString(" • ").ifBlank { "Episode ${index + 1}" }
                            FocusFrame(
                                onClick = { onPlayEpisode(episode) },
                                focusRequester = if (index == 0) firstEpFocus else null,
                                shape = RoundedCornerShape(8.dp),
                                focusedBorderWidth = 2.dp,
                                focusedBorderColor = RoyalGoldColors.GoldBright,
                                semanticRole = Role.Button,
                                semanticsLabel = epLabel,
                                modifier = Modifier.fillMaxWidth(),
                            ) { focused ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (focused) RoyalGoldColors.GoldDeep else RoyalGoldColors.SurfaceCard)
                                        .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                ) {
                                    Text(
                                        text = epLabel,
                                        color = RoyalGoldColors.TextIvory,
                                        fontFamily = TvFonts.Body,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Image(
                                        painter = painterResource(id = RoyalFoundationR.drawable.ic_play),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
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
private fun TvVodPlayerStage(
    state: RoyalMediaUiState,
    player: Player?,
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
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(state.showTrackDialog) {
        if (!state.showTrackDialog) {
            withFrameNanos { }
            runCatching { playFocus.requestFocus() }
        }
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

        val headerTitle = state.activeEpisode?.title?.takeIf(String::isNotBlank)
            ?: state.selectedItem?.title.orEmpty()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color(0x99000000))
                .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
            Text(
                text = headerTitle,
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${state.playbackSpeed}x",
                color = RoyalGoldColors.GoldBright,
                fontFamily = TvFonts.Body,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xB3000000))
                .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            if (state.kind == RoyalVodKind.SERIES) {
                TvVodNavTab("Prev", false, onPrevEpisode)
            }
            TvVodNavTab("-10s", false, onRewind)
            TvVodNavTab(
                label = if (isPlaying) "Pause" else "Play",
                selected = true,
                focusRequester = playFocus,
                onClick = onPlayPause,
            )
            TvVodNavTab("+10s", false, onForward)
            if (state.kind == RoyalVodKind.SERIES) {
                TvVodNavTab("Next", false, onNextEpisode)
            }
            TvVodNavTab("${stringResource(string.feat_royal_vod_speed)} ${state.playbackSpeed}x", false, onCycleSpeed)
            TvVodNavTab(stringResource(string.feat_royal_vod_subtitle_track), false, onOpenTrackDialog)
            TvVodNavTab(
                label = if (state.selectedItem?.favourite == true) "★" else "☆",
                selected = state.selectedItem?.favourite == true,
                onClick = onToggleFavorite,
            )
            TvVodNavTab(stringResource(string.feat_royal_live_back), false, onExitPlayer)
        }

        if (state.showTrackDialog) {
            TvVodTrackSelectorDialog(
                audioTracks = state.audioTracks,
                subtitleTracks = state.subtitleTracks,
                onSelectTrack = onSelectTrack,
                onDisableSubtitles = onDisableSubtitles,
                onDismiss = onDismissTrackDialog,
            )
        }
    }
}

@Composable
private fun TvVodTrackSelectorDialog(
    audioTracks: List<RoyalVodTrackOption>,
    subtitleTracks: List<RoyalVodTrackOption>,
    onSelectTrack: (RoyalVodTrackOption) -> Unit,
    onDisableSubtitles: () -> Unit,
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
                .width(460.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RoyalGoldColors.SurfaceCard)
                .border(1.5.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                .padding(18.dp),
        ) {
            Text(
                text = "${stringResource(string.feat_royal_vod_audio_track)} / ${stringResource(string.feat_royal_vod_subtitle_track)}",
                color = RoyalGoldColors.TextIvory,
                fontFamily = TvFonts.Body,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            audioTracks.take(4).forEach { track ->
                TvGoldActionButton(label = track.label, onClick = { onSelectTrack(track) })
            }
            TvGoldActionButton(
                label = "${stringResource(string.feat_royal_vod_subtitle_track)}: ${stringResource(string.feat_royal_vod_off)}",
                onClick = onDisableSubtitles,
            )
            subtitleTracks.take(4).forEach { track ->
                TvGoldActionButton(label = track.label, onClick = { onSelectTrack(track) })
            }
            TvGoldActionButton(
                label = stringResource(string.feat_royal_live_cancel),
                onClick = onDismiss,
                emphasized = true,
                focusRequester = closeFocus,
            )
        }
    }
}

@Composable
private fun TvVodNavTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    FocusFrame(
        onClick = onClick,
        focusRequester = focusRequester,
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
            fontSize = 14.sp,
            fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (focused) RoyalGoldColors.GoldDeep else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
