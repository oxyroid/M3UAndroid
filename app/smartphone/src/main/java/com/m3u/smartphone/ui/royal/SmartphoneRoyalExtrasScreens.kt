package com.m3u.smartphone.ui.royal

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.m3u.business.channel.royal.RoyalCatchUpUiState
import com.m3u.business.channel.royal.RoyalSearchUiState
import com.m3u.business.channel.royal.RoyalSportAndCategoryState
import com.m3u.core.foundation.R as RoyalFoundationR
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.core.foundation.royal.ui.RoyalSplashBackdrop
import com.m3u.data.database.model.Channel
import com.m3u.i18n.R.string
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SmartphoneRoyalSearchScreen(
    state: RoyalSearchUiState,
    onQueryChange: (String) -> Unit,
    onOpenLiveChannel: (Channel) -> Unit,
    onOpenMovie: (Channel) -> Unit,
    onOpenSeries: (Channel) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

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
                modifier = Modifier.fillMaxWidth(),
            ) {
                MobileExtrasPill(stringResource(string.feat_royal_live_back), onBack)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp),
                ) {
                    Image(
                        painter = painterResource(id = RoyalFoundationR.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = RoyalGoldColors.TextIvory, fontSize = 13.sp),
                        cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = stringResource(string.feat_royal_search_placeholder),
                                        color = RoyalGoldColors.TextMuted,
                                        fontSize = 13.sp,
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val hasResults = state.liveResults.isNotEmpty() ||
                state.movieResults.isNotEmpty() ||
                state.seriesResults.isNotEmpty()

            if (!hasResults) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = stringResource(string.feat_royal_search_empty),
                        color = RoyalGoldColors.TextMuted,
                        fontSize = 13.sp,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.liveResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
                                title = stringResource(string.feat_royal_search_live),
                                items = state.liveResults,
                                onSelect = onOpenLiveChannel,
                            )
                        }
                    }
                    if (state.movieResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
                                title = stringResource(string.feat_royal_home_movies),
                                items = state.movieResults,
                                onSelect = onOpenMovie,
                            )
                        }
                    }
                    if (state.seriesResults.isNotEmpty()) {
                        item {
                            MobileSearchSection(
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
private fun MobileSearchSection(
    title: String,
    items: List<Channel>,
    onSelect: (Channel) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$title (${items.size})",
            color = RoyalGoldColors.GoldBright,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .width(160.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.dp, RoyalGoldColors.ButtonBorder, RoundedCornerShape(8.dp))
                        .clickable { onSelect(item) }
                        .padding(10.dp),
                ) {
                    Text(
                        text = item.title,
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.category.ifBlank { "-" },
                        color = RoyalGoldColors.TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun SmartphoneRoyalCatchUpScreen(
    state: RoyalCatchUpUiState,
    onPlayLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MobileExtrasPill(stringResource(string.feat_royal_live_back), onBack)
                Text(
                    text = "${stringResource(string.feat_royal_catchup_title)} — ${state.channel?.title.orEmpty()}",
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            val programme = state.currentProgramme
            if (programme != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoyalGoldColors.SurfaceCard)
                        .border(1.dp, RoyalGoldColors.GoldPrimary, RoundedCornerShape(10.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = "${formatMobileCatchUpClock(programme.start)} - ${formatMobileCatchUpClock(programme.end)}",
                        color = RoyalGoldColors.GoldBright,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = programme.title,
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (programme.description.isNotBlank()) {
                        Text(
                            text = programme.description,
                            color = RoyalGoldColors.TextMuted,
                            fontSize = 12.sp,
                        )
                    }
                    MobileExtrasPill(stringResource(string.feat_royal_vod_play), onPlayLive)
                }
            } else {
                Text(
                    text = stringResource(string.feat_royal_catchup_empty),
                    color = RoyalGoldColors.TextMuted,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SmartphoneRoyalSportScreen(
    state: RoyalSportAndCategoryState,
    onOpenLive: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onBack)

    RoyalSplashBackdrop(useHomeBackground = true, applyDimScrim = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RoyalGoldColors.Black50)
                .padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MobileExtrasPill(stringResource(string.feat_royal_live_back), onBack)
                Text(
                    text = stringResource(string.feat_royal_sport_title),
                    color = RoyalGoldColors.TextIvory,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                MobileExtrasPill(stringResource(string.feat_royal_home_live), onOpenLive)
            }
            Spacer(modifier = Modifier.height(8.dp))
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
                    .clip(RoundedCornerShape(8.dp)),
            )
        }
    }
}

@Composable
private fun MobileExtrasPill(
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
        )
    }
}

private fun formatMobileCatchUpClock(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
