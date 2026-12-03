package com.kuputok.data.model

enum class DownloadStatus { PENDING, DOWNLOADING, COMPLETED, FAILED, CANCELLED }

data class Download(
    val id: Long,
    val title: String,
    val author: String,
    val url: String,
    val quality: String,
    val filePath: String,
    val fileSize: Long,
    val downloadDate: Long,
    val status: DownloadStatus,
    val progress: Int,
    val managerId: Long
)

data class SavedVideo(
    val id: Long,
    val title: String,
    val author: String,
    val url: String,
    val hashtags: List<String>,
    val likes: Long,
    val views: Long,
    val note: String,
    val collectionId: Long,
    val isFavorite: Boolean,
    val watched: Boolean,
    val savedAt: Long
)

data class VideoCollection(
    val id: Long,
    val name: String,
    val color: Long,
    val createdAt: Long
)

data class HistoryEntry(
    val id: Long,
    val title: String,
    val author: String,
    val watchedAt: Long,
    val positionMs: Long,
    val durationMs: Long
)
