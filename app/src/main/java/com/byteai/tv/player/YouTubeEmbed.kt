package com.byteai.tv.player

/** Trusted origin the wrapper page is served from (via loadDataWithBaseURL). */
internal const val YOUTUBE_EMBED_BASE_URL = "https://www.youtube.com/"

/** Referrer-Policy YouTube's 152/153 validation expects on the embedding page. */
internal const val YOUTUBE_REFERRER_POLICY = "strict-origin-when-cross-origin"

/**
 * Wrapper HTML for the YouTube embed. YouTube rejects embeds that carry no
 * valid origin/referrer (error 152 family, e.g. "152-4 This video is
 * unavailable"). Loading the embed URL directly as the top-level document
 * gives it a null origin, and a Referer header injected via
 * loadUrl(extraHeaders) only covers the main-frame request — so instead we
 * serve this wrapper from a trusted HTTPS origin (loadDataWithBaseURL) and
 * let the iframe carry the origin + referrer policy YouTube validates.
 * The iframe src is absolute, so no relative-resource breakage.
 */
internal fun buildYouTubeEmbedHtml(videoId: String): String {
    val safeId = videoId
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    val embedUrl = "https://www.youtube-nocookie.com/embed/$safeId" +
        "?autoplay=1&playsinline=1&rel=0&controls=1&fs=1&iv_load_policy=3&mute=0" +
        "&origin=https%3A%2F%2Fwww.youtube.com"
    return "<!DOCTYPE html><html><head>" +
        "<meta name=\"referrer\" content=\"$YOUTUBE_REFERRER_POLICY\">" +
        "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">" +
        "<style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}</style>" +
        "</head><body>" +
        "<iframe width=\"100%\" height=\"100%\" src=\"$embedUrl\" " +
        "referrerpolicy=\"$YOUTUBE_REFERRER_POLICY\" " +
        "allow=\"autoplay; encrypted-media; fullscreen; picture-in-picture\" " +
        "allowfullscreen></iframe>" +
        "</body></html>"
}

/**
 * Strips the "; wv" token Android's default WebView UA carries — some
 * embed checks treat it as a signal to distrust the request. The UA stays
 * a regular Chrome UA otherwise (same device/version info).
 */
internal fun sanitizeWebViewUserAgent(userAgent: String): String =
    userAgent.removeSuffix("; wv")
