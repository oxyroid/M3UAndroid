package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

@Composable
fun RoyalSplashBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        RoyalGoldColors.ObsidianBg,
                        RoyalGoldColors.BronzeDark,
                        RoyalGoldColors.ObsidianBg,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 900f),
                ),
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        RoyalGoldColors.BronzeGlow.copy(alpha = 0.42f),
                        RoyalGoldColors.GoldDeep.copy(alpha = 0.14f),
                        RoyalGoldColors.ObsidianBg.copy(alpha = 0f),
                    ),
                    center = Offset(960f, 360f),
                    radius = 900f,
                ),
            ),
        content = content,
    )
}
