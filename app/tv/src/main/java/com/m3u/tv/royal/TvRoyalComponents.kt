package com.m3u.tv.royal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.m3u.core.foundation.royal.ui.RoyalGoldColors
import com.m3u.tv.FocusFrame
import com.m3u.tv.TvFonts

@Composable
fun TvGoldActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
) {
    FocusFrame(
        onClick = onClick,
        enabled = enabled,
        selected = emphasized,
        shape = RoundedCornerShape(12.dp),
        focusRequester = focusRequester,
        focusedBorderWidth = 4.dp,
        focusedBorderColor = RoyalGoldColors.GoldBright,
        semanticRole = Role.Button,
        semanticsLabel = label,
        modifier = modifier.heightIn(min = 52.dp),
    ) { focused ->
        val containerColor = when {
            focused && enabled -> RoyalGoldColors.GoldPrimary
            emphasized && enabled -> RoyalGoldColors.GoldDeep
            else -> RoyalGoldColors.SurfaceCardRaised
        }
        val contentColor = when {
            focused && enabled -> RoyalGoldColors.ObsidianBg
            emphasized && enabled -> RoyalGoldColors.TextIvory
            !enabled -> RoyalGoldColors.TextMuted.copy(alpha = 0.6f)
            else -> RoyalGoldColors.TextIvory
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = label,
                color = contentColor,
                fontFamily = TvFonts.Body,
                fontSize = 16.sp,
                fontWeight = if (focused || emphasized) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TvGoldTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    monospace: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = if (focused) RoyalGoldColors.GoldBright else RoyalGoldColors.TextMuted,
            fontFamily = TvFonts.Body,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalGoldColors.ObsidianBg, RoundedCornerShape(10.dp))
                .border(
                    width = if (focused) 3.dp else 1.dp,
                    color = if (focused) RoyalGoldColors.GoldBright else RoyalGoldColors.BorderStrong,
                    shape = RoundedCornerShape(10.dp),
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                cursorBrush = SolidColor(RoyalGoldColors.GoldBright),
                visualTransformation = if (isPassword) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = if (monospace) FontFamily.Monospace else TvFonts.Body,
                    fontSize = 16.sp,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
    }
}
