package com.kuputok.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

/**
 * Типизированный доступ к настройкам KupuTok поверх DataStore.
 */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    // ---------- VIDEO ----------
    val videoSettings: Flow<VideoSettings> = dataStore.data.map { p ->
        VideoSettings(
            speed = VideoSettings.clampSpeed(p.stringPref(PreferenceKeys.VIDEO_SPEED, "1.0")?.toFloatOrNull() ?: 1.0f),
            defaultSpeed = VideoSettings.clampSpeed(p.stringPref(PreferenceKeys.DEFAULT_VIDEO_SPEED, "1.0")?.toFloatOrNull() ?: 1.0f),
            autoRepeat = p.boolPref(PreferenceKeys.AUTO_REPEAT, false),
            pictureInPicture = p.boolPref(PreferenceKeys.PICTURE_IN_PICTURE, true),
            quality = p.stringPref(PreferenceKeys.VIDEO_QUALITY, "auto") ?: "auto",
            brightnessGesture = p.boolPref(PreferenceKeys.BRIGHTNESS_GESTURE, true),
            volumeGesture = p.boolPref(PreferenceKeys.VOLUME_GESTURE, true),
            rememberSpeed = p.boolPref(PreferenceKeys.REMEMBER_SPEED, true),
            subtitleTranslation = p.boolPref(PreferenceKeys.SUBTITLE_TRANSLATION, false),
            focusMode = p.boolPref(PreferenceKeys.FOCUS_MODE, false),
            resumePosition = p.boolPref(PreferenceKeys.RESUME_POSITION, true)
        )
    }

    suspend fun updateVideoSettings(s: VideoSettings) {
        dataStore.edit { p ->
            p[stringPreferencesKey(PreferenceKeys.VIDEO_SPEED)] = VideoSettings.clampSpeed(s.speed).toString()
            p[stringPreferencesKey(PreferenceKeys.DEFAULT_VIDEO_SPEED)] = VideoSettings.clampSpeed(s.defaultSpeed).toString()
            p[boolKey(PreferenceKeys.AUTO_REPEAT)] = s.autoRepeat
            p[boolKey(PreferenceKeys.PICTURE_IN_PICTURE)] = s.pictureInPicture
            p[stringPreferencesKey(PreferenceKeys.VIDEO_QUALITY)] = s.quality
            p[boolKey(PreferenceKeys.BRIGHTNESS_GESTURE)] = s.brightnessGesture
            p[boolKey(PreferenceKeys.VOLUME_GESTURE)] = s.volumeGesture
            p[boolKey(PreferenceKeys.REMEMBER_SPEED)] = s.rememberSpeed
            p[boolKey(PreferenceKeys.SUBTITLE_TRANSLATION)] = s.subtitleTranslation
            p[boolKey(PreferenceKeys.FOCUS_MODE)] = s.focusMode
            p[boolKey(PreferenceKeys.RESUME_POSITION)] = s.resumePosition
        }
    }

    // ---------- FEED ----------
    val feedSettings: Flow<FeedSettings> = dataStore.data.map { p ->
        FeedSettings(
            hideAds = p.boolPref(PreferenceKeys.HIDE_ADS, true),
            hideLive = p.boolPref(PreferenceKeys.HIDE_LIVE, false),
            hideStories = p.boolPref(PreferenceKeys.HIDE_STORIES, false),
            hidePhotoPosts = p.boolPref(PreferenceKeys.HIDE_PHOTO_POSTS, false),
            keywordFilterEnabled = p.boolPref(PreferenceKeys.KEYWORD_FILTER_ENABLED, false),
            hashtagFilterEnabled = p.boolPref(PreferenceKeys.HASHTAG_FILTER_ENABLED, false),
            authorFilterEnabled = p.boolPref(PreferenceKeys.AUTHOR_FILTER_ENABLED, false),
            minLikes = p.intPref(PreferenceKeys.MIN_LIKES, 0),
            minViews = p.intPref(PreferenceKeys.MIN_VIEWS, 0),
            hideWatched = p.boolPref(PreferenceKeys.HIDE_WATCHED, false),
            hideLongVideos = p.boolPref(PreferenceKeys.HIDE_LONG_VIDEOS, false),
            showPublishDate = p.boolPref(PreferenceKeys.SHOW_PUBLISH_DATE, false),
            smartFeedEnabled = p.boolPref(PreferenceKeys.SMART_FEED_ENABLED, false)
        )
    }

    suspend fun updateFeedSettings(s: FeedSettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.HIDE_ADS)] = s.hideAds
            p[boolKey(PreferenceKeys.HIDE_LIVE)] = s.hideLive
            p[boolKey(PreferenceKeys.HIDE_STORIES)] = s.hideStories
            p[boolKey(PreferenceKeys.HIDE_PHOTO_POSTS)] = s.hidePhotoPosts
            p[boolKey(PreferenceKeys.KEYWORD_FILTER_ENABLED)] = s.keywordFilterEnabled
            p[boolKey(PreferenceKeys.HASHTAG_FILTER_ENABLED)] = s.hashtagFilterEnabled
            p[boolKey(PreferenceKeys.AUTHOR_FILTER_ENABLED)] = s.authorFilterEnabled
            p[intKey(PreferenceKeys.MIN_LIKES)] = s.minLikes
            p[intKey(PreferenceKeys.MIN_VIEWS)] = s.minViews
            p[boolKey(PreferenceKeys.HIDE_WATCHED)] = s.hideWatched
            p[boolKey(PreferenceKeys.HIDE_LONG_VIDEOS)] = s.hideLongVideos
            p[boolKey(PreferenceKeys.SHOW_PUBLISH_DATE)] = s.showPublishDate
            p[boolKey(PreferenceKeys.SMART_FEED_ENABLED)] = s.smartFeedEnabled
        }
    }

    // ---------- APPEARANCE ----------
    val appearanceSettings: Flow<AppearanceSettings> = dataStore.data.map { p ->
        AppearanceSettings(
            themeMode = when (p.intPref(PreferenceKeys.THEME_MODE, 0)) {
                1 -> ThemeMode.LIGHT
                2 -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            },
            dynamicColors = p.boolPref(PreferenceKeys.DYNAMIC_COLORS, true),
            amoledTheme = p.boolPref(PreferenceKeys.AMOLED_THEME, false),
            accentColorName = p.stringPref(PreferenceKeys.ACCENT_COLOR_NAME, "Purple") ?: "Purple",
            accentColorValue = p.stringPref(PreferenceKeys.ACCENT_COLOR, null)?.toLongOrNull() ?: 0xFF9C27B0,
            iconPack = p.stringPref(PreferenceKeys.ICON_PACK, "Default") ?: "Default",
            transparencyLevel = (p.stringPref(PreferenceKeys.TRANSPARENCY_LEVEL, "1.0")?.toFloatOrNull() ?: 1.0f)
                .coerceIn(0.3f, 1.0f),
            oledBurnInProtection = p.boolPref(PreferenceKeys.OLED_BURN_IN_PROTECTION, false),
            uiScale = (p.stringPref(PreferenceKeys.UI_SCALE, "1.0")?.toFloatOrNull() ?: 1.0f)
                .coerceIn(0.8f, 1.3f),
            animationsEnabled = p.boolPref(PreferenceKeys.ANIMATIONS_ENABLED, true)
        )
    }

    suspend fun updateAppearanceSettings(s: AppearanceSettings) {
        dataStore.edit { p ->
            p[intKey(PreferenceKeys.THEME_MODE)] = when (s.themeMode) {
                ThemeMode.SYSTEM -> 0
                ThemeMode.LIGHT -> 1
                ThemeMode.DARK -> 2
            }
            p[boolKey(PreferenceKeys.DYNAMIC_COLORS)] = s.dynamicColors
            p[boolKey(PreferenceKeys.AMOLED_THEME)] = s.amoledTheme
            p[stringPreferencesKey(PreferenceKeys.ACCENT_COLOR_NAME)] = s.accentColorName
            p[stringPreferencesKey(PreferenceKeys.ACCENT_COLOR)] = s.accentColorValue.toString()
            p[stringPreferencesKey(PreferenceKeys.ICON_PACK)] = s.iconPack
            p[stringPreferencesKey(PreferenceKeys.TRANSPARENCY_LEVEL)] = s.transparencyLevel.toString()
            p[boolKey(PreferenceKeys.OLED_BURN_IN_PROTECTION)] = s.oledBurnInProtection
            p[stringPreferencesKey(PreferenceKeys.UI_SCALE)] = s.uiScale.toString()
            p[boolKey(PreferenceKeys.ANIMATIONS_ENABLED)] = s.animationsEnabled
        }
    }

    // ---------- PRIVACY ----------
    val privacySettings: Flow<PrivacySettings> = dataStore.data.map { p ->
        PrivacySettings(
            clearHistoryOnExit = p.boolPref(PreferenceKeys.CLEAR_HISTORY_ON_EXIT, false),
            protectSettings = p.boolPref(PreferenceKeys.PROTECT_SETTINGS, false),
            biometricAuth = p.boolPref(PreferenceKeys.BIOMETRIC_AUTH, false),
            hideUiElements = p.boolPref(PreferenceKeys.HIDE_UI_ELEMENTS, false),
            localHistoryEnabled = p.boolPref(PreferenceKeys.LOCAL_HISTORY_ENABLED, true),
            analyticsDisabled = true
        )
    }

    suspend fun updatePrivacySettings(s: PrivacySettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.CLEAR_HISTORY_ON_EXIT)] = s.clearHistoryOnExit
            p[boolKey(PreferenceKeys.PROTECT_SETTINGS)] = s.protectSettings
            p[boolKey(PreferenceKeys.BIOMETRIC_AUTH)] = s.biometricAuth
            p[boolKey(PreferenceKeys.HIDE_UI_ELEMENTS)] = s.hideUiElements
            p[boolKey(PreferenceKeys.LOCAL_HISTORY_ENABLED)] = s.localHistoryEnabled
        }
    }

    // ---------- NOTIFICATIONS ----------
    val notificationSettings: Flow<NotificationSettings> = dataStore.data.map { p ->
        NotificationSettings(
            generalEnabled = p.boolPref(PreferenceKeys.NOTIFICATIONS_ENABLED, true),
            updateNotifications = p.boolPref(PreferenceKeys.UPDATE_NOTIFICATIONS, true),
            downloadNotifications = p.boolPref(PreferenceKeys.DOWNLOAD_NOTIFICATIONS, true),
            telegramNotifications = p.boolPref(PreferenceKeys.TELEGRAM_NOTIFICATIONS, true),
            soundEnabled = p.boolPref(PreferenceKeys.NOTIFICATION_SOUND, true),
            vibrationEnabled = p.boolPref(PreferenceKeys.NOTIFICATION_VIBRATION, true)
        )
    }

    suspend fun updateNotificationSettings(s: NotificationSettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.NOTIFICATIONS_ENABLED)] = s.generalEnabled
            p[boolKey(PreferenceKeys.UPDATE_NOTIFICATIONS)] = s.updateNotifications
            p[boolKey(PreferenceKeys.DOWNLOAD_NOTIFICATIONS)] = s.downloadNotifications
            p[boolKey(PreferenceKeys.TELEGRAM_NOTIFICATIONS)] = s.telegramNotifications
            p[boolKey(PreferenceKeys.NOTIFICATION_SOUND)] = s.soundEnabled
            p[boolKey(PreferenceKeys.NOTIFICATION_VIBRATION)] = s.vibrationEnabled
        }
    }

    // ---------- DOWNLOADS ----------
    val downloadSettings: Flow<DownloadSettings> = dataStore.data.map { p ->
        DownloadSettings(
            enabled = p.boolPref(PreferenceKeys.DOWNLOAD_ENABLED, true),
            defaultQuality = p.stringPref(PreferenceKeys.DOWNLOAD_QUALITY, "720p") ?: "720p",
            format = p.stringPref(PreferenceKeys.DOWNLOAD_FORMAT, "mp4") ?: "mp4",
            downloadPath = p.stringPref(PreferenceKeys.DOWNLOAD_PATH, "Download/KupuTok") ?: "Download/KupuTok",
            audioOnly = p.boolPref(PreferenceKeys.DOWNLOAD_AUDIO, false),
            saveImages = p.boolPref(PreferenceKeys.DOWNLOAD_IMAGES, true),
            saveOwnPosts = p.boolPref(PreferenceKeys.DOWNLOAD_SAVE_OWN, true),
            wifiOnly = p.boolPref(PreferenceKeys.DOWNLOAD_WIFI_ONLY, false)
        )
    }

    suspend fun updateDownloadSettings(s: DownloadSettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.DOWNLOAD_ENABLED)] = s.enabled
            p[stringPreferencesKey(PreferenceKeys.DOWNLOAD_QUALITY)] = s.defaultQuality
            p[stringPreferencesKey(PreferenceKeys.DOWNLOAD_FORMAT)] = s.format
            p[stringPreferencesKey(PreferenceKeys.DOWNLOAD_PATH)] = s.downloadPath
            p[boolKey(PreferenceKeys.DOWNLOAD_AUDIO)] = s.audioOnly
            p[boolKey(PreferenceKeys.DOWNLOAD_IMAGES)] = s.saveImages
            p[boolKey(PreferenceKeys.DOWNLOAD_SAVE_OWN)] = s.saveOwnPosts
            p[boolKey(PreferenceKeys.DOWNLOAD_WIFI_ONLY)] = s.wifiOnly
        }
    }

    // ---------- TELEGRAM ----------
    val telegramSettings: Flow<TelegramSettings> = dataStore.data.map { p ->
        TelegramSettings(
            notificationsEnabled = p.boolPref(PreferenceKeys.TELEGRAM_NOTIFICATIONS, true),
            channelUrl = "https://t.me/KupuTOK",
            channelName = "@KupuTOK",
            lastChecked = p.stringPref(PreferenceKeys.TELEGRAM_LAST_CHECKED, "0")?.toLongOrNull() ?: 0L
        )
    }

    suspend fun setTelegramNotificationEnabled(enabled: Boolean) {
        dataStore.edit { p -> p[boolKey(PreferenceKeys.TELEGRAM_NOTIFICATIONS)] = enabled }
    }

    // ---------- UPDATES ----------
    val updateSettings: Flow<UpdateSettings> = dataStore.data.map { p ->
        UpdateSettings(
            autoCheck = p.boolPref(PreferenceKeys.AUTO_CHECK_UPDATES, true),
            channel = p.stringPref(PreferenceKeys.UPDATE_CHANNEL, "stable") ?: "stable",
            lastCheck = p.stringPref(PreferenceKeys.LAST_UPDATE_CHECK, "0")?.toLongOrNull() ?: 0L
        )
    }

    suspend fun updateUpdateSettings(s: UpdateSettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.AUTO_CHECK_UPDATES)] = s.autoCheck
            p[stringPreferencesKey(PreferenceKeys.UPDATE_CHANNEL)] = s.channel
            p[stringPreferencesKey(PreferenceKeys.LAST_UPDATE_CHECK)] = s.lastCheck.toString()
        }
    }

    // ---------- EXTRAS ----------
    val extrasSettings: Flow<ExtrasSettings> = dataStore.data.map { p ->
        ExtrasSettings(
            regionSwitcher = p.boolPref(PreferenceKeys.REGION_SWITCHER, false),
            selectedRegion = p.stringPref(PreferenceKeys.SELECTED_REGION, "auto") ?: "auto",
            oledBurnInProtection = p.boolPref(PreferenceKeys.OLED_BURN_IN_PROTECTION, false),
            streakAutomation = p.boolPref(PreferenceKeys.STREAK_AUTOMATION, false),
            smartFeed = p.boolPref(PreferenceKeys.SMART_FEED, false),
            videoCollections = p.boolPref(PreferenceKeys.VIDEO_COLLECTIONS, true),
            subtitleTranslation = p.boolPref(PreferenceKeys.SUBTITLE_TRANSLATION, false),
            watchPositionRemembering = p.boolPref(PreferenceKeys.WATCH_POSITION_REMEMBERING, true),
            favoritesManager = p.boolPref(PreferenceKeys.FAVORITES_MANAGER, true),
            videoNotes = p.boolPref(PreferenceKeys.VIDEO_NOTES, true),
            commentExtensions = p.boolPref(PreferenceKeys.COMMENT_EXTENSIONS, false)
        )
    }

    suspend fun updateExtrasSettings(s: ExtrasSettings) {
        dataStore.edit { p ->
            p[boolKey(PreferenceKeys.REGION_SWITCHER)] = s.regionSwitcher
            p[stringPreferencesKey(PreferenceKeys.SELECTED_REGION)] = s.selectedRegion
            p[boolKey(PreferenceKeys.OLED_BURN_IN_PROTECTION)] = s.oledBurnInProtection
            p[boolKey(PreferenceKeys.STREAK_AUTOMATION)] = s.streakAutomation
            p[boolKey(PreferenceKeys.SMART_FEED)] = s.smartFeed
            p[boolKey(PreferenceKeys.VIDEO_COLLECTIONS)] = s.videoCollections
            p[boolKey(PreferenceKeys.SUBTITLE_TRANSLATION)] = s.subtitleTranslation
            p[boolKey(PreferenceKeys.WATCH_POSITION_REMEMBERING)] = s.watchPositionRemembering
            p[boolKey(PreferenceKeys.FAVORITES_MANAGER)] = s.favoritesManager
            p[boolKey(PreferenceKeys.VIDEO_NOTES)] = s.videoNotes
            p[boolKey(PreferenceKeys.COMMENT_EXTENSIONS)] = s.commentExtensions
        }
    }

    // ---------- FILTER LISTS ----------
    fun filterList(key: String): Flow<List<String>> =
        dataStore.data.map { p -> p.stringPref(key, "[]").toJsonList() }

    suspend fun addFilterValue(key: String, value: String) {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return
        dataStore.edit { p ->
            val current = p.stringPref(key, "[]").toJsonList().toMutableList()
            if (current.none { it.equals(trimmed, ignoreCase = true) }) {
                current.add(trimmed)
                p[stringPreferencesKey(key)] = JSONArray(current).toString()
            }
        }
    }

    suspend fun removeFilterValue(key: String, value: String) {
        dataStore.edit { p ->
            val current = p.stringPref(key, "[]").toJsonList().toMutableList()
            current.removeAll { it.equals(value, ignoreCase = true) }
            p[stringPreferencesKey(key)] = JSONArray(current).toString()
        }
    }

    suspend fun clearFilterList(key: String) {
        dataStore.edit { p -> p[stringPreferencesKey(key)] = "[]" }
    }

    // ---------- MISC ----------
    suspend fun setBoolean(key: String, value: Boolean) {
        dataStore.edit { p -> p[boolKey(key)] = value }
    }

    suspend fun setInt(key: String, value: Int) {
        dataStore.edit { p -> p[intKey(key)] = value }
    }

    suspend fun setString(key: String, value: String) {
        dataStore.edit { p -> p[stringPreferencesKey(key)] = value }
    }

    fun getBoolean(key: String, default: Boolean): Flow<Boolean> =
        dataStore.data.map { it.boolPref(key, default) }

    fun getInt(key: String, default: Int): Flow<Int> =
        dataStore.data.map { it.intPref(key, default) }

    fun getString(key: String, default: String): Flow<String> =
        dataStore.data.map { it.stringPref(key, default) ?: default }

    suspend fun isFirstLaunch(): Boolean =
        dataStore.data.first().boolPref(PreferenceKeys.FIRST_LAUNCH, true)

    suspend fun markLaunched() = setBoolean(PreferenceKeys.FIRST_LAUNCH, false)

    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }

    /** Удаляет ключ любого типа — используется для сброса секции к значениям по умолчанию. */
    suspend fun removePreferenceKey(key: String) {
        dataStore.edit { p ->
            p.remove(stringPreferencesKey(key))
            p.remove(androidx.datastore.preferences.core.booleanPreferencesKey(key))
            p.remove(intPreferencesKey(key))
        }
    }

    // ratios for stats
    val stats: Flow<Map<String, Int>> = dataStore.data.map { p ->
        mapOf(
            "saved" to 0,
            "filtered" to p.intPref(PreferenceKeys.STAT_TOTAL_FILTERED, 0),
            "downloads" to p.intPref(PreferenceKeys.STAT_TOTAL_DOWNLOADS, 0)
        )
    }

    companion object {
        private fun boolKey(key: String) = androidx.datastore.preferences.core.booleanPreferencesKey(key)
        private fun intKey(key: String) = intPreferencesKey(key)
    }
}

// ---- Вспомогательные расширения ----

internal fun Preferences.boolPref(key: String, default: Boolean): Boolean =
    this[androidx.datastore.preferences.core.booleanPreferencesKey(key)] ?: default

internal fun Preferences.intPref(key: String, default: Int): Int =
    this[intPreferencesKey(key)] ?: default

internal fun Preferences.stringPref(key: String, default: String?): String? =
    this[stringPreferencesKey(key)] ?: default

internal fun String?.toJsonList(): List<String> {
    if (this.isNullOrBlank()) return emptyList()
    return try {
        val arr = JSONArray(this)
        List(arr.length()) { i -> arr.getString(i) }
    } catch (_: Exception) {
        emptyList()
    }
}