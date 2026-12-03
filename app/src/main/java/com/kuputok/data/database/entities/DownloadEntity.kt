package com.kuputok.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String = "",
    val url: String,
    val quality: String,
    val filePath: String = "",
    val fileSize: Long = 0,
    val downloadDate: Long = System.currentTimeMillis(),
    val status: String = STATUS_PENDING,
    val progress: Int = 0,
    val managerId: Long = -1
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_DOWNLOADING = "downloading"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_FAILED = "failed"
        const val STATUS_CANCELLED = "cancelled"
    }
}