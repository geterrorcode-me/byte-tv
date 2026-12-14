package com.byteai.tv.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byteai.tv.data.Channel
import com.byteai.tv.ui.ChannelLogo
import kotlinx.coroutines.delay

/**
 * Shared TV-style overlay drawn on top of every player surface (native HLS,
 * WebView embeds, YouTube).
 *
 * Shows channel info, resolution/bitrate, favorite + prev/next controls for a
 * few seconds, then fades out. Any tap / D-pad press brings it back (or restarts
 * the hide timer via [interactionTick]). Up/Down hops channels on KeyDown
 * (so KeyUp can still activate a focused button). Up/Down keys are also handled
 * by the parent Box in MainActivity, which sits *above* the native surface in
 * the focus chain — this Box is a fallback for when it holds focus itself.
 */
@Composable
fun PlayerOverlay(
    channel: Channel,
    channelIndex: Int,          // 1-based position in the full list, or -1 if unknown
    channelTotal: Int,
    videoInfo: String?,         // e.g. "1920×1080 • 4.5 Mbps", null for WebView players
    isFavorite: Boolean,
    accent: Color,
    controlsVisible: Boolean,
    interactionTick: Int,       // bumped on every user interaction to restart the hide timer
    onShowControls: () -> Unit,
    onHideControls: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPrevChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Auto-hide after a few seconds. MainActivity owns visibility state; this
    // effect only asks it to hide, and restarts whenever the overlay reappears
    // or any interaction bumps the tick (tap, D-pad press, swipe, ...).
    LaunchedEffect(controlsVisible, interactionTick) {
        if (controlsVisible) {
            delay(4000)
            onHideControls()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionUp -> { onPrevChannel(); true }
                        Key.DirectionDown -> { onNextChannel(); true }
                        Key.Escape -> { onClose(); true }
                        else -> { onShowControls(); false }
                    }
                } else {
                    // KeyUp: let focused buttons handle Enter/Center themselves;
                    // anything else just refreshes the timer.
                    if (event.key == Key.DirectionUp || event.key == Key.DirectionDown) {
                        onShowControls()
                        true
                    } else false
                }
            }
    ) {
        // Top gradient (channel chip)
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xB3000000), Color.Transparent)
                    )
                )
                // Stay clear of notch/status bar and gesture-nav area.
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChannelLogo(
                    channel = channel,
                    modifier = Modifier.size(56.dp),
                    cornerDp = 12.dp,
                    textSp = 18
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = channel.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    val meta = buildString {
                        channel.group?.let { append(it) }
                        if (channelIndex > 0) {
                            if (isNotEmpty()) append("  •  ")
                            append("$channelIndex / $channelTotal")
                        }
                        if (!videoInfo.isNullOrBlank()) {
                            if (isNotEmpty()) append("  •  ")
                            append(videoInfo)
                        }
                    }
                    if (meta.isNotBlank()) {
                        Text(text = meta, color = Color(0xFFB7BDD1), fontSize = 13.sp)
                    }
                }
            }
        }

        // Bottom control bar
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xB3000000))
                    )
                )
                // Stay clear of notch/status bar and gesture-nav area.
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Favorite star
                OverlayCircleButton(
                    label = if (isFavorite) "★" else "☆",
                    accent = accent,
                    highlighted = isFavorite,
                    onClick = onToggleFavorite
                )
                // Previous channel
                OverlayCircleButton(
                    label = "⏮",
                    accent = accent,
                    highlighted = false,
                    onClick = onPrevChannel
                )
                // Next channel
                OverlayCircleButton(
                    label = "⏭",
                    accent = accent,
                    highlighted = false,
                    onClick = onNextChannel
                )
                Spacer(Modifier.weight(1f))
                // Hint text (right side)
                Text(
                    text = "↑↓ Ganti channel  •  ESC / Back keluar",
                    color = Color(0xFF8A93A6),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun OverlayCircleButton(
    label: String,
    accent: Color,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (highlighted) Color(0xFFE8B93C) else Color(0xCC000000))
            .border(2.dp, if (highlighted) Color(0xFFE8B93C) else accent, CircleShape)
            .focusable()
            .clickable { onClick() }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter || event.key == Key.DirectionCenter)
                ) {
                    onClick()
                    true
                } else false
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) Color(0xFF1A1A1A) else Color.White
        )
    }
}
