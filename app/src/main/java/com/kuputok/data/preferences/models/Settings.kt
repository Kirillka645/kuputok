package com.kuputok.data.preferences.models

data class PrivacySettings(
    val clearHistoryOnExit: Boolean = false,
    val protectSettings: Boolean = false,
    val biometricAuth: Boolean = false,
    val hideUiElements: Boolean = false,
    val localHistoryEnabled: Boolean = true,
    val analyticsDisabled: Boolean = true
)

data class NotificationSettings(
    val generalEnabled: Boolean = true,
    val updateNotifications: Boolean = true,
    val downloadNotifications: Boolean = true,
    val telegramNotifications: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)

data class DownloadSettings(
    val enabled: Boolean = true,
    val defaultQuality: String = "720p",
    val format: String = "mp4",
    val downloadPath: String = "Download/KupuTok",
    val audioOnly: Boolean = false,
    val saveImages: Boolean = true,
    val saveOwnPosts: Boolean = true,
    val wifiOnly: Boolean = false
) {
    companion object {
        val QUALITIES = listOf("360p", "480p", "720p", "1080p")
        val FORMATS = listOf("mp4", "webm", "mkv")
    }
}

data class TelegramSettings(
    val notificationsEnabled: Boolean = true,
    val channelUrl: String = "https://t.me/KupuTOK",
    val channelName: String = "@KupuTOK",
    val lastChecked: Long = 0L
)

data class UpdateSettings(
    val autoCheck: Boolean = true,
    val channel: String = "stable",
    val lastCheck: Long = 0L
) {
    companion object {
        val CHANNELS = listOf("stable", "beta", "alpha")
    }
}

data class ExtrasSettings(
    val regionSwitcher: Boolean = false,
    val selectedRegion: String = "auto",
    val oledBurnInProtection: Boolean = false,
    val streakAutomation: Boolean = false,
    val smartFeed: Boolean = false,
    val videoCollections: Boolean = true,
    val subtitleTranslation: Boolean = false,
    val watchPositionRemembering: Boolean = true,
    val favoritesManager: Boolean = true,
    val videoNotes: Boolean = true,
    val commentExtensions: Boolean = false
) {
    companion object {
        val REGIONS = listOf("auto", "US", "GB", "DE", "FR", "JP", "KR", "BR", "IN", "RU")
    }
}