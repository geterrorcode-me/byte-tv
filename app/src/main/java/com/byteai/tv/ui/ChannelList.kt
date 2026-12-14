package com.byteai.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byteai.tv.R
import com.byteai.tv.data.Channel

@Composable
fun ChannelList(
    channels: List<Channel>,
    loading: Boolean,
    error: String?,
    focusedUrl: String?,
    listState: LazyListState,
    favorites: Set<String>,
    recentUrls: List<String>,
    viewMode: String,
    isDark: Boolean = true,
    accent: Color,
    onChannelClick: (Channel) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf(TextFieldValue("")) }
    var tab by remember { mutableStateOf("Semua") }

    val Bg = if (isDark) ByteTheme.DarkBg else ByteTheme.LightBg
    val cardColor = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard
    val textColor = if (isDark) ByteTheme.DarkText else ByteTheme.LightText
    val subColor = if (isDark) ByteTheme.DarkTextSub else ByteTheme.LightTextSub
    val focusBg = if (isDark) ByteTheme.DarkFocusBg else ByteTheme.LightFocusBg
    val softColor = if (isDark) ByteTheme.DarkTextSoft else ByteTheme.LightTextSoft
    val chipBg = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard

    val byUrl = remember(channels) { channels.associateBy { it.url } }

    // Ordered recent channels that still exist in the playlist
    val recentChannels = remember(recentUrls, byUrl) {
        recentUrls.mapNotNull { byUrl[it] }
    }

    val favoriteChannels = remember(channels, favorites) {
        channels.filter { it.url in favorites }
    }

    val groups = remember(channels) {
        channels.mapNotNull { it.group?.ifBlank { null } }.distinct().sorted()
    }

    val tabs = remember(groups, favorites.isNotEmpty(), recentChannels.isNotEmpty()) {
        buildList {
            add("Semua")
            if (recentChannels.isNotEmpty()) add("Terakhir Ditonton")
            if (favorites.isNotEmpty()) add("★ Favorit")
            addAll(groups)
        }
    }

    // Fall back to "Semua" if the active tab disappeared (e.g. last favorite removed)
    LaunchedEffect(tabs, tab) {
        if (tab !in tabs) tab = "Semua"
    }

    val filtered = remember(channels, query.text, tab, favorites, recentChannels) {
        val base = when (tab) {
            "Semua" -> channels
            "Terakhir Ditonton" -> recentChannels
            "★ Favorit" -> channels.filter { it.url in favorites }
            else -> channels.filter { it.group?.ifBlank { "Lainnya" } == tab }
        }
        val q = query.text.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.name.lowercase().contains(q) ||
                (it.group?.lowercase()?.contains(q) ?: false)
        }
    }

    val grouped = remember(filtered) {
        val seen = HashSet<String>()
        filtered.filter { seen.add(it.url) }
            .groupBy { it.group?.ifBlank { "Lainnya" } ?: "Lainnya" }
            .toSortedMap()
    }

    // Edge-to-edge: background fills behind the transparent bars, content
    // stays clear of the status bar / notch / gesture nav area.
    Column(modifier = modifier.fillMaxSize().background(Bg).safeDrawingPadding()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    if (isDark) R.drawable.byte_tv_logo_dark else R.drawable.byte_tv_logo_light
                ),
                contentDescription = "Byte TV",
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.size(width = 160.dp, height = 44.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (viewMode == "grid") "☰ List" else "▦ Grid",
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(cardColor)
                    .clickable { onToggleViewMode() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "⚙",
                color = subColor,
                fontSize = 18.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(cardColor)
                    .clickable { onOpenSettings() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Search
        Surface(color = cardColor, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🔎", color = subColor, fontSize = 16.sp)
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = textColor, fontSize = 15.sp)
                ) { inner ->
                    if (query.text.isEmpty()) {
                        Text("Cari channel…", color = subColor, fontSize = 15.sp)
                    }
                    inner()
                }
            }
        }

        // Category tabs (horizontal scroll via LazyRow alternative: simple Row with scroll)
        CategoryTabs(
            tabs = tabs,
            selected = tab,
            counts = remember(channels, tab, favorites, recentChannels) {
                buildMap {
                    put("Semua", channels.size)
                    put("Terakhir Ditonton", recentChannels.size)
                    put("★ Favorit", favoriteChannels.size)
                    groups.forEach { g ->
                        put(g, channels.count { (it.group?.ifBlank { "Lainnya" } ?: "Lainnya") == g })
                    }
                }
            },
            accent = accent,
            isDark = isDark,
            onSelect = { tab = it }
        )

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = accent) }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Gagal memuat: $error",
                    color = if (isDark) Color(0xFFFF6B6B) else Color(0xFFD32F2F),
                    modifier = Modifier.padding(24.dp)
                )
            }
            filtered.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = when {
                        tab == "★ Favorit" -> "Belum ada favorit.\nTandai channel pakai tombol ★ di pojok kanan barisnya."
                        tab == "Terakhir Ditonton" -> "Belum ada riwayat tontonan."
                        query.text.isNotBlank() -> "Tidak ada channel cocok"
                        else -> "Tidak ada channel"
                    },
                    color = textColor,
                    modifier = Modifier.padding(24.dp)
                )
            }
            viewMode == "grid" -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(filtered, key = { "${it.name}_${it.url.hashCode()}" }) { ch ->
                        ChannelGridCard(
                            channel = ch,
                            isDark = isDark,
                            isFocused = ch.url == focusedUrl,
                            isFavorite = ch.url in favorites,
                            accent = accent,
                            onClick = { onChannelClick(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) }
                        )
                    }
                }
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (group, items) ->
                    item(key = "hdr_$group") {
                        Text(
                            "$group (${items.size})",
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }
                    items(items, key = { "${it.name}_${it.url.hashCode()}_${it.url.take(24)}" }) { ch ->
                        ChannelRow(
                            channel = ch,
                            isDark = isDark,
                            isFocused = ch.url == focusedUrl,
                            isFavorite = ch.url in favorites,
                            accent = accent,
                            onClick = { onChannelClick(ch) },
                            onToggleFavorite = { onToggleFavorite(ch) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTabs(
    tabs: List<String>,
    selected: String,
    counts: Map<String, Int>,
    accent: Color,
    isDark: Boolean = true,
    onSelect: (String) -> Unit
) {
    val chipBg = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard
    val softColor = if (isDark) ByteTheme.DarkTextSoft else ByteTheme.LightTextSoft
    val bgLocal = if (isDark) ByteTheme.DarkBg else ByteTheme.LightBg
    androidx.compose.foundation.lazy.LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tabs) { t ->
            val isSel = t == selected
            val count = counts[t] ?: 0
            Surface(
                color = if (isSel) accent else chipBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .focusable()
                    .clickable { onSelect(t) }
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyUp &&
                            (event.key == Key.Enter || event.key == Key.DirectionCenter)
                        ) {
                            onSelect(t)
                            true
                        } else false
                    }
            ) {
                Text(
                    text = if (count > 0) "$t ($count)" else t,
                    color = if (isSel) bgLocal else softColor,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ChannelRow(
    channel: Channel,
    isDark: Boolean = true,
    isFocused: Boolean,
    isFavorite: Boolean,
    accent: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val cardColor = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard
    val focusBg = if (isDark) ByteTheme.DarkFocusBg else ByteTheme.LightFocusBg
    val textColor = if (isDark) ByteTheme.DarkText else ByteTheme.LightText
    val subColor = if (isDark) ByteTheme.DarkTextSub else ByteTheme.LightTextSub
    Surface(
        color = if (isFocused) focusBg else cardColor,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFocused) Modifier.border(2.dp, accent, RoundedCornerShape(10.dp))
                else Modifier
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChannelLogo(
                channel = channel,
                modifier = Modifier.size(48.dp),
                cornerDp = 10.dp,
                textSp = 15
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    text = channel.name,
                    color = if (isFocused) accent else textColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                channel.group?.let { g ->
                    Text(
                        text = g,
                        color = subColor,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            // Favorite star
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isFavorite) Color(0xFFE8B93C) else Color.Transparent)
                    .focusable()
                    .clickable { onToggleFavorite() }
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyUp &&
                            (event.key == Key.Enter || event.key == Key.DirectionCenter)
                        ) {
                            onToggleFavorite()
                            true
                        } else false
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFavorite) "★" else "☆",
                    color = if (isFavorite) Color(0xFF1A1A1A) else subColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ChannelGridCard(
    channel: Channel,
    isDark: Boolean = true,
    isFocused: Boolean,
    isFavorite: Boolean,
    accent: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val cardColor = if (isDark) ByteTheme.DarkCard else ByteTheme.LightCard
    val focusBg = if (isDark) ByteTheme.DarkFocusBg else ByteTheme.LightFocusBg
    val textColor = if (isDark) ByteTheme.DarkText else ByteTheme.LightText
    val subColor = if (isDark) ByteTheme.DarkTextSub else ByteTheme.LightTextSub
    Surface(
        color = if (isFocused) focusBg else cardColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isFocused) Modifier.border(2.dp, accent, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ChannelLogo(
                    channel = channel,
                    modifier = Modifier.size(72.dp),
                    cornerDp = 12.dp,
                    textSp = 20
                )
                if (isFavorite) {
                    Text(
                        text = "★",
                        color = Color(0xFFE8B93C),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color(0xCC000000), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            Text(
                text = channel.name,
                color = if (isFocused) accent else textColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            channel.group?.let { g ->
                Text(
                    text = g,
                    color = subColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
