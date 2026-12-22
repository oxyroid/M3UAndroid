package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.m3u.core.foundation.R

@Composable
fun RoyalCrownLogo(
    modifier: Modifier = Modifier,
    useAlternateLogo: Boolean = false,
    accentStart: Color = RoyalGoldColors.GoldBright,
    accentMid: Color = RoyalGoldColors.GoldPrimary,
    accentEnd: Color = RoyalGoldColors.GoldDeep,
    shieldBackground: Color = RoyalGoldColors.SurfaceCard,
) {
    @Suppress("UNUSED_EXPRESSION")
    listOf(accentStart, accentMid, accentEnd, shieldBackground)
    Image(
        painter = painterResource(
            id = if (useAlternateLogo) R.drawable.home_logo2 else R.drawable.home_logo,
        ),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
