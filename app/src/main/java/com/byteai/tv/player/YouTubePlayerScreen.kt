package com.byteai.tv.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceResponse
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
import androidx.webkit.WebViewAssetLoader

/**
 * YouTube Live player via WebView.
 *
 * The wrapper HTML (see [buildYouTubeEmbedHtml]) is served from a real
 * HTTPS origin by [WebViewAssetLoader] — the Android equivalent of the
 * Glance portal serving its player page from https://pbs.my.id. YouTube's
 * embedded-player referrer validation (errors 152/153) accepts embeds
 * whose embedding page genuinely lives at the origin it claims; the
 * previous loadDataWithBaseURL wrapper impersonating youtube.com had an
 * opaque synthetic origin and rendered black on device.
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
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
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
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: android.webkit.WebResourceRequest
                ): WebResourceResponse? {
                    val url = request.url.toString()
                    val response = assetLoader.shouldInterceptRequest(request.url)
                    if (response != null) return response
                    // Serve the wrapper page itself from the asset-loader
                    // origin; every other request (the nocookie iframe,
                    // iframe_api script, player internals) goes to network.
                    if (url.startsWith("$YOUTUBE_EMBED_ORIGIN/assets/index.html")) {
                        return WebResourceResponse(
                            "text/html", "UTF-8",
                            wrapperHtml.byteInputStream(Charsets.UTF_8)
                        )
                    }
                    return null
                }
            }
            webChromeClient = WebChromeClient()

            // Same cookie setup as EmbedPlayerScreen/RctiBrowserScreen: the
            // embed player needs third-party cookies to initialize.
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            loadUrl("$YOUTUBE_EMBED_ORIGIN${youtubeEmbedPath(videoId)}")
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
