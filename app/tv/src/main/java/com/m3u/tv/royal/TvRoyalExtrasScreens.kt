package com.m3u.tv.royal

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.tv.material3.Text
import com.m3u.business.channel.royal.RoyalCatchUpUiState
import com.m3u.business.channel.royal.RoyalSearchUiState
import com.m3u.business.channel.royal.RoyalSportAndCategoryState
import com.m3u.core.foundation.R as RoyalFoundationR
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
fun TvRoyalSearchScreen(
    state: RoyalSearchUiState,
    onQueryChange: (String) -> Unit,
    onOpenLiveChannel: (Channel) -> Unit,
    onOpenMovie: (Channel) -> Unit,
    onOpenSeries: (Channel) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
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
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_back),
                    onClick = onBack,
                    focusRequester = backFocus,
                    modifier = Modifier.width(120.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = RoyalGoldColors.TextIvory, fontSize = 16.sp, fontFamily = TvFonts.Body),
                        cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = stringResource(string.feat_royal_search_placeholder),
                                        color = RoyalGoldColors.TextMuted,
                                        fontSize = 16.sp,
                                        fontFamily = TvFonts.Body,
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val hasResults = state.liveResults.isNotEmpty() ||
                state.movieResults.isNotEmpty() ||
                state.seriesResults.isNotEmpty()

            if (!hasResults) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(string.feat_royal_search_empty),
                        color = RoyalGoldColors.TextMuted,
                        fontFamily = TvFonts.Body,
                        fontSize = 16.sp,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.liveResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_search_live),
                                items = state.liveResults,
                                onSelect = onOpenLiveChannel,
                            )
                        }
                    }
                    if (state.movieResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_home_movies),
                                items = state.movieResults,
                                onSelect = onOpenMovie,
                            )
                        }
                    }
                    if (state.seriesResults.isNotEmpty()) {
                        item {
                            TvSearchResultSection(
                                title = stringResource(string.feat_royal_home_series),
                                items = state.seriesResults,
                                onSelect = onOpenSeries,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvSearchResultSection(
    title: String,
    items: List<Channel>,
    onSelect: (Channel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "$title (${items.size})",
            color = RoyalGoldColors.GoldBright,
            fontFamily = TvFonts.Body,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.id }) { item ->
                FocusFrame(
                    onClick = { onSelect(item) },
                    shape = RoundedCornerShape(8.dp),
                    focusedBorderWidth = 2.dp,
                    focusedBorderColor = RoyalGoldColors.GoldBright,
                    semanticRole = Role.Button,
                    semanticsLabel = item.title,
                ) { focused ->
                    Column(
                        modifier = Modifier
                            .width(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (focused) RoyalGoldColors.GoldDeep else RoyalGoldColors.SurfaceCard)
                            .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = item.title,
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = TvFonts.Body,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.category.ifBlank { "-" },
                            color = RoyalGoldColors.TextMuted,
                            fontFamily = TvFonts.Body,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TvRoyalCatchUpScreen(
    state: RoyalCatchUpUiState,
    onPlayLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
    }

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_back),
                    onClick = onBack,
                    focusRequester = backFocus,
                    modifier = Modifier.width(120.dp),
                )
                Text(
                    text = "${stringResource(string.feat_royal_catchup_title)} — ${state.channel?.title.orEmpty()}",
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            val programme = state.currentProgramme
            if (programme != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(12.dp))
                        .padding(18.dp),
                ) {
                    Text(
                        text = "${formatCatchUpClock(programme.start)} - ${formatCatchUpClock(programme.end)}",
                        color = RoyalGoldColors.GoldBright,
                        fontFamily = TvFonts.Body,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = programme.title,
                        color = RoyalGoldColors.TextIvory,
                        fontFamily = TvFonts.Body,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (programme.description.isNotBlank()) {
                        Text(
                            text = programme.description,
                            color = RoyalGoldColors.TextMuted,
                            fontFamily = TvFonts.Body,
                            fontSize = 14.sp,
                        )
                    }
                    TvGoldActionButton(
                        label = stringResource(string.feat_royal_vod_play),
                        onClick = onPlayLive,
                        emphasized = true,
                        modifier = Modifier.width(180.dp),
                    )
                }
            } else {
                Text(
                    text = stringResource(string.feat_royal_catchup_empty),
                    color = RoyalGoldColors.TextMuted,
                    fontFamily = TvFonts.Body,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TvRoyalSportScreen(
    state: RoyalSportAndCategoryState,
    onOpenLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)
    val backFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { backFocus.requestFocus() }
    }

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_live_back),
                    onClick = onBack,
                    focusRequester = backFocus,
                    modifier = Modifier.width(120.dp),
                )
                Text(
                    text = stringResource(string.feat_royal_sport_title),
                    color = RoyalGoldColors.TextIvory,
                    fontFamily = TvFonts.Body,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TvGoldActionButton(
                    label = stringResource(string.feat_royal_home_live),
                    onClick = onOpenLive,
                    emphasized = true,
                    modifier = Modifier.width(160.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = WebViewClient()
                        loadUrl(state.sportUrl)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp)),
            )
        }
    }
}

private fun formatCatchUpClock(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
