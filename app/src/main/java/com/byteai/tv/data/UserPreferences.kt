package com.byteai.tv.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray

/** Accent color choices offered in Settings. */
enum class ByteAccent(val label: String, val color: Color) {
    CYAN("Cyan", Color(0xFF02DEEF)),
    UNGU("Ungu", Color(0xFFB388FF)),
    JINGGA("Jingga", Color(0xFFFFAB40)),
    HIJAU("Hijau", Color(0xFF69F0AE)),
    MERAH("Merah", Color(0xFFFF8A80))
}

/**
 * Local persistence for user state (favorites, recent channels, view settings)
 * backed by SharedPreferences. No extra dependencies, no network.
 */
class UserPreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("byte_tv_prefs", Context.MODE_PRIVATE)

    // ---------- Favorites (channel URLs) ----------

    fun getFavorites(): Set<String> =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    /** Toggles the channel, returns the updated favorite set. */
    fun toggleFavorite(url: String): Set<String> {
        val next = getFavorites().toMutableSet()
        if (!next.add(url)) next.remove(url)
        prefs.edit().putStringSet(KEY_FAVORITES, next).apply()
        return next
    }

    fun clearFavorites() {
        prefs.edit().remove(KEY_FAVORITES).apply()
    }

    // ---------- Recently watched (most recent first, max 30) ----------

    fun getRecentUrls(): List<String> {
        val raw = prefs.getString(KEY_RECENT, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addRecent(url: String) {
        val next = getRecentUrls().filter { it != url }.toMutableList()
        next.add(0, url)
        prefs.edit()
            .putString(KEY_RECENT, JSONArray(next.take(MAX_RECENT)).toString())
            .apply()
    }

    fun clearRecent() {
        prefs.edit().remove(KEY_RECENT).apply()
    }

    // ---------- Settings ----------

    fun getViewMode(): String = prefs.getString(KEY_VIEW_MODE, "list") ?: "list"

    fun setViewMode(mode: String) {
        prefs.edit().putString(KEY_VIEW_MODE, mode).apply()
    }

    fun getAutoResume(): Boolean = prefs.getBoolean(KEY_AUTO_RESUME, false)

    fun setAutoResume(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RESUME, enabled).apply()
    }

    fun getCustomPlaylistUrl(): String =
        prefs.getString(KEY_CUSTOM_URL, "") ?: ""

    fun setCustomPlaylistUrl(url: String) {
        prefs.edit().putString(KEY_CUSTOM_URL, url.trim()).apply()
    }

    fun getThemeMode(): String = prefs.getString(KEY_THEME, "dark") ?: "dark"

    fun setThemeMode(mode: String) {
        val normalized = when (mode) {
            "light", "dark", "system" -> mode
            else -> "dark"
        }
        prefs.edit().putString(KEY_THEME, normalized).apply()
    }

    fun getAccent(): ByteAccent {
        val name = prefs.getString(KEY_ACCENT, null)
        return ByteAccent.values().firstOrNull { it.name == name } ?: ByteAccent.CYAN
    }

    fun setAccent(accent: ByteAccent) {
        prefs.edit().putString(KEY_ACCENT, accent.name).apply()
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
        const val KEY_RECENT = "recent_urls"
        const val KEY_VIEW_MODE = "view_mode"
        const val KEY_AUTO_RESUME = "auto_resume"
        const val KEY_CUSTOM_URL = "custom_playlist_url"
        const val KEY_ACCENT = "accent"
        const val KEY_THEME = "theme_mode"
        const val MAX_RECENT = 30
    }
}
