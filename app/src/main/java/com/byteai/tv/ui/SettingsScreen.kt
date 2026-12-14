package com.byteai.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byteai.tv.data.ByteAccent
import com.byteai.tv.data.UserPreferences

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    accent: Color,
    isDark: Boolean = true,
    themeMode: String = "dark",
    onThemeChanged: (String) -> Unit = {},
    onAccentChanged: (ByteAccent) -> Unit,
    onViewModeChanged: (String) -> Unit,
    onAutoResumeChanged: (Boolean) -> Unit,
    onCustomUrlChanged: (String) -> Unit,
    onClearFavorites: () -> Unit,
    onClearRecent: () -> Unit,
    onReloadPlaylist: () -> Unit,
    onBack: () -> Unit
) {
    val bg = if (isDark) ByteTheme.DarkBg else ByteTheme.LightBg
    val card = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard
    val textColor = if (isDark) ByteTheme.DarkText else ByteTheme.LightText
    val subColor = if (isDark) ByteTheme.DarkTextSub else ByteTheme.LightTextSub
    val dimColor = if (isDark) ByteTheme.DarkTextDim else ByteTheme.LightTextDim
    val borderColor = if (isDark) ByteTheme.DarkBorderSoft else ByteTheme.LightBorderSoft
    val inputBg = if (isDark) ByteTheme.DarkInputBg else ByteTheme.LightInputBg
    val chipBg = if (isDark) ByteTheme.DarkCardAlt else ByteTheme.LightCardAlt
    val dangerBg = if (isDark) ByteTheme.DarkDangerBg else ByteTheme.LightDangerBg
    val dangerText = if (isDark) Color(0xFFFF8A80) else Color(0xFFD32F2F)
    val successBg = if (isDark) ByteTheme.DarkSuccessBg else ByteTheme.LightSuccessBg
    val successText = if (isDark) Color(0xFF69F0AE) else Color(0xFF1B7D4D)

    var selectedAccent by remember { mutableStateOf(prefs.getAccent()) }
    var currentThemeMode by remember { mutableStateOf(themeMode) }
    var autoResume by remember { mutableStateOf(prefs.getAutoResume()) }
    var viewMode by remember { mutableStateOf(prefs.getViewMode()) }
    var customUrl by remember { mutableStateOf(TextFieldValue(prefs.getCustomPlaylistUrl())) }
    var activeCustomUrl by remember { mutableStateOf(prefs.getCustomPlaylistUrl()) }
    var savedMsg by remember { mutableStateOf<String?>(null) }
    val systemDark = isSystemInDarkTheme()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            // Edge-to-edge: keep content clear of transparent status/nav bars.
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "←",
                color = accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onBack() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Text("Pengaturan", color = textColor, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }

        if (savedMsg != null) {
            Spacer(Modifier.size(12.dp))
            Text(
                text = savedMsg!!,
                color = successText,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(successBg, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            )
        }

        // ---- Warna aksen ----
        Spacer(Modifier.size(20.dp))
        SettingsSectionTitle("Warna Aksen", accent)
        SettingsCard(card, borderColor) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ByteAccent.values().forEach { a ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(a.color)
                            .then(
                                if (a == selectedAccent) Modifier.border(3.dp, textColor, CircleShape)
                                else Modifier.border(1.dp, borderColor, CircleShape)
                            )
                            .clickable {
                                selectedAccent = a
                                prefs.setAccent(a)
                                onAccentChanged(a)
                                savedMsg = "Warna aksen disimpan: ${a.label}"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (a == selectedAccent) {
                            Text("✓", color = Color(0xFF121326), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }
            Text(
                text = "Dipakai di judul, tab aktif, dan sorotan channel terakhir.",
                color = subColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        // ---- Tema ----
        Spacer(Modifier.size(20.dp))
        SettingsSectionTitle("Tema", accent)
        SettingsCard(card, borderColor) {
            SettingsRow(
                title = "Mode Gelap",
                subtitle = if (isDark) "Aktif: tampilan gelap (logo header versi gelap)" else "Mati: tampilan terang (logo header versi terang)",
                accent = accent,
                textColor = textColor,
                subColor = subColor,
                trailing = {
                    Switch(
                        checked = isDark,
                        onCheckedChange = { v ->
                            val mode = if (v) "dark" else "light"
                            currentThemeMode = mode
                            prefs.setThemeMode(mode)
                            onThemeChanged(mode)
                            savedMsg = if (v) "Mode gelap diaktifkan" else "Mode terang diaktifkan"
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accent
                        )
                    )
                }
            )
            Spacer(Modifier.size(14.dp))
            SettingsRow(
                title = "Ikuti sistem",
                subtitle = if (currentThemeMode == "system") "Aktif: tema mengikuti pengaturan HP" else "Tema mengikuti pengaturan gelap/terang HP",
                accent = accent,
                textColor = textColor,
                subColor = subColor,
                trailing = {
                    Switch(
                        checked = currentThemeMode == "system",
                        onCheckedChange = { v ->
                            val mode = if (v) "system" else if (systemDark) "dark" else "light"
                            currentThemeMode = mode
                            prefs.setThemeMode(mode)
                            onThemeChanged(mode)
                            savedMsg = if (v) "Tema mengikuti sistem" else "Ikuti sistem dimatikan"
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accent
                        )
                    )
                }
            )
            Text(
                text = if (isDark) "Logo header memakai versi gelap (teks putih)" else "Logo header memakai versi terang (teks navy)",
                color = subColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        // ---- Tampilan ----
        Spacer(Modifier.size(20.dp))
        SettingsSectionTitle("Tampilan", accent)
        SettingsCard(card, borderColor) {
            SettingsRow(
                title = "Mode tampilan awal",
                subtitle = if (viewMode == "grid") "Grid (kotak-kotak)" else "List (daftar)",
                accent = accent,
                textColor = textColor,
                subColor = subColor,
                trailing = {
                    Text(
                        text = if (viewMode == "grid") "▦ Grid" else "☰ List",
                        color = textColor,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(chipBg)
                            .clickable {
                                val next = if (viewMode == "grid") "list" else "grid"
                                viewMode = next
                                prefs.setViewMode(next)
                                onViewModeChanged(next)
                                savedMsg = "Mode tampilan: ${if (next == "grid") "Grid" else "List"}"
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            )
            Spacer(Modifier.size(14.dp))
            SettingsRow(
                title = "Lanjut otomatis saat dibuka",
                subtitle = "Putar channel terakhir ditonton langsung saat aplikasi dibuka",
                accent = accent,
                textColor = textColor,
                subColor = subColor,
                trailing = {
                    Switch(
                        checked = autoResume,
                        onCheckedChange = { v ->
                            autoResume = v
                            prefs.setAutoResume(v)
                            onAutoResumeChanged(v)
                            savedMsg = if (v) "Lanjut otomatis diaktifkan" else "Lanjut otomatis dimatikan"
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accent
                        )
                    )
                }
            )
        }

        // ---- Playlist online ----
        Spacer(Modifier.size(20.dp))
        SettingsSectionTitle("Playlist Online", accent)
        SettingsCard(card, borderColor) {
            Text(
                text = "URL file .m3u / .m3u8. Kosongkan untuk pakai playlist bawaan aplikasi (offline).",
                color = subColor,
                fontSize = 12.sp
            )
            Spacer(Modifier.size(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(inputBg, RoundedCornerShape(10.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                BasicTextField(
                    value = customUrl,
                    onValueChange = { customUrl = it },
                    singleLine = false,
                    textStyle = androidx.compose.ui.text.TextStyle(color = textColor, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (customUrl.text.isEmpty()) {
                            Text(
                                "https://contoh.com/playlist.m3u",
                                color = dimColor,
                                fontSize = 14.sp
                            )
                        }
                        inner()
                    }
                )
            }
            Spacer(Modifier.size(12.dp))
            Button(
                onClick = {
                    val url = customUrl.text.trim()
                    prefs.setCustomPlaylistUrl(url)
                    activeCustomUrl = url
                    onCustomUrlChanged(url)
                    onReloadPlaylist()
                    savedMsg = if (url.isEmpty()) "Dipakai kembali playlist bawaan" else "Playlist online disimpan, memuat ulang…"
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = if (isDark) bg else ByteTheme.LightText),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan & Muat Ulang Playlist", fontWeight = FontWeight.Bold)
            }
            if (activeCustomUrl.isNotBlank()) {
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Aktif sekarang: $activeCustomUrl",
                    color = subColor,
                    fontSize = 11.sp
                )
            }
        }

        // ---- Data ----
        Spacer(Modifier.size(20.dp))
        SettingsSectionTitle("Data", accent)
        SettingsCard(card, borderColor) {
            ActionButton(
                text = "Hapus Favorit",
                container = dangerBg,
                content = dangerText,
                accent = accent,
                onClick = {
                    prefs.clearFavorites()
                    onClearFavorites()
                    savedMsg = "Semua favorit dihapus"
                }
            )
            Spacer(Modifier.size(10.dp))
            ActionButton(
                text = "Hapus Riwayat Terakhir Ditonton",
                container = dangerBg,
                content = dangerText,
                accent = accent,
                onClick = {
                    prefs.clearRecent()
                    onClearRecent()
                    savedMsg = "Riwayat tontonan dihapus"
                }
            )
        }

        Spacer(Modifier.size(28.dp))
        Text(
            text = "Byte TV • v1.22.0 • Android TV + HP • Offline-first",
            color = dimColor,
            fontSize = 12.sp
        )
        Spacer(Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsSectionTitle(title: String, accent: Color) {
    Text(
        text = title,
        color = accent,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(color: Color, border: Color = Color.Transparent, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color, RoundedCornerShape(14.dp))
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) { content() }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    accent: Color,
    textColor: Color = ByteTheme.DarkText,
    subColor: Color = ByteTheme.DarkTextSub,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = textColor, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(subtitle, color = subColor, fontSize = 12.sp)
        }
        trailing()
    }
}

@Composable
private fun ActionButton(
    text: String,
    container: Color,
    content: Color,
    accent: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, fontWeight = FontWeight.Medium)
    }
}
