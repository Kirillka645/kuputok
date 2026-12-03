package com.kuputok.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.SettingsRepository
import com.kuputok.data.preferences.dataStore
import com.kuputok.data.preferences.models.AppearanceSettings
import com.kuputok.data.preferences.models.DownloadSettings
import com.kuputok.data.preferences.models.ExtrasSettings
import com.kuputok.data.preferences.models.FeedSettings
import com.kuputok.data.preferences.models.NotificationSettings
import com.kuputok.data.preferences.models.PrivacySettings
import com.kuputok.data.preferences.models.TelegramSettings
import com.kuputok.data.preferences.models.ThemeMode
import com.kuputok.data.preferences.models.UpdateSettings
import com.kuputok.data.preferences.models.VideoSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Единая точка доступа к настройкам для всех экранов.
 * Все изменения немедленно сохраняются в DataStore и переживают перезапуск.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    val repository = SettingsRepository(application.dataStore)

    val video: StateFlow<VideoSettings> = repository.videoSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, VideoSettings())

    val feed: StateFlow<FeedSettings> = repository.feedSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, FeedSettings())

    val appearance: StateFlow<AppearanceSettings> = repository.appearanceSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppearanceSettings())

    val privacy: StateFlow<PrivacySettings> = repository.privacySettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, PrivacySettings())

    val notifications: StateFlow<NotificationSettings> = repository.notificationSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, NotificationSettings())

    val downloads: StateFlow<DownloadSettings> = repository.downloadSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, DownloadSettings())

    val telegram: StateFlow<TelegramSettings> = repository.telegramSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, TelegramSettings())

    val updates: StateFlow<UpdateSettings> = repository.updateSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UpdateSettings())

    val extras: StateFlow<ExtrasSettings> = repository.extrasSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, ExtrasSettings())

    // ---- Update helpers ----
    fun setVideo(transform: (VideoSettings) -> VideoSettings) {
        val next = transform(video.value)
        viewModelScope.launch { repository.updateVideoSettings(next) }
    }

    fun setFeed(transform: (FeedSettings) -> FeedSettings) {
        val next = transform(feed.value)
        viewModelScope.launch { repository.updateFeedSettings(next) }
    }

    fun setAppearance(transform: (AppearanceSettings) -> AppearanceSettings) {
        val next = transform(appearance.value)
        viewModelScope.launch { repository.updateAppearanceSettings(next) }
    }

    fun setPrivacy(transform: (PrivacySettings) -> PrivacySettings) {
        val next = transform(privacy.value)
        viewModelScope.launch { repository.updatePrivacySettings(next) }
    }

    fun setNotifications(transform: (NotificationSettings) -> NotificationSettings) {
        val next = transform(notifications.value)
        viewModelScope.launch { repository.updateNotificationSettings(next) }
    }

    fun setDownloads(transform: (DownloadSettings) -> DownloadSettings) {
        val next = transform(downloads.value)
        viewModelScope.launch { repository.updateDownloadSettings(next) }
    }

    fun setTelegramNotifications(enabled: Boolean) {
        viewModelScope.launch { repository.setTelegramNotificationEnabled(enabled) }
    }

    fun setUpdates(transform: (UpdateSettings) -> UpdateSettings) {
        val next = transform(updates.value)
        viewModelScope.launch { repository.updateUpdateSettings(next) }
    }

    fun setExtras(transform: (ExtrasSettings) -> ExtrasSettings) {
        val next = transform(extras.value)
        viewModelScope.launch { repository.updateExtrasSettings(next) }
    }

    fun setThemeMode(mode: ThemeMode) = setAppearance { it.copy(themeMode = mode) }

    fun setAccent(name: String, value: Long) =
        setAppearance { it.copy(accentColorName = name, accentColorValue = value, dynamicColors = false) }

    // ---- Filter list helpers ----
    fun addFilter(key: String, value: String) {
        viewModelScope.launch { repository.addFilterValue(key, value) }
    }

    fun removeFilter(key: String, value: String) {
        viewModelScope.launch { repository.removeFilterValue(key, value) }
    }

    fun clearFilters(key: String) {
        viewModelScope.launch { repository.clearFilterList(key) }
    }

    fun filterList(key: String): StateFlow<List<String>> =
        repository.filterList(key).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Общее число активных правил фильтрации (все списки). */
    val filtersCount: StateFlow<Int> = combine(
        listOf(
            repository.filterList(PreferenceKeys.KEYWORD_BLACKLIST),
            repository.filterList(PreferenceKeys.KEYWORD_WHITELIST),
            repository.filterList(PreferenceKeys.HASHTAG_BLACKLIST),
            repository.filterList(PreferenceKeys.HASHTAG_WHITELIST),
            repository.filterList(PreferenceKeys.AUTHOR_BLACKLIST),
            repository.filterList(PreferenceKeys.AUTHOR_WHITELIST)
        )
    ) { lists -> lists.sumOf { it.size } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    // ---- Reset ----
    fun resetAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    fun resetSection(keys: List<String>) {
        viewModelScope.launch {
            keys.forEach { key ->
                repository.removePreferenceKey(key)
            }
        }
    }
}