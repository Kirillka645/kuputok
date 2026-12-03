package com.kuputok.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сохранённое пользователем видео (избранное / коллекции / умная лента).
 */
@Entity(tableName = "saved_videos")
data class SavedVideoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val url: String = "",
    val hashtags: String = "", // через запятую
    val likes: Long = 0,
    val views: Long = 0,
    val note: String = "",
    val collectionId: Long = 0L, // 0 = без коллекции
    val isFavorite: Boolean = false,
    val watched: Boolean = false,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Long = 0xFF9C27B0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val watchedAt: Long = System.currentTimeMillis(),
    val positionMs: Long = 0,
    val durationMs: Long = 0
)