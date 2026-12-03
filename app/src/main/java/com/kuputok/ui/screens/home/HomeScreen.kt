package com.kuputok.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.ui.icons.KupuLogoImage
import com.kuputok.BuildConfig
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.models.VideoSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.icons.KupuIcons
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.LibraryViewModel
import com.kuputok.ui.viewmodel.SettingsViewModel

private data class SectionTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun HomeScreen(navController: NavHostController) {
    val settings: SettingsViewModel = viewModel()
    val library: LibraryViewModel = viewModel()

    val feed by settings.feed.collectAsState()
    val video by settings.video.collectAsState()
    val savedCount by library.savedCount.collectAsState()
    val filtersCount by settings.filtersCount.collectAsState()

    // Редактор интерфейса
    val hideHero by remember { settings.repository.getBoolean(PreferenceKeys.UI_HIDE_HERO, false) }
        .collectAsState(initial = false)
    val hideSearch by remember { settings.repository.getBoolean(PreferenceKeys.UI_HIDE_SEARCH, false) }
        .collectAsState(initial = false)
    val hideStats by remember { settings.repository.getBoolean(PreferenceKeys.UI_HIDE_STATS, false) }
        .collectAsState(initial = false)
    val hideTelegram by remember { settings.repository.getBoolean(PreferenceKeys.UI_HIDE_TELEGRAM, false) }
        .collectAsState(initial = false)

    val sections = remember {
        listOf(
            SectionTile("Видео и плеер", "Скорость, жесты, качество", Icons.Filled.PlayCircle, Routes.VIDEO),
            SectionTile("Лента и фильтры", "Реклама, слова, авторы", Icons.Filled.FilterAlt, Routes.FEED),
            SectionTile("Скачивание", "Менеджер загрузок", Icons.Filled.Download, Routes.DOWNLOADS),
            SectionTile("Внешний вид", "Темы, AMOLED, цвета", Icons.Filled.Palette, Routes.APPEARANCE),
            SectionTile("Персонализация", "Иконки, прозрачность", Icons.Filled.Tune, Routes.PERSONALIZATION),
            SectionTile("Приватность", "История, защита", Icons.Filled.Shield, Routes.PRIVACY),
            SectionTile("Уведомления", "Обновления и загрузки", Icons.Filled.Notifications, Routes.NOTIFICATIONS),
            SectionTile("Дополнительно", "Регион, OLED, серии", Icons.Filled.AutoAwesome, Routes.EXTRAS),
            SectionTile("Библиотека", "Коллекции и заметки", Icons.Filled.CollectionsBookmark, Routes.LIBRARY),
            SectionTile("Telegram", "@KupuTOK", KupuIcons.Telegram, Routes.TELEGRAM),
            SectionTile("Обновления", "Новые версии", Icons.Filled.SystemUpdate, Routes.UPDATES),
            SectionTile("О приложении", "Версия и лицензии", Icons.Filled.Info, Routes.ABOUT)
        )
    }

    val activeToggles = listOf(
        feed.hideAds, feed.hideLive, feed.hideStories, feed.hidePhotoPosts,
        video.autoRepeat, video.pictureInPicture, video.rememberSpeed
    ).count { it } + filtersCount

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 52.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---- Hero ----
        if (!hideHero) item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1B1035), Color(0xFF3A1C71), Color(0xFF667EEA))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        KupuLogoImage(Modifier.size(44.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "KupuTok",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Твой TikTok. Твои правила.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    StatusBadge(
                        text = "v${BuildConfig.VERSION_NAME}",
                        color = Color(0xFF25F4EE)
                    )
                }
            }
        }

        // ---- Search ----
        if (!hideSearch) item(span = { GridItemSpan(2) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { navController.navigateSingle(Routes.SEARCH) },
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Поиск по настройкам…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // ---- Stats ----
        if (!hideStats) item(span = { GridItemSpan(2) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatPill(value = "$activeToggles", label = "Активных\nнастроек", modifier = Modifier.weight(1f))
                StatPill(value = "$filtersCount", label = "Правил\nфильтрации", modifier = Modifier.weight(1f))
                StatPill(value = "$savedCount", label = "Сохранено\nвидео", modifier = Modifier.weight(1f))
            }
        }

        // ---- Quick toggles ----
        item(span = { GridItemSpan(2) }) {
            SectionHeader(title = "Быстрые настройки", subtitle = "В один тап")
        }
        item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingSwitchCard(
                    title = "Скрыть рекламу",
                    description = "Рекламные публикации в ленте",
                    checked = feed.hideAds,
                    onCheckedChange = { c -> settings.setFeed { it.copy(hideAds = c) } },
                    icon = Icons.Filled.AdsClick
                )
                SettingSwitchCard(
                    title = "Скрыть LIVE",
                    description = "Прямые трансляции",
                    checked = feed.hideLive,
                    onCheckedChange = { c -> settings.setFeed { it.copy(hideLive = c) } },
                    icon = Icons.Filled.LiveTv
                )
                SettingSwitchCard(
                    title = "Автоповтор видео",
                    description = "Зациклить воспроизведение",
                    checked = video.autoRepeat,
                    onCheckedChange = { c -> settings.setVideo { it.copy(autoRepeat = c) } },
                    icon = Icons.Filled.Repeat
                )
            }
        }

        // ---- Telegram promo ----
        if (!hideTelegram) item(span = { GridItemSpan(2) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0088CC), Color(0xFF25F4EE))))
                    .clickable { navController.navigateSingle(Routes.TELEGRAM) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        KupuIcons.Telegram,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Telegram KupuTOK",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Новости и обновления @KupuTOK",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // ---- Sections ----
        item(span = { GridItemSpan(2) }) {
            SectionHeader(title = "Все разделы", subtitle = "12 категорий настроек")
        }
        items(sections) { tile ->
            SectionCard(tile = tile, onClick = { navController.navigateSingle(tile.route) })
        }

        item(span = { GridItemSpan(2) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "KupuTok ${BuildConfig.VERSION_NAME} • независимый проект-компаньон",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun SectionCard(tile: SectionTile, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}