package com.byteai.tv.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * YouTube Live player via WebView.
 *
 * YouTube's embedded player validates the embedding page's origin and
 * referrer (errors 152/153). The wrapper HTML in [buildYouTubeEmbedHtml]
 * provides both.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerScreen(
    videoId: String,
    modifier: Modifier = Modifier,
    onUserInteraction: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val webView = remember(videoId) {
        WebView(context).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            // LAYER_TYPE_NONE (not HARDWARE): the wrapper page embeds the
            // player in an iframe; hardware layers render iframe video as a
            // black screen on many TV boxes (same fix as RctiBrowserScreen).
            val wrapperHtml = buildYouTubeEmbedHtml(videoId)
            setLayerType(youTubeWebViewLayerType(wrapperHtml), null)
            settings.userAgentString = sanitizeWebViewUserAgent(settings.userAgentString)
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()

            // Same cookie setup as EmbedPlayerScreen/RctiBrowserScreen: the
            // embed player needs third-party cookies to initialize.
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            // Wrapper page served from a trusted origin so the iframe's
            // origin/referrer validation passes (fixes embed error 152-4).
            loadDataWithBaseURL(
                YOUTUBE_EMBED_BASE_URL,
                wrapperHtml,
                "text/html",
                "UTF-8",
                null
            )
        }
    }

    DisposableEffect(webView) {
        onDispose { webView.destroy() }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .onPreviewKeyEventCompat(onUserInteraction)
    )
}