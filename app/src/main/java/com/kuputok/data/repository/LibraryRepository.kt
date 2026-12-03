package com.kuputok.data.repository

import com.kuputok.data.database.daos.LibraryDao
import com.kuputok.data.database.entities.CollectionEntity
import com.kuputok.data.database.entities.SavedVideoEntity
import com.kuputok.data.database.entities.WatchHistoryEntity
import com.kuputok.data.model.HistoryEntry
import com.kuputok.data.model.SavedVideo
import com.kuputok.data.model.VideoCollection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Библиотека KupuTok: избранное, коллекции, заметки, история просмотра.
 * Полностью локальные данные — ничего не отправляется на серверы.
 */
class LibraryRepository(private val dao: LibraryDao) {

    val savedVideos: Flow<List<SavedVideo>> =
        dao.getAllVideos().map { list -> list.map { it.toModel() } }

    val favorites: Flow<List<SavedVideo>> =
        dao.getFavorites().map { list -> list.map { it.toModel() } }

    val collections: Flow<List<VideoCollection>> =
        dao.getCollections().map { list -> list.map { it.toModel() } }

    val history: Flow<List<HistoryEntry>> =
        dao.getHistory().map { list -> list.map { it.toModel() } }

    val savedCount: Flow<Int> = dao.getSavedCount()
    val historyCount: Flow<Int> = dao.getHistoryCount()

    fun videosByCollection(collectionId: Long): Flow<List<SavedVideo>> =
        dao.getVideosByCollection(collectionId).map { list -> list.map { it.toModel() } }

    fun search(query: String): Flow<List<SavedVideo>> =
        dao.searchVideos(query).map { list -> list.map { it.toModel() } }

    suspend fun saveVideo(
        title: String,
        author: String,
        url: String = "",
        hashtags: List<String> = emptyList(),
        likes: Long = 0,
        views: Long = 0,
        collectionId: Long = 0L,
        note: String = ""
    ): Long = withContext(Dispatchers.IO) {
        dao.insertVideo(
            SavedVideoEntity(
                title = title.trim(),
                author = author.trim(),
                url = url.trim(),
                hashtags = hashtags.joinToString(",").trim(),
                likes = likes,
                views = views,
                collectionId = collectionId,
                note = note
            )
        )
    }

    suspend fun updateVideo(video: SavedVideo) = withContext(Dispatchers.IO) {
        dao.updateVideo(
            SavedVideoEntity(
                id = video.id,
                title = video.title,
                author = video.author,
                url = video.url,
                hashtags = video.hashtags.joinToString(","),
                likes = video.likes,
                views = video.views,
                note = video.note,
                collectionId = video.collectionId,
                isFavorite = video.isFavorite,
                watched = video.watched,
                savedAt = video.savedAt
            )
        )
    }

    suspend fun deleteVideo(video: SavedVideo) = withContext(Dispatchers.IO) {
        dao.deleteVideo(
            SavedVideoEntity(
                id = video.id,
                title = video.title,
                author = video.author,
                url = video.url,
                hashtags = video.hashtags.joinToString(","),
                likes = video.likes,
                views = video.views,
                note = video.note,
                collectionId = video.collectionId,
                isFavorite = video.isFavorite,
                watched = video.watched,
                savedAt = video.savedAt
            )
        )
    }

    suspend fun toggleFavorite(video: SavedVideo) =
        updateVideo(video.copy(isFavorite = !video.isFavorite))

    suspend fun createCollection(name: String, color: Long): Long =
        withContext(Dispatchers.IO) { dao.insertCollection(CollectionEntity(name = name.trim(), color = color)) }

    suspend fun deleteCollection(collection: VideoCollection) = withContext(Dispatchers.IO) {
        dao.detachVideosFromCollection(collection.id)
        dao.deleteCollection(CollectionEntity(id = collection.id, name = collection.name, color = collection.color, createdAt = collection.createdAt))
    }

    suspend fun addHistory(title: String, author: String, positionMs: Long = 0, durationMs: Long = 0) =
        withContext(Dispatchers.IO) {
            dao.insertHistory(
                WatchHistoryEntity(
                    title = title,
                    author = author,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            )
        }

    suspend fun clearHistory() = withContext(Dispatchers.IO) { dao.clearHistory() }

    suspend fun deleteAllSaved() = withContext(Dispatchers.IO) { dao.deleteAllVideos() }

    // ---- mappers ----
    private fun SavedVideoEntity.toModel() = SavedVideo(
        id = id,
        title = title,
        author = author,
        url = url,
        hashtags = hashtags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        likes = likes,
        views = views,
        note = note,
        collectionId = collectionId,
        isFavorite = isFavorite,
        watched = watched,
        savedAt = savedAt
    )

    private fun CollectionEntity.toModel() = VideoCollection(
        id = id,
        name = name,
        color = color,
        createdAt = createdAt
    )

    private fun WatchHistoryEntity.toModel() = HistoryEntry(
        id = id,
        title = title,
        author = author,
        watchedAt = watchedAt,
        positionMs = positionMs,
        durationMs = durationMs
    )
}