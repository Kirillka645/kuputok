package com.kuputok.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.model.SavedVideo
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.LibraryViewModel
import com.kuputok.ui.viewmodel.SettingsViewModel

/**
 * Умная лента KupuTok — собственный поток сохранённых видео,
 * к которому применяются все правила фильтрации.
 */
@Composable
fun SmartFeedScreen(navController: NavHostController) {
    val settings: SettingsViewModel = viewModel()
    val library: LibraryViewModel = viewModel()

    val feed by settings.feed.collectAsState()
    val allVideos by library.savedVideos.collectAsState()
    val filtersCount by settings.filtersCount.collectAsState()

    val keywordsHide by remember { settings.filterList(PreferenceKeys.KEYWORD_BLACKLIST) }.collectAsState()
    val keywordsAllow by remember { settings.filterList(PreferenceKeys.KEYWORD_WHITELIST) }.collectAsState()
    val hashtagsHide by remember { settings.filterList(PreferenceKeys.HASHTAG_BLACKLIST) }.collectAsState()
    val hashtagsAllow by remember { settings.filterList(PreferenceKeys.HASHTAG_WHITELIST) }.collectAsState()
    val authorsHide by remember { settings.filterList(PreferenceKeys.AUTHOR_BLACKLIST) }.collectAsState()
    val authorsAllow by remember { settings.filterList(PreferenceKeys.AUTHOR_WHITELIST) }.collectAsState()

    val filtered = remember(
        allVideos, feed, keywordsHide, keywordsAllow,
        hashtagsHide, hashtagsAllow, authorsHide, authorsAllow
    ) {
        applyFeedRules(
            videos = allVideos,
            feed = feed,
            keywordsHide = keywordsHide,
            keywordsAllow = keywordsAllow,
            hashtagsHide = hashtagsHide,
            hashtagsAllow = hashtagsAllow,
            authorsHide = authorsHide,
            authorsAllow = authorsAllow
        )
    }

    val hiddenCount = allVideos.size - filtered.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KupuTopBar(
            title = "Умная лента",
            subtitle = "Показано ${filtered.size} из ${allVideos.size} • скрыто $hiddenCount",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InfoBanner(
                    text = "Умная лента применяет ваши правила (ключевые слова, хештеги, авторы, " +
                        "пороги лайков/просмотров) к библиотеке KupuTok. Сохраняйте видео в разделе " +
                        "«Библиотека», чтобы они попадали в ленту."
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill("${filtered.size}", "В ленте", Modifier.weight(1f))
                    StatPill("$hiddenCount", "Скрыто правилами", Modifier.weight(1f))
                    StatPill("$filtersCount", "Правил", Modifier.weight(1f))
                }
            }

            if (allVideos.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.AutoAwesome,
                        title = "Лента пока пуста",
                        subtitle = "Добавьте видео в библиотеку — и правила фильтрации начнут работать.",
                        actionLabel = "Открыть библиотеку",
                        onAction = { navController.navigateSingle(Routes.LIBRARY) }
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.PlaylistPlay,
                        title = "Все видео скрыты",
                        subtitle = "Правила фильтрации скрывают все сохранённые видео. Смягчите правила.",
                        actionLabel = "Настроить фильтры",
                        onAction = { navController.navigateSingle(Routes.FEED) }
                    )
                }
            }

            items(filtered) { video ->
                SmartFeedCard(
                    video = video,
                    showDate = feed.showPublishDate,
                    onFavorite = { library.toggleFavorite(video) },
                    onDelete = { library.delete(video) }
                )
            }
        }
    }

    library.message.collectAsState().value?.let { message ->
        LaunchedEffect(message) {
            library.consumeMessage()
        }
    }
}

@Composable
private fun SmartFeedCard(
    video: SavedVideo,
    showDate: Boolean,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "@${video.author.ifBlank { "без автора" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (video.isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Избранное",
                        tint = if (video.isFavorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
            if (video.hashtags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    video.hashtags.joinToString(" ") { if (it.startsWith("#")) it else "#$it" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (video.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Заметка: ${video.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            if (showDate) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Сохранено: ${formatShortDate(video.savedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

fun applyFeedRules(
    videos: List<SavedVideo>,
    feed: com.kuputok.data.preferences.models.FeedSettings,
    keywordsHide: List<String>,
    keywordsAllow: List<String>,
    hashtagsHide: List<String>,
    hashtagsAllow: List<String>,
    authorsHide: List<String>,
    authorsAllow: List<String>
): List<SavedVideo> {
    return videos.filter { video ->
        val text = "${video.title} ${video.note}".lowercase()
        val tags = video.hashtags.map { it.lowercase().removePrefix("#") }
        val author = video.author.lowercase().removePrefix("@")

        // Белые списки: если заданы — видео должно соответствовать хотя бы одному
        if (feed.keywordFilterEnabled && keywordsAllow.isNotEmpty()) {
            val allowed = keywordsAllow.any { text.contains(it.lowercase()) }
            if (!allowed) return@filter false
        }
        if (feed.hashtagFilterEnabled && hashtagsAllow.isNotEmpty()) {
            val allowed = hashtagsAllow.any { tag ->
                tags.contains(tag.lowercase().removePrefix("#"))
            }
            if (!allowed) return@filter false
        }
        if (feed.authorFilterEnabled && authorsAllow.isNotEmpty()) {
            val allowed = authorsAllow.any { author.contains(it.lowercase().removePrefix("@")) }
            if (!allowed) return@filter false
        }

        // Чёрные списки
        if (feed.keywordFilterEnabled && keywordsHide.any { text.contains(it.lowercase()) }) {
            return@filter false
        }
        if (feed.hashtagFilterEnabled && hashtagsHide.any { tag ->
                tags.contains(tag.lowercase().removePrefix("#"))
            }) {
            return@filter false
        }
        if (feed.authorFilterEnabled && authorsHide.any { author.contains(it.lowercase().removePrefix("@")) }) {
            return@filter false
        }

        // Пороги
        if (feed.minLikes > 0 && video.likes < feed.minLikes) return@filter false
        if (feed.minViews > 0 && video.views < feed.minViews) return@filter false

        // Скрыть просмотренные
        if (feed.hideWatched && video.watched) return@filter false

        true
    }
}

fun formatShortDate(timestamp: Long): String {
    val format = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
    return format.format(java.util.Date(timestamp))
}
