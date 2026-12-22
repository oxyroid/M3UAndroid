package com.m3u.core.foundation.royal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.i18n.R.string

@Composable
fun RoyalDebugCrashGuardScreen(
    report: RoyalCrashReport,
    onContinueToSplash: () -> Unit,
    onContinueToChangePlaylist: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var copiedFeedback by remember { mutableStateOf(false) }
    val copyFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { copyFocusRequester.requestFocus() }
    }

    RoyalSplashBackdrop(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.SurfaceCard, RoundedCornerShape(18.dp))
                    .border(BorderStroke(2.dp, RoyalGoldColors.BanCrimson), RoundedCornerShape(18.dp))
                    .padding(18.dp),
            ) {
                BasicText(
                    text = stringResource(string.feat_splash_crash_guard_title),
                    style = TextStyle(
                        color = RoyalGoldColors.GoldBright,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                BasicText(
                    text = stringResource(string.feat_splash_crash_guard_subtitle),
                    style = TextStyle(
                        color = RoyalGoldColors.TextIvory,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    ),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalGoldColors.BanDark, RoundedCornerShape(12.dp))
                        .border(BorderStroke(1.dp, RoyalGoldColors.BanCrimson), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    BasicText(
                        text = stringResource(string.feat_splash_crash_guard_thread_value, report.threadName),
                        style = TextStyle(
                            color = RoyalGoldColors.GoldPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    BasicText(
                        text = report.summary.ifBlank { "Uncaught Throwable" },
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            color = RoyalGoldColors.TextIvory,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                    )
                }

                if (copiedFeedback) {
                    BasicText(
                        text = stringResource(string.feat_splash_crash_guard_copied),
                        style = TextStyle(
                            color = RoyalGoldColors.GoldBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CrashGuardActionButton(
                        label = stringResource(string.feat_splash_crash_guard_action_copy),
                        emphasized = true,
                        focusRequester = copyFocusRequester,
                        onClick = {
                            copiedFeedback = copyTextToClipboardSafely(
                                context = context,
                                label = "ROYAL Pro Crash Stacktrace",
                                text = report.formatForClipboard(),
                            )
                        },
                    )
                    CrashGuardActionButton(
                        label = stringResource(string.feat_splash_crash_guard_action_splash),
                        onClick = onContinueToSplash,
                    )
                    CrashGuardActionButton(
                        label = stringResource(string.feat_splash_crash_guard_action_playlist),
                        onClick = onContinueToChangePlaylist,
                    )
                    CrashGuardActionButton(
                        label = stringResource(string.feat_splash_action_exit),
                        onClick = onExitApp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .background(RoyalGoldColors.ObsidianBg.copy(alpha = 0.94f), RoundedCornerShape(18.dp))
                    .border(BorderStroke(1.dp, RoyalGoldColors.BorderStrong), RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                val verticalScroll = rememberScrollState()
                val horizontalScroll = rememberScrollState()
                BasicText(
                    text = report.stackTrace,
                    style = TextStyle(
                        color = RoyalGoldColors.TextIvory,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(verticalScroll)
                        .horizontalScroll(horizontalScroll),
                )
            }
        }
    }
}

@Composable
private fun CrashGuardActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    focusRequester: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val backgroundColor = when {
        focused -> RoyalGoldColors.GoldPrimary
        emphasized -> RoyalGoldColors.GoldDeep
        else -> RoyalGoldColors.SurfaceCardRaised
    }
    val textColor = when {
        focused -> RoyalGoldColors.ObsidianBg
        else -> RoyalGoldColors.TextIvory
    }
    val borderColor = if (focused) RoyalGoldColors.GoldBright else RoyalGoldColors.BorderStrong
    val borderWidth = if (focused) 3.dp else 1.dp

    val baseModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 44.dp)
        .let { m -> if (focusRequester != null) m.focusRequester(focusRequester) else m }
        .onFocusChanged { focused = it.isFocused }
        .onPreviewKeyEvent { event ->
            val isConfirmKey = event.key == Key.DirectionCenter ||
                event.key == Key.Enter ||
                event.key == Key.NumPadEnter
            if (isConfirmKey && event.type == KeyEventType.KeyUp) {
                onClick()
                true
            } else {
                false
            }
        }
        .focusable()
        .semantics { role = Role.Button }
        .clickable(onClick = onClick)
        .background(backgroundColor, shape)
        .border(BorderStroke(borderWidth, borderColor), shape)
        .padding(horizontal = 14.dp, vertical = 10.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = baseModifier,
    ) {
        BasicText(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                color = textColor,
                fontSize = 13.sp,
                fontWeight = if (focused || emphasized) FontWeight.Bold else FontWeight.SemiBold,
            ),
        )
    }
}
