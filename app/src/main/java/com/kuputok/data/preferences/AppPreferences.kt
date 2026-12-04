package com.kuputok.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(
    name = "kuputok_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class AppPreferences(private val dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>) {

    // Boolean preferences
    suspend fun setBoolean(key: String, value: Boolean) {
        dataStore.edit { preferences ->
            preferences[booleanPreferencesKey(key)] = value
        }
    }

    fun getBoolean(key: String, defaultValue: Boolean): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[booleanPreferencesKey(key)] ?: defaultValue
        }
    }

    // Int preferences
    suspend fun setInt(key: String, value: Int) {
        dataStore.edit { preferences ->
            preferences[intPreferencesKey(key)] = value
        }
    }

    fun getInt(key: String, defaultValue: Int): Flow<Int> {
        return dataStore.data.map { preferences ->
            preferences[intPreferencesKey(key)] ?: defaultValue
        }
    }

    // String preferences
    suspend fun setString(key: String, value: String) {
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = value
        }
    }

    fun getString(key: String, defaultValue: String): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[stringPreferencesKey(key)] ?: defaultValue
        }
    }

    // Generic getter
    fun <T> getFlow(key: String, defaultValue: T): Flow<T> {
        return when (defaultValue) {
            is Boolean -> getBoolean(key, defaultValue as Boolean) as Flow<T>
            is Int -> getInt(key, defaultValue as Int) as Flow<T>
            is String -> getString(key, defaultValue as String) as Flow<T>
            else -> throw IllegalArgumentException("Unsupported type")
        }
    }

    // Convenience methods for common preferences

    suspend fun setThemeMode(mode: Int) {
        setInt(PreferenceKeys.THEME_MODE, mode)
    }

    fun getThemeMode(): Flow<Int> {
        return getInt(PreferenceKeys.THEME_MODE, 0)
    }

    suspend fun setDynamicColors(enabled: Boolean) {
        setBoolean(PreferenceKeys.DYNAMIC_COLORS, enabled)
    }

    fun getDynamicColors(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.DYNAMIC_COLORS, true)
    }

    suspend fun setAmoledTheme(enabled: Boolean) {
        setBoolean(PreferenceKeys.AMOLED_THEME, enabled)
    }

    fun getAmoledTheme(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.AMOLED_THEME, false)
    }

    suspend fun setVideoSpeed(speed: Float) {
        setString(PreferenceKeys.VIDEO_SPEED, speed.toString())
    }

    fun getVideoSpeed(): Flow<Float> {
        return getString(PreferenceKeys.VIDEO_SPEED, "1.0").map { it.toFloatOrNull() ?: 1.0f }
    }

    suspend fun setAutoRepeat(enabled: Boolean) {
        setBoolean(PreferenceKeys.AUTO_REPEAT, enabled)
    }

    fun getAutoRepeat(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.AUTO_REPEAT, false)
    }

    suspend fun setPictureInPicture(enabled: Boolean) {
        setBoolean(PreferenceKeys.PICTURE_IN_PICTURE, enabled)
    }

    fun getPictureInPicture(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.PICTURE_IN_PICTURE, true)
    }

    suspend fun setHideAds(enabled: Boolean) {
        setBoolean(PreferenceKeys.HIDE_ADS, enabled)
    }

    fun getHideAds(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.HIDE_ADS, true)
    }

    suspend fun setHideLive(enabled: Boolean) {
        setBoolean(PreferenceKeys.HIDE_LIVE, enabled)
    }

    fun getHideLive(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.HIDE_LIVE, false)
    }

    suspend fun setTelegramNotifications(enabled: Boolean) {
        setBoolean(PreferenceKeys.TELEGRAM_NOTIFICATIONS, enabled)
    }

    fun getTelegramNotifications(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.TELEGRAM_NOTIFICATIONS, true)
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        setBoolean(PreferenceKeys.AUTO_CHECK_UPDATES, enabled)
    }

    fun getAutoCheckUpdates(): Flow<Boolean> {
        return getBoolean(PreferenceKeys.AUTO_CHECK_UPDATES, true)
    }

    // Clear all preferences (for reset)
    suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
