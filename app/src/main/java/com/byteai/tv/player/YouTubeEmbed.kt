package com.byteai.tv.player

/**
 * Real HTTPS origin the wrapper page is served from.
 *
 * Served via androidx.webkit WebViewAssetLoader from a custom PathHandler
 * (see YouTubePlayerScreen), which intercepts requests for this host and
 * answers with the generated wrapper HTML. This is the Android equivalent
 * of the Glance portal serving tvplayer.html from https://pbs.my.id: a
 * genuine HTTPS origin YouTube's 152/153 referrer validation accepts
 * because the page it validates really lives there. Builds 58-61 instead
 * impersonated https://www.youtube.com/ via loadDataWithBaseURL (opaque
 * synthetic origin) and stayed black on device.
 *
 * Build-63 regression: AssetsPathHandler was registered for /assets/ and
 * returned a non-null 404 WebResourceResponse for the missing index.html
 * asset (documented behavior), shadowing the in-memory handler — the
 * WebView showed its default error icon and the wrapper never rendered.
 */
internal const val YOUTUBE_EMBED_ORIGIN = "https://appassets.androidplatform.net"

/** Referrer-Policy the embedding page sends, as YouTube's docs prescribe. */
internal const val YOUTUBE_REFERRER_POLICY = "strict-origin-when-cross-origin"

/** WebViewAssetLoader path serving [buildYouTubeEmbedHtml] for [videoId]. */
internal fun youtubeEmbedPath(videoId: String): String {
    val safeId = videoId
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    return "/assets/index.html?id=$safeId"
}

/**
 * Wrapper HTML for the YouTube embed, mirroring the working Glance portal
 * player (tvplayer.html): a plain youtube-nocookie iframe with muted
 * autoplay, no spoofed `origin` parameter. Muted autoplay is the only mode
 * browsers/WebViews reliably start without a user gesture; once the player
 * reports "playing", the IFrame API hook unmutes it.
 */
internal fun buildYouTubeEmbedHtml(videoId: String): String {
    val safeId = videoId
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    val embedUrl = "https://www.youtube-nocookie.com/embed/$safeId" +
        "?autoplay=1&mute=1&playsinline=1&rel=0&enablejsapi=1"
    return "<!DOCTYPE html><html><head>" +
        "<meta name=\"referrer\" content=\"$YOUTUBE_REFERRER_POLICY\">" +
        "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
        "<style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}</style>" +
        "<script src=\"https://www.youtube.com/iframe_api\"></script>" +
        "</head><body>" +
        "<iframe id=\"ytplayer\" width=\"100%\" height=\"100%\" src=\"$embedUrl\" " +
        "referrerpolicy=\"$YOUTUBE_REFERRER_POLICY\" " +
        "allow=\"autoplay; encrypted-media; fullscreen; picture-in-picture\" " +
        "allowfullscreen></iframe>" +
        "<script>" +
        "var ytPlayer=null;" +
        "function onYouTubeIframeAPIReady(){ytPlayer=new YT.Player('ytplayer',{events:{onStateChange:onYtState}});}" +
        "function onYtState(e){if(e.data===1&&ytPlayer){try{ytPlayer.unMute();ytPlayer.setVolume(100);}catch(err){}}}" +
        "</script>" +
        "</body></html>"
}

/**
 * Android View layer type for the YouTube WebView. Returned as the raw
 * Android constant value (LAYER_TYPE_NONE = 0, LAYER_TYPE_HARDWARE = 2) so
 * JVM unit tests can pin the policy without Android classes.
 *
 * HARDWARE for every page shape: on this TV box the YouTube player's MSE
 * <video> frames inside the wrapper iframe do not composite under
 * LAYER_TYPE_NONE — build-64 played audio with a black picture, the
 * documented "black screen with audio only" failure. Commit 88bbcff fixed
 * the same symptom with HARDWARE for this player. The NONE-layer precedent
 * in RctiBrowserScreen covers RCTI+'s JWPlayer (a different render path);
 * it does not apply to YouTube's MSE pipeline.
 *
 * [html] is accepted so callers/tests pin the policy against the actual
 * wrapper markup; the policy itself is unconditional.
 */
internal fun youTubeWebViewLayerType(html: String): Int = 2

/** Suffix path (after the registered `/assets/` prefix) of the wrapper page. */
internal const val YOUTUBE_WRAPPER_PATH = "index.html"

/**
 * Decision for the custom WebViewAssetLoader PathHandler: HTML to serve for
 * [path] (the suffix after the registered prefix), or null to decline.
 *
 * Declining (null) is load-bearing: WebViewAssetLoader then falls through
 * to the network for that path. Returning a response for anything but the
 * main document would either shadow the youtube-nocookie iframe / script
 * requests or reproduce the build-63 bug, where a non-null 404 response
 * for a missing asset hid the wrapper entirely.
 */
internal fun youTubeWrapperHtmlForPath(path: String, videoId: String): String? =
    if (path == YOUTUBE_WRAPPER_PATH) buildYouTubeEmbedHtml(videoId) else null

/**
 * Strips the "; wv" token Android's default WebView UA carries — some
 * embed checks treat it as a signal to distrust the request. The UA stays
 * a regular Chrome UA otherwise (same device/version info).
 */
internal fun sanitizeWebViewUserAgent(userAgent: String): String =
    userAgent.removeSuffix("; wv")
