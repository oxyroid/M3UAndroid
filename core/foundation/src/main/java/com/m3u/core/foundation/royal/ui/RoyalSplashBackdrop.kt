package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.m3u.core.foundation.R

@Composable
fun RoyalSplashBackdrop(
    modifier: Modifier = Modifier,
    useHomeBackground: Boolean = false,
    applyDimScrim: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val backgroundRes = if (useHomeBackground) {
        R.drawable.background2_gold
    } else {
        R.drawable.winget2_gold
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalGoldColors.ObsidianBg),
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (applyDimScrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RoyalGoldColors.Black50),
            )
        }
        content()
    }
}
