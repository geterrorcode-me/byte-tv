package com.byteai.tv.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for YouTube embed error 152-4 ("This video is unavailable"
 * in embedded player). The player page must send a valid origin + referrer
 * (wrapper HTML with the youtube.com base URL) so YouTube's 152/153
 * referrer validation accepts the embed.
 */
class YouTubeEmbedTest {

    @Test
    fun `embed html carries strict referrer policy on meta and iframe`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        assertTrue(html.contains("<meta name=\"referrer\" content=\"strict-origin-when-cross-origin\">"))
        assertTrue(html.contains("referrerpolicy=\"strict-origin-when-cross-origin\""))
    }

    @Test
    fun `embed html uses www embed url with origin and autoplay params`() {
        val html = buildYouTubeEmbedHtml("tiIOHgDI3Ow")
        // Parent page is served from www.youtube.com (loadDataWithBaseURL), so
        // the iframe must use the same www.youtube.com/embed domain — the
        // youtube-nocookie domain black-screens in WebView on origin mismatch.
        assertTrue(html.contains("https://www.youtube.com/embed/tiIOHgDI3Ow?"))
        assertFalse(html.contains("youtube-nocookie"))
        assertTrue(html.contains("origin=https%3A%2F%2Fwww.youtube.com"))
        assertTrue(html.contains("autoplay=1"))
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
    fun `iframe wrapper uses none layer while direct page uses hardware layer`() {
        // Android View constants mirrored as literals: NONE = 0, HARDWARE = 2.
        // Hardware layers render iframe video black on many TV boxes (same
        // failure RctiBrowserScreen documents), so the iframe wrapper must
        // use NONE; a direct top-level embed page keeps HARDWARE.
        assertEquals(0, youTubeWebViewLayerType(buildYouTubeEmbedHtml("tiIOHgDI3Ow")))
        assertEquals(2, youTubeWebViewLayerType("<html><body>direct embed</body></html>"))
    }

    @Test
    fun `webview ua without wv token is untouched`() {
        val ua = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36"
        assertEquals(ua, sanitizeWebViewUserAgent(ua))
    }
}
