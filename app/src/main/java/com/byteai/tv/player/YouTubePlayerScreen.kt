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
 *
 * The wrapper is produced by a custom PathHandler (the documented pattern
 * for generated content), NOT AssetsPathHandler: AssetsPathHandler returns
 * a non-null 404 response for a missing asset file, which shadowed the
 * wrapper on build-63 and left the WebView's default error icon on screen.
 * [youTubeWrapperHtmlForPath] decides which paths get HTML; every other
 * request (nocookie iframe, iframe_api, player internals) falls through
 * to the network.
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
        // Custom PathHandler is the ONLY handler for /assets/: it serves the
        // generated wrapper for the main document and returns null for every
        // other path so those requests fall through to the network.
        // AssetsPathHandler must NOT be registered here — for a missing
        // asset it returns a non-null 404 response, which is exactly what
        // hid the wrapper on build-63.
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", object : WebViewAssetLoader.PathHandler {
                override fun handle(path: String): WebResourceResponse? {
                    val html = youTubeWrapperHtmlForPath(path, videoId) ?: return null
                    return WebResourceResponse(
                        "text/html", "UTF-8",
                        html.byteInputStream(Charsets.UTF_8)
                    )
                }
            })
            .build()
        WebView(context).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            // HARDWARE layer (see youTubeWebViewLayerType): YouTube's MSE
            // video frames inside the iframe do not composite under
            // LAYER_TYPE_NONE on TV boxes — audio played, picture stayed
            // black (build-64). This deliberately differs from
            // RctiBrowserScreen's NONE layer, which covers JWPlayer.
            val wrapperHtml = buildYouTubeEmbedHtml(videoId)
            setLayerType(youTubeWebViewLayerType(wrapperHtml), null)
            settings.userAgentString = sanitizeWebViewUserAgent(settings.userAgentString)
            webViewClient = object : WebViewClient() {
                // Sole delegation point: the loader answers for the wrapper
                // document path and declines (null) everything else, which
                // WebView then resolves over the network as usual.
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: android.webkit.WebResourceRequest
                ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)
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
