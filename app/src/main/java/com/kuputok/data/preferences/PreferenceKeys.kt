package com.kuputok.data.preferences

object PreferenceKeys {
    // Общие
    const val FIRST_LAUNCH = "first_launch"
    const val APP_LANGUAGE = "app_language"

    // Тема и внешний вид
    const val THEME_MODE = "theme_mode" // 0: system, 1: light, 2: dark
    const val DYNAMIC_COLORS = "dynamic_colors"
    const val AMOLED_THEME = "amoled_theme"
    const val ACCENT_COLOR = "accent_color"
    const val ACCENT_COLOR_NAME = "accent_color_name"
    const val ICON_PACK = "icon_pack"
    const val TRANSPARENCY_LEVEL = "transparency_level"
    const val UI_SCALE = "ui_scale"
    const val ANIMATIONS_ENABLED = "animations_enabled"

    // Редактор интерфейса (скрытие блоков главного экрана)
    const val UI_HIDE_HERO = "ui_hide_hero"
    const val UI_HIDE_SEARCH = "ui_hide_search"
    const val UI_HIDE_STATS = "ui_hide_stats"
    const val UI_HIDE_TELEGRAM = "ui_hide_telegram"

    // Видео и проигрыватель
    const val VIDEO_SPEED = "video_speed"
    const val DEFAULT_VIDEO_SPEED = "default_video_speed"
    const val AUTO_REPEAT = "auto_repeat"
    const val PICTURE_IN_PICTURE = "picture_in_picture"
    const val VIDEO_QUALITY = "video_quality"
    const val BRIGHTNESS_GESTURE = "brightness_gesture"
    const val VOLUME_GESTURE = "volume_gesture"
    const val REMEMBER_SPEED = "remember_speed"
    const val RESUME_POSITION = "resume_position"
    const val FOCUS_MODE = "focus_mode"
    const val SUBTITLE_TRANSLATION = "subtitle_translation"

    // Лента и фильтры
    const val HIDE_ADS = "hide_ads"
    const val HIDE_LIVE = "hide_live"
    const val HIDE_STORIES = "hide_stories"
    const val HIDE_PHOTO_POSTS = "hide_photo_posts"
    const val KEYWORD_FILTER_ENABLED = "keyword_filter_enabled"
    const val HASHTAG_FILTER_ENABLED = "hashtag_filter_enabled"
    const val AUTHOR_FILTER_ENABLED = "author_filter_enabled"
    const val MIN_LIKES = "min_likes"
    const val MIN_VIEWS = "min_views"
    const val HIDE_WATCHED = "hide_watched"
    const val HIDE_LONG_VIDEOS = "hide_long_videos"
    const val SHOW_PUBLISH_DATE = "show_publish_date"
    const val SMART_FEED_ENABLED = "smart_feed_enabled"

    // Скачивание
    const val DOWNLOAD_ENABLED = "download_enabled"
    const val DOWNLOAD_QUALITY = "download_quality"
    const val DOWNLOAD_FORMAT = "download_format"
    const val DOWNLOAD_PATH = "download_path"
    const val DOWNLOAD_AUDIO = "download_audio"
    const val DOWNLOAD_IMAGES = "download_images"
    const val DOWNLOAD_WIFI_ONLY = "download_wifi_only"
    const val DOWNLOAD_SAVE_OWN = "download_save_own"

    // Приватность
    const val CLEAR_HISTORY_ON_EXIT = "clear_history_on_exit"
    const val PROTECT_SETTINGS = "protect_settings"
    const val BIOMETRIC_AUTH = "biometric_auth"
    const val HIDE_UI_ELEMENTS = "hide_ui_elements"
    const val LOCAL_HISTORY_ENABLED = "local_history_enabled"

    // Уведомления
    const val NOTIFICATIONS_ENABLED = "notifications_enabled"
    const val UPDATE_NOTIFICATIONS = "update_notifications"
    const val DOWNLOAD_NOTIFICATIONS = "download_notifications"
    const val TELEGRAM_NOTIFICATIONS = "telegram_notifications"
    const val NOTIFICATION_SOUND = "notification_sound"
    const val NOTIFICATION_VIBRATION = "notification_vibration"

    // Telegram
    const val TELEGRAM_CHANNEL_OPENED = "telegram_channel_opened"
    const val TELEGRAM_LAST_CHECKED = "telegram_last_checked"

    // Обновления
    const val AUTO_CHECK_UPDATES = "auto_check_updates"
    const val UPDATE_CHANNEL = "update_channel" // stable, beta, alpha
    const val LAST_UPDATE_CHECK = "last_update_check"

    // Дополнительные функции
    const val REGION_SWITCHER = "region_switcher"
    const val SELECTED_REGION = "selected_region"
    const val OLED_BURN_IN_PROTECTION = "oled_burn_in_protection"
    const val STREAK_AUTOMATION = "streak_automation"
    const val SMART_FEED = "smart_feed"
    const val VIDEO_COLLECTIONS = "video_collections"
    const val WATCH_POSITION_REMEMBERING = "watch_position_remembering"
    const val FAVORITES_MANAGER = "favorites_manager"
    const val VIDEO_NOTES = "video_notes"
    const val COMMENT_EXTENSIONS = "comment_extensions"

    // Списки фильтров (JSON)
    const val KEYWORD_BLACKLIST = "keyword_blacklist"
    const val KEYWORD_WHITELIST = "keyword_whitelist"
    const val HASHTAG_BLACKLIST = "hashtag_blacklist"
    const val HASHTAG_WHITELIST = "hashtag_whitelist"
    const val AUTHOR_BLACKLIST = "author_blacklist"
    const val AUTHOR_WHITELIST = "author_whitelist"

    // Приватность: пароль
    const val SETTINGS_PIN_HASH = "settings_pin_hash"
    const val APP_UNLOCKED = "app_unlocked"

    // Статистика
    const val STAT_TOTAL_SAVED = "stat_total_saved"
    const val STAT_TOTAL_FILTERED = "stat_total_filtered"
    const val STAT_TOTAL_DOWNLOADS = "stat_total_downloads"
}