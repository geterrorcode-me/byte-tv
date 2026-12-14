package com.byteai.tv

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.key
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import com.byteai.tv.data.Channel
import com.byteai.tv.data.PlaylistRepository
import com.byteai.tv.data.UserPreferences
import com.byteai.tv.player.EmbedPlayerScreen
import com.byteai.tv.player.PlayerOverlay
import com.byteai.tv.player.PlayerScreen
import com.byteai.tv.player.RctiBrowserScreen
import com.byteai.tv.player.RctiPlusResolver
import com.byteai.tv.player.YouTubePlayerScreen
import com.byteai.tv.ui.ByteTheme
import com.byteai.tv.ui.ChannelList
import com.byteai.tv.ui.SettingsScreen

@UnstableApi
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Banking-style transparent system bars (belt & braces on top of the theme).
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        setContent {
            val context = LocalContext.current
            val prefs = remember { UserPreferences(context) }
            var themeMode by remember { mutableStateOf(prefs.getThemeMode()) }
            val isDark = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme() // "system"
            }
            // Status/navigation bar icon contrast follows the chosen theme.
            val activity = context as? Activity
            SideEffect {
                activity?.let {
                    WindowInsetsControllerCompat(it.window, it.window.decorView).apply {
                        isAppearanceLightStatusBars = !isDark
                        isAppearanceLightNavigationBars = !isDark
                    }
                }
            }
            MaterialTheme(colorScheme = if (isDark) ByteTheme.DarkScheme else ByteTheme.LightScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (isDark) ByteTheme.DarkBg else ByteTheme.LightBg
                ) {
                    ByteTVApp(
                        themeMode = themeMode,
                        onThemeChanged = { themeMode = it }
                    )
                }
            }
        }
    }
}

@UnstableApi
@Composable
fun ByteTVApp(
    themeMode: String = "dark",
    onThemeChanged: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val prefs = remember { UserPreferences(context) }

    var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var favorites by remember { mutableStateOf(prefs.getFavorites()) }
    var recentUrls by remember { mutableStateOf(prefs.getRecentUrls()) }
    var viewMode by remember { mutableStateOf(prefs.getViewMode()) }
    var accent by remember { mutableStateOf(prefs.getAccent()) }
    val isDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme() // "system"
    }

    // Player state
    var selected by remember { mutableStateOf<Channel?>(null) }
    var playing by remember { mutableStateOf(false) }
    var focusedUrl by remember { mutableStateOf<String?>(null) }
    var videoInfo by remember { mutableStateOf<String?>(null) }
    var showOverlay by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    val accentColor = accent.color

    // Hoisted scroll state so the list keeps its position when coming back from a stream
    val listState = rememberLazyListState()

    fun loadPlaylist() {
        loading = true
        val customUrl = prefs.getCustomPlaylistUrl()
        if (customUrl.isNotBlank()) {
            PlaylistRepository.load(customUrl, object : PlaylistRepository.Callback {
                override fun onResult(result: List<Channel>) {
                    channels = result
                    loading = false
                    error = null
                }
                override fun onError(message: String) {
                    error = "Playlist online gagal: $message"
                    // Fall back to the bundled playlist so the app still works offline
                    PlaylistRepository.loadLocal(context, object : PlaylistRepository.Callback {
                        override fun onResult(result: List<Channel>) { channels = result; loading = false }
                        override fun onError(m2: String) { error = m2; loading = false }
                    })
                }
            })
        } else {
            PlaylistRepository.loadLocal(context, object : PlaylistRepository.Callback {
                override fun onResult(result: List<Channel>) { channels = result; loading = false }
                override fun onError(message: String) { error = message; loading = false }
            })
        }
    }

    fun openChannel(ch: Channel) {
        selected = ch
        playing = true
        focusedUrl = ch.url
        videoInfo = null
        showOverlay = true
        interactionTick++
        prefs.addRecent(ch.url)
        recentUrls = prefs.getRecentUrls()
    }

    fun exitPlayer() {
        playing = false
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.let { exitImmersive(it) }
    }

    // Current index in the full list (for overlay counter + hopping)
    val currentIndex = selected?.let { ch -> channels.indexOfFirst { it.url == ch.url } } ?: -1

    fun hopChannel(delta: Int) {
        if (channels.isEmpty() || currentIndex < 0) return
        val next = (currentIndex + delta + channels.size) % channels.size
        val ch = channels[next]
        selected = ch
        focusedUrl = ch.url
        videoInfo = null
        showOverlay = true
        interactionTick++
        prefs.addRecent(ch.url)
        recentUrls = prefs.getRecentUrls()
    }

    // Auto-resume the last watched channel on first load
    LaunchedEffect(Unit) {
        loadPlaylist()
    }

    LaunchedEffect(channels, showSettings) {
        if (channels.isNotEmpty() && prefs.getAutoResume() && selected == null && !playing && !showSettings) {
            val lastUrl = prefs.getRecentUrls().firstOrNull()
            val ch = channels.firstOrNull { it.url == lastUrl }
            if (ch != null) {
                openChannel(ch)
            }
        }
    }

    // Back behavior: settings -> list; playing -> back to list
    BackHandler(enabled = playing || showSettings) {
        when {
            showSettings -> showSettings = false
            playing -> exitPlayer()
        }
    }

    // Always immersive fullscreen while playing, and keep the screen on:
    // a TV stream must not die just because the idle screen timeout fires.
    DisposableEffect(playing) {
        if (playing) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            activity?.let { goImmersive(it) }
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.let { exitImmersive(it) }
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.let { exitImmersive(it) }
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    when {
        // 1) Settings
        showSettings -> {
            SettingsScreen(
                prefs = prefs,
                accent = accentColor,
                isDark = isDark,
                themeMode = themeMode,
                onThemeChanged = onThemeChanged,
                onAccentChanged = { accent = it },
                onViewModeChanged = { viewMode = it },
                onAutoResumeChanged = { /* persisted in prefs directly */ },
                onCustomUrlChanged = { /* persisted in prefs directly */ },
                onClearFavorites = { favorites = prefs.getFavorites() },
                onClearRecent = { recentUrls = prefs.getRecentUrls() },
                onReloadPlaylist = { loadPlaylist() },
                onBack = { showSettings = false }
            )
        }
        // 2) Playing
        playing && selected != null -> {
            val ch = selected!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    // Tap anywhere toggles the overlay; vertical swipe hops channels.
                    // Note: native surfaces (PlayerView/WebView) may consume touches
                    // before they bubble here, so the overlay also exposes pointer
                    // listeners on those surfaces where possible. Swipe uses the
                    // accumulated drag distance (per-event deltas are tiny).
                    .clickable {
                        showOverlay = !showOverlay
                        interactionTick++
                    }
                    .pointerInput(ch.url) {
                        var accumulated = 0f
                        detectVerticalDragGestures(
                            onDragStart = { accumulated = 0f },
                            onDragEnd = { accumulated = 0f },
                            onDragCancel = { accumulated = 0f }
                        ) { change, dragAmount ->
                            accumulated += dragAmount
                            // Swipe up (accumulated negative) = next, swipe down = previous
                            if (accumulated < -120f) {
                                hopChannel(1)
                                accumulated = 0f
                                change.consume()
                            } else if (accumulated > 120f) {
                                hopChannel(-1)
                                accumulated = 0f
                                change.consume()
                            }
                        }
                    }
                    // Capture D-pad / keyboard before the focused native surface:
                    // Up/Down hop channels, any other key just bumps the overlay timer.
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyUp) {
                            when (event.key) {
                                Key.DirectionUp -> { hopChannel(-1); true }
                                Key.DirectionDown -> { hopChannel(1); true }
                                Key.Escape -> { exitPlayer(); true }
                                else -> {
                                    interactionTick++
                                    false
                                }
                            }
                        } else {
                            if (event.key == Key.DirectionUp || event.key == Key.DirectionDown) {
                                interactionTick++
                                true
                            } else false
                        }
                    }
            ) {
                // key(url) forces a fresh player/WebView whenever hopping channels,
                // even when the new channel uses the same player type (plain
                // recomposition would reuse the old AndroidView surface).
                key(ch.url) {
                    when {
                        ch.youtubeId != null -> YouTubePlayerScreen(
                            ch.youtubeId!!,
                            Modifier.fillMaxSize(),
                            onUserInteraction = {
                                if (showOverlay) interactionTick++ else showOverlay = true
                            }
                        )
                        ch.embedUrl != null && RctiPlusResolver.isRctiPlus(ch.embedUrl!!) ->
                            RctiBrowserScreen(
                                ch.embedUrl!!,
                                Modifier.fillMaxSize(),
                                onUserInteraction = {
                                    if (showOverlay) interactionTick++ else showOverlay = true
                                }
                            )
                        ch.embedUrl != null -> EmbedPlayerScreen(
                            ch.embedUrl!!,
                            Modifier.fillMaxSize(),
                            onUserInteraction = {
                                if (showOverlay) interactionTick++ else showOverlay = true
                            }
                        )
                        else -> PlayerScreen(
                            videoUrl = ch.url,
                            userAgent = ch.userAgent,
                            referer = ch.referer,
                            onVideoInfo = { videoInfo = it },
                            modifier = Modifier.fillMaxSize(),
                            onUserInteraction = {
                                if (showOverlay) interactionTick++ else showOverlay = true
                            }
                        )
                    }
                }

                PlayerOverlay(
                    channel = ch,
                    channelIndex = if (currentIndex >= 0) currentIndex + 1 else -1,
                    channelTotal = channels.size,
                    videoInfo = videoInfo,
                    isFavorite = ch.url in favorites,
                    accent = accentColor,
                    controlsVisible = showOverlay,
                    interactionTick = interactionTick,
                    onShowControls = {
                        showOverlay = true
                        interactionTick++
                    },
                    onHideControls = { showOverlay = false },
                    onToggleFavorite = {
                        favorites = prefs.toggleFavorite(ch.url)
                        showOverlay = true
                        interactionTick++
                    },
                    onPrevChannel = { hopChannel(-1) },
                    onNextChannel = { hopChannel(1) },
                    onClose = { exitPlayer() }
                )
            }
        }
        // 3) Channel list
        else -> {
            ChannelList(
                channels = channels,
                loading = loading,
                error = error,
                focusedUrl = focusedUrl,
                listState = listState,
                favorites = favorites,
                recentUrls = recentUrls,
                viewMode = viewMode,
                isDark = isDark,
                accent = accentColor,
                onChannelClick = { openChannel(it) },
                onToggleFavorite = { ch ->
                    favorites = prefs.toggleFavorite(ch.url)
                },
                onToggleViewMode = {
                    val next = if (viewMode == "grid") "list" else "grid"
                    viewMode = next
                    prefs.setViewMode(next)
                },
                onOpenSettings = { showSettings = true }
            )
        }
    }
}

private fun goImmersive(activity: Activity) {
    WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

private fun exitImmersive(activity: Activity) {
    WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
        show(WindowInsetsCompat.Type.systemBars())
    }
}
