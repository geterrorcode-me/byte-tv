package com.byteai.tv.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byteai.tv.data.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Small in-memory cache so scrolling back to a channel doesn't redownload its logo. */
private object LogoCache {
    val bitmaps = mutableMapOf<String, ImageBitmap?>()
}

private val FALLBACK_COLORS = listOf(
    Color(0xFF37474F), Color(0xFF00695C), Color(0xFF4527A0), Color(0xFFAD1457),
    Color(0xFFEF6C00), Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFF6D4C41)
)

/**
 * Channel logo (from the playlist `tvg-logo`) with a friendly fallback tile
 * showing the channel initials when no logo exists or loading fails
 * (SVG logos, offline, dead URLs all fall back gracefully).
 */
@Composable
fun ChannelLogo(
    channel: Channel,
    modifier: Modifier = Modifier,
    cornerDp: Dp = 10.dp,
    textSp: Int = 16
) {
    val logoUrl = channel.logo?.takeIf { it.startsWith("http", ignoreCase = true) }
    var bitmap by remember(logoUrl, channel.url) {
        mutableStateOf(logoUrl?.let { LogoCache.bitmaps[it] })
    }

    LaunchedEffect(logoUrl) {
        if (logoUrl != null && bitmap == null && !LogoCache.bitmaps.containsKey(logoUrl)) {
            val loaded = withContext(Dispatchers.IO) { loadLogoBitmap(logoUrl) }
            LogoCache.bitmaps[logoUrl] = loaded
            bitmap = loaded
        }
    }

    val fallbackColor = FALLBACK_COLORS[
        ((channel.name.hashCode() % FALLBACK_COLORS.size) + FALLBACK_COLORS.size) % FALLBACK_COLORS.size
    ]

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerDp))
            .background(if (bitmap != null) Color(0xFF23263A) else fallbackColor),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Text(
                text = initialsOf(channel.name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = textSp.sp
            )
        }
    }
}

private fun initialsOf(name: String): String {
    val parts = name.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (parts.isEmpty()) return "TV"
    return parts.take(2).joinToString("") { it.first().uppercase() }
}

private fun loadLogoBitmap(url: String): ImageBitmap? {
    return try {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ByteTV/1.21")
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            return null
        }
        val bytes = conn.inputStream.use { it.readBytes() }
        conn.disconnect()
        if (bytes.isEmpty()) return null

        // Decode downsampled so a huge logo can't blow up memory.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 240 && bounds.outHeight / (sample * 2) >= 240) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        bmp?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
