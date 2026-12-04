package com.kuputok.data.repository

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.kuputok.data.database.daos.DownloadDao
import com.kuputok.data.database.entities.DownloadEntity
import com.kuputok.data.model.Download
import com.kuputok.data.model.DownloadStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Менеджер загрузок KupuTok.
 *
 * Использует системный Android DownloadManager: скачиваются только те
 * медиа-ссылки, которые пользователь вправе сохранять (собственные
 * публикации, прямые ссылки на медиа). DRM-защищённый контент платформы
 * не скачивается и не может быть скачан этим приложением.
 */
class DownloadRepository(
    private val context: Context,
    private val dao: DownloadDao
) {
    private val downloadManager: DownloadManager
        get() = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    val downloads: Flow<List<Download>> = dao.getAllDownloads().map { list ->
        list.map { it.toModel() }
    }

    val downloadCount: Flow<Int> = dao.getCount()

    suspend fun enqueue(
        title: String,
        url: String,
        quality: String,
        author: String = "",
        settings: com.kuputok.data.preferences.models.DownloadSettings =
            com.kuputok.data.preferences.models.DownloadSettings()
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val safeName = sanitizeFileName(title).ifBlank { "video_${System.currentTimeMillis()}" }

            // Расширение берём из URL: DownloadManager не перекодирует файл,
            // поэтому название не должно обещать другой формат.
            val urlExt = url.substringAfterLast('.', "")
                .substringBefore('?')
                .takeIf { it.length in 2..4 && it.all { c -> c.isLetterOrDigit() } }
            val ext = urlExt
                ?: settings.format.takeIf {
                    it in com.kuputok.data.preferences.models.DownloadSettings.FORMATS
                }
                ?: "mp4"
            val fileName = "$safeName-$quality.${ext.lowercase()}"

            val relativePath = settings.downloadPath
                .removePrefix("Download/")
                .trim('/')
                .ifBlank { "KupuTok" }

            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription("KupuTok • $quality")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "$relativePath/$fileName"
                )
                .setAllowedOverMetered(!settings.wifiOnly)
                .setAllowedOverRoaming(!settings.wifiOnly)

            val managerId = downloadManager.enqueue(request)

            try {
                val entity = DownloadEntity(
                    title = title,
                    author = author,
                    url = url,
                    quality = quality,
                    status = DownloadEntity.STATUS_DOWNLOADING,
                    managerId = managerId,
                    filePath = "Download/$relativePath/$fileName"
                )
                val id = dao.insert(entity)
                Result.success(id)
            } catch (e: Exception) {
                // Не оставляем «призрачную» системную загрузку без записи в истории
                try {
                    downloadManager.remove(managerId)
                } catch (_: Exception) {
                }
                throw e
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Синхронизирует статусы активных загрузок с системным DownloadManager.
     */
    suspend fun refreshActive(): Unit = withContext(Dispatchers.IO) {
        val active = dao.getActive()
        if (active.isEmpty()) return@withContext

        active.forEach { entity ->
            if (entity.managerId < 0) return@forEach
            val query = DownloadManager.Query().setFilterById(entity.managerId)
            downloadManager.query(query)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val downloadedIdx =
                    cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val uriIdx = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)

                val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx) else 0L
                val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else 0L
                val progress = if (total > 0) ((downloaded * 100) / total).toInt() else 0
                val localUri = if (uriIdx >= 0) cursor.getString(uriIdx) else null

                val newStatus = when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> DownloadEntity.STATUS_COMPLETED
                    DownloadManager.STATUS_FAILED -> DownloadEntity.STATUS_FAILED
                    DownloadManager.STATUS_PAUSED -> DownloadEntity.STATUS_DOWNLOADING
                    DownloadManager.STATUS_RUNNING -> DownloadEntity.STATUS_DOWNLOADING
                    else -> DownloadEntity.STATUS_PENDING
                }

                if (newStatus != entity.status || progress != entity.progress) {
                    dao.update(
                        entity.copy(
                            status = newStatus,
                            progress = if (newStatus == DownloadEntity.STATUS_COMPLETED) 100 else progress,
                            fileSize = if (total > 0) total else entity.fileSize,
                            filePath = localUri?.removePrefix("file://")
                                ?.let { Uri.decode(it) } ?: entity.filePath
                        )
                    )
                }
            }
        }
    }

    suspend fun cancel(id: Long): Unit = withContext(Dispatchers.IO) {
        val entity = dao.getById(id) ?: return@withContext
        if (entity.managerId >= 0) {
            try {
                downloadManager.remove(entity.managerId)
            } catch (_: Exception) {
            }
        }
        dao.update(entity.copy(status = DownloadEntity.STATUS_CANCELLED))
    }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        val entity = dao.getById(id)
        if (entity != null && entity.managerId >= 0 &&
            (entity.status == DownloadEntity.STATUS_DOWNLOADING ||
                entity.status == DownloadEntity.STATUS_PENDING)
        ) {
            try {
                downloadManager.remove(entity.managerId)
            } catch (_: Exception) {
            }
        }
        dao.delete(id)
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) { dao.deleteAll() }

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(64)

    private fun DownloadEntity.toModel(): Download = Download(
        id = id,
        title = title,
        author = author,
        url = url,
        quality = quality,
        filePath = filePath,
        fileSize = fileSize,
        downloadDate = downloadDate,
        status = when (status) {
            DownloadEntity.STATUS_COMPLETED -> DownloadStatus.COMPLETED
            DownloadEntity.STATUS_DOWNLOADING -> DownloadStatus.DOWNLOADING
            DownloadEntity.STATUS_FAILED -> DownloadStatus.FAILED
            DownloadEntity.STATUS_CANCELLED -> DownloadStatus.CANCELLED
            else -> DownloadStatus.PENDING
        },
        progress = progress,
        managerId = managerId
    )
}
