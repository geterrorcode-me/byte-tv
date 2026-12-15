package com.byteai.tv.player

/**
 * True when this embed URL belongs to the RCTI+ embed host
 * or the iNews syndication wrapper that embeds it.
 */
object RctiPlusResolver {
    fun isRctiPlus(embedUrl: String): Boolean =
        embedUrl.contains("embed.rctiplus.com", ignoreCase = true) ||
            embedUrl.contains("sindikasi.inews.id", ignoreCase = true)
}
