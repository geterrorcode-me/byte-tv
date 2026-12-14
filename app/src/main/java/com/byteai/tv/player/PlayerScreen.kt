package com.byteai.tv.player

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@UnstableApi
@Composable
fun PlayerScreen(
    videoUrl: String,
    userAgent: String? = null,
    referer: String? = null,
    onVideoInfo: ((String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onUserInteraction: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val exoPlayer = remember(videoUrl, userAgent, referer) {
        ExoPlayer.Builder(context).build().apply {
            val dataSourceFactory = dataSourceFactory(userAgent, referer)
            val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
            val source: MediaSource = if (videoUrl.contains(".mpd", ignoreCase = true)) {
                DashMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
            } else {
                HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
            }
            setMediaSource(source)
            prepare()
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        onVideoInfo?.invoke(formatTrackInfo(this@apply))
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    onVideoInfo?.invoke("Error: ${error.errorCodeName}")
                }
            })
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                // Never crop the picture to fill the screen; always letterbox.
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                player = exoPlayer
                useController = true
                setShowNextButton(false)
                setShowPreviousButton(false)
                setShowFastForwardButton(false)
                setShowRewindButton(false)
                setShowShuffleButton(false)
                setOnTouchListener { _, event ->
                    if (event.action == android.view.MotionEvent.ACTION_DOWN ||
                        event.action == android.view.MotionEvent.ACTION_MOVE
                    ) {
                        onUserInteraction?.invoke()
                    }
                    false // never consume: keep the built-in controller working
                }
            }
        },
        update = { view -> view.player = exoPlayer },
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEventCompat(onUserInteraction)
    )
}

private fun formatTrackInfo(player: Player): String? {
    val width = player.videoSize.width
    val height = player.videoSize.height
    var bitrate = 0
    runCatching {
        // Media3 1.3.1: Player.getCurrentTracks() exposes the selected tracks.
        val tracks = player.currentTracks
        for (g in 0 until tracks.groups.size) {
            for (f in 0 until tracks.groups[g].length) {
                val formatBitrate = tracks.groups[g].getTrackFormat(f).bitrate
                if (formatBitrate > bitrate) bitrate = formatBitrate
            }
        }
    }
    val parts = mutableListOf<String>()
    if (width > 0 && height > 0) parts.add("${width}×${height}")
    if (bitrate > 0) parts.add(String.format("%.1f Mbps", bitrate / 1_000_000.0))
    return if (parts.isEmpty()) null else parts.joinToString(" • ")
}

/**
 * Runs [onUserInteraction] on D-pad / keyboard presses over the native surface
 * without consuming the event (so the built-in controller still works).
 * Returns the modifier unchanged when no callback is provided.
 */
internal fun Modifier.onPreviewKeyEventCompat(onKey: (() -> Unit)?): Modifier =
    if (onKey == null) this else onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown) onKey()
        false
    }

private fun dataSourceFactory(userAgent: String?, referer: String?): DefaultHttpDataSource.Factory {
    val f = DefaultHttpDataSource.Factory()
    if (!userAgent.isNullOrBlank()) f.setUserAgent(userAgent)
    if (!referer.isNullOrBlank()) f.setDefaultRequestProperties(mapOf("Referer" to referer))
    f.setAllowCrossProtocolRedirects(true)
    return f
}
