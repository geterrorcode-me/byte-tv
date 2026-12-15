package com.byteai.tv.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for YouTube embed error 152-4 / black screen. Builds 58-61
 * served a synthetic wrapper via loadDataWithBaseURL with a spoofed
 * www.youtube.com origin and stayed black on device. The working reference
 * (Glance portal tvplayer.html) serves its page from a real HTTPS origin and
 * embeds youtube-nocookie directly. These tests pin that architecture:
 * WebViewAssetLoader serves the wrapper from appassets.androidplatform.net,
 * the iframe is youtube-nocookie with muted autoplay and no origin param.
 */
class YouTubeEmbedTest {

    @Test
    fun `embed html carries strict referrer policy on meta and iframe`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        assertTrue(html.contains("<meta name=\"referrer\" content=\"strict-origin-when-cross-origin\">"))
        assertTrue(html.contains("referrerpolicy=\"strict-origin-when-cross-origin\""))
    }

    @Test
    fun `embed html uses nocookie url without origin param and muted autoplay`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        // Mirrors the working Glance portal player (tvplayer.html): direct
        // youtube-nocookie iframe, muted autoplay, no spoofed origin param.
        // The wrapper is served from a real HTTPS origin (WebViewAssetLoader),
        // which is what makes YouTube accept the embed — not a fake origin.
        assertTrue(html.contains("https://www.youtube-nocookie.com/embed/tiIOHgDI3Ow?"))
        assertFalse(html.contains("www.youtube.com/embed"))
        assertFalse(html.contains("origin="))
        assertTrue(html.contains("autoplay=1"))
        assertTrue(html.contains("mute=1"))
        assertFalse(html.contains("mute=0"))
        assertTrue(html.contains("playsinline=1"))
    }

    @Test
    fun `embed html fills the viewport fullscreen`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        assertTrue(html.contains("width=\"100%\""))
        assertTrue(html.contains("height=\"100%\""))
        assertTrue(html.contains("allowfullscreen"))
    }

    @Test
    fun `embed html escapes a hostile video id`() {
        val html = buildYouTubeEmbedHtml("\"><script>alert(1)</script>")
        assertFalse(html.contains("<script>alert(1)</script>"))
        assertTrue(html.contains("&quot;&gt;&lt;script&gt;"))
    }

    @Test
    fun `webview ua strips the wv token but keeps chrome`() {
        val webViewUa = "Mozilla/5.0 (Linux; Android 13; Smart TV) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36; wv"
        val cleaned = sanitizeWebViewUserAgent(webViewUa)
        assertFalse(cleaned.contains("; wv"))
        assertTrue(cleaned.contains("Chrome/120.0.0.0"))
        assertEquals(webViewUa.removeSuffix("; wv"), cleaned)
    }

    @Test
    fun `iframe wrapper uses hardware layer so mse video frames composite`() {
        // Android View constants mirrored as literals: NONE = 0, HARDWARE = 2.
        // Device evidence (build-64, wrapper correctly served, audio playing,
        // picture black): YouTube's MSE <video> frames inside the iframe do
        // not composite under LAYER_TYPE_NONE on this TV box — the documented
        // "black screen with audio only" failure. Commit 88bbcff fixed the
        // same symptom with HARDWARE for the YouTube player. The NONE-layer
        // precedent in RctiBrowserScreen covers JWPlayer, a different render
        // path, and does not apply here.
        assertEquals(2, youTubeWebViewLayerType(buildYouTubeEmbedHtml("tiIOHgDI3Ow")))
        assertEquals(2, youTubeWebViewLayerType("<html><body>direct embed</body></html>"))
    }

    @Test
    fun `webview ua without wv token is untouched`() {
        val ua = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36"
        assertEquals(ua, sanitizeWebViewUserAgent(ua))
    }

    @Test
    fun `embed host is the asset loader origin not youtube`() {
        // The wrapper must be served from a real HTTPS origin owned by the
        // app (WebViewAssetLoader), NOT impersonate youtube.com. A spoofed
        // origin is what black-screened builds 58-61 on device.
        assertEquals("https://appassets.androidplatform.net", YOUTUBE_EMBED_ORIGIN)
        assertFalse(YOUTUBE_EMBED_ORIGIN.contains("youtube"))
        assertEquals("/assets/index.html?id=tiIOHgDI3Ow", youtubeEmbedPath("tiIOHgDI3Ow"))
        assertEquals(2, youTubeWebViewLayerType(buildYouTubeEmbedHtml("tiIOHgDI3Ow")))
    }

    @Test
    fun `asset loader claim matches the embed url prefix`() {
        // shouldInterceptRequest receives a Uri; the screen compares its
        // string form against the claimed prefix. A mismatch (e.g. missing
        // "https://" scheme) silently never intercepts and YouTube gets
        // nothing -> black screen. Pin the contract here.
        val url = "$YOUTUBE_EMBED_ORIGIN${youtubeEmbedPath("tiIOHgDI3Ow")}"
        assertTrue(url.startsWith("https://appassets.androidplatform.net/assets/index.html"))
        assertEquals(
            "https://appassets.androidplatform.net/assets/index.html?id=tiIOHgDI3Ow",
            url
        )
    }

    @Test
    fun `embed html enables js api so it can unmute after play`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        assertTrue(html.contains("enablejsapi=1"))
        assertTrue(html.contains("onYouTubeIframeAPIReady"))
        assertTrue(html.contains("unMute"))
    }

    @Test
    fun `wrapper path handler serves html only for the main document`() {
        // Build-63 regression: AssetsPathHandler was registered for /assets/
        // and returned a non-null 404 WebResourceResponse for the missing
        // index.html asset, shadowing the in-memory handler below it — the
        // WebView showed its default error icon (Android logo) instead of
        // the player. The fix serves the wrapper from a custom PathHandler
        // that returns null for everything except the main document path,
        // so no other request is ever shadowed.
        val html = youTubeWrapperHtmlForPath("index.html", "tiIOHgDI3Ow")
        assertNotNull(html)
        assertTrue(html!!.contains("https://www.youtube-nocookie.com/embed/tiIOHgDI3Ow?"))
        assertNull(youTubeWrapperHtmlForPath("favicon.ico", "tiIOHgDI3Ow"))
        assertNull(youTubeWrapperHtmlForPath("channels.m3u", "tiIOHgDI3Ow"))
        assertNull(youTubeWrapperHtmlForPath("", "tiIOHgDI3Ow"))
    }
}
