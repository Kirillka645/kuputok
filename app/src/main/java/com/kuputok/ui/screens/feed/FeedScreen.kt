package com.kuputok.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.models.FeedSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun FeedScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val feed by vm.feed.collectAsState()

    val keywordCount by rememberState(vm, PreferenceKeys.KEYWORD_BLACKLIST, PreferenceKeys.KEYWORD_WHITELIST)
    val hashtagCount by rememberState(vm, PreferenceKeys.HASHTAG_BLACKLIST, PreferenceKeys.HASHTAG_WHITELIST)
    val authorCount by rememberState(vm, PreferenceKeys.AUTHOR_BLACKLIST, PreferenceKeys.AUTHOR_WHITELIST)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Лента и фильтры",
            subtitle = "Настройка содержания ленты",
            onBack = { navController.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoBanner(
                text = "Правила фильтрации применяются в Умной ленте KupuTok и к сохранённым видео. " +
                    "Лента официального приложения TikTok формируется серверами платформы и не может " +
                    "изменяться этим приложением."
            )

            SectionHeader("Содержание ленты")
            SettingSwitchCard(
                title = "Скрыть рекламу",
                description = "Исключать рекламные публикации",
                checked = feed.hideAds,
                onCheckedChange = { c -> vm.setFeed { it.copy(hideAds = c) } },
                icon = Icons.Filled.AdsClick
            )
            SettingSwitchCard(
                title = "Скрыть LIVE",
                description = "Исключать прямые трансляции",
                checked = feed.hideLive,
                onCheckedChange = { c -> vm.setFeed { it.copy(hideLive = c) } },
                icon = Icons.Filled.LiveTv
            )
            SettingSwitchCard(
                title = "Скрыть истории",
                description = "Исключать Stories",
                checked = feed.hideStories,
                onCheckedChange = { c -> vm.setFeed { it.copy(hideStories = c) } },
                icon = Icons.Filled.HistoryToggleOff
            )
            SettingSwitchCard(
                title = "Скрыть фото-посты",
                description = "Исключать публикации-фотографии",
                checked = feed.hidePhotoPosts,
                onCheckedChange = { c -> vm.setFeed { it.copy(hidePhotoPosts = c) } },
                icon = Icons.Filled.Photo
            )

            SectionHeader("Фильтры контента")
            SettingActionCard(
                title = "Ключевые слова",
                description = "Чёрный и белый списки",
                icon = Icons.Filled.TextFields,
                value = "$keywordCount",
                onClick = { navController.navigateSingle(Routes.FILTER_KEYWORD) }
            )
            SettingActionCard(
                title = "Хештеги",
                description = "Скрывать или разрешать теги",
                icon = Icons.Filled.Tag,
                value = "$hashtagCount",
                onClick = { navController.navigateSingle(Routes.FILTER_HASHTAG) }
            )
            SettingActionCard(
                title = "Авторы",
                description = "Скрывать публикации авторов",
                icon = Icons.Filled.PersonOff,
                value = "$authorCount",
                onClick = { navController.navigateSingle(Routes.FILTER_AUTHOR) }
            )

            SettingSwitchCard(
                title = "Фильтр по ключевым словам",
                description = "Применять правила ключевых слов",
                checked = feed.keywordFilterEnabled,
                onCheckedChange = { c -> vm.setFeed { it.copy(keywordFilterEnabled = c) } },
                icon = Icons.Filled.FilterAlt
            )
            SettingSwitchCard(
                title = "Фильтр по хештегам",
                description = "Применять правила хештегов",
                checked = feed.hashtagFilterEnabled,
                onCheckedChange = { c -> vm.setFeed { it.copy(hashtagFilterEnabled = c) } },
                icon = Icons.Filled.Tag
            )
            SettingSwitchCard(
                title = "Фильтр по авторам",
                description = "Применять правила авторов",
                checked = feed.authorFilterEnabled,
                onCheckedChange = { c -> vm.setFeed { it.copy(authorFilterEnabled = c) } },
                icon = Icons.Filled.PersonSearch
            )

            SectionHeader("Пороговые значения")
            SettingSliderCard(
                title = "Минимум лайков",
                value = feed.minLikes.toFloat(),
                onValueChange = { v -> vm.setFeed { it.copy(minLikes = v.toInt()) } },
                valueRange = 0f..1_000_000f,
                steps = 9,
                description = "Показывать видео с числом лайков не ниже",
                valueLabel = { formatCount(it.toLong()) },
                icon = Icons.Filled.ThumbUp
            )
            SettingSliderCard(
                title = "Минимум просмотров",
                value = feed.minViews.toFloat(),
                onValueChange = { v -> vm.setFeed { it.copy(minViews = v.toInt()) } },
                valueRange = 0f..10_000_000f,
                steps = 9,
                description = "Показывать видео с числом просмотров не ниже",
                valueLabel = { formatCount(it.toLong()) },
                icon = Icons.Filled.Visibility
            )

            SectionHeader("Дополнительно")
            SettingSwitchCard(
                title = "Скрывать просмотренные",
                description = "Убирать из выдачи уже просмотренное",
                checked = feed.hideWatched,
                onCheckedChange = { c -> vm.setFeed { it.copy(hideWatched = c) } },
                icon = Icons.Filled.VisibilityOff
            )
            SettingSwitchCard(
                title = "Показывать дату публикации",
                description = "Дата рядом с видео",
                checked = feed.showPublishDate,
                onCheckedChange = { c -> vm.setFeed { it.copy(showPublishDate = c) } },
                icon = Icons.Filled.Event
            )
            SettingSwitchCard(
                title = "Умная лента",
                description = "Собственная лента с применением правил",
                checked = feed.smartFeedEnabled,
                onCheckedChange = { c -> vm.setFeed { it.copy(smartFeedEnabled = c) } },
                icon = Icons.Filled.AutoAwesome
            )
            SettingActionCard(
                title = "Открыть Умную ленту",
                description = "Проверить правила на сохранённых видео",
                icon = Icons.Filled.PlaylistPlay,
                onClick = { navController.navigateSingle(Routes.SMART_FEED) }
            )

            SettingActionCard(
                title = "Сбросить настройки ленты",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = { vm.setFeed { FeedSettings() } }
            )
        }
    }
}

@Composable
private fun rememberState(
    vm: SettingsViewModel,
    blackKey: String,
    whiteKey: String
): androidx.compose.runtime.State<Int> {
    val black = androidx.compose.runtime.remember(blackKey) { vm.filterList(blackKey) }
        .collectAsState()
    val white = androidx.compose.runtime.remember(whiteKey) { vm.filterList(whiteKey) }
        .collectAsState()
    return androidx.compose.runtime.remember(black.value, white.value) {
        androidx.compose.runtime.mutableIntStateOf(black.value.size + white.value.size)
    }
}

fun formatCount(value: Long): String = when {
    value >= 1_000_000 -> "${value / 1_000_000}M"
    value >= 1_000 -> "${value / 1_000}K"
    else -> value.toString()
}