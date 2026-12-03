package com.kuputok.data.database.daos

import androidx.room.*
import com.kuputok.data.database.entities.CollectionEntity
import com.kuputok.data.database.entities.SavedVideoEntity
import com.kuputok.data.database.entities.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    // ---- Saved videos ----
    @Insert
    suspend fun insertVideo(video: SavedVideoEntity): Long

    @Update
    suspend fun updateVideo(video: SavedVideoEntity)

    @Delete
    suspend fun deleteVideo(video: SavedVideoEntity)

    @Query("SELECT * FROM saved_videos ORDER BY savedAt DESC")
    fun getAllVideos(): Flow<List<SavedVideoEntity>>

    @Query("SELECT * FROM saved_videos WHERE isFavorite = 1 ORDER BY savedAt DESC")
    fun getFavorites(): Flow<List<SavedVideoEntity>>

    @Query("SELECT * FROM saved_videos WHERE collectionId = :collectionId ORDER BY savedAt DESC")
    fun getVideosByCollection(collectionId: Long): Flow<List<SavedVideoEntity>>

    @Query("SELECT * FROM saved_videos WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' OR hashtags LIKE '%' || :query || '%'")
    fun searchVideos(query: String): Flow<List<SavedVideoEntity>>

    @Query("SELECT COUNT(*) FROM saved_videos")
    fun getSavedCount(): Flow<Int>

    @Query("DELETE FROM saved_videos")
    suspend fun deleteAllVideos()

    // ---- Collections ----
    @Insert
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Delete
    suspend fun deleteCollection(collection: CollectionEntity)

    @Query("SELECT * FROM collections ORDER BY createdAt ASC")
    fun getCollections(): Flow<List<CollectionEntity>>

    @Query("UPDATE saved_videos SET collectionId = 0 WHERE collectionId = :collectionId")
    suspend fun detachVideosFromCollection(collectionId: Long)

    // ---- Watch history ----
    @Insert
    suspend fun insertHistory(entry: WatchHistoryEntity): Long

    @Query("SELECT * FROM watch_history ORDER BY watchedAt DESC LIMIT 500")
    fun getHistory(): Flow<List<WatchHistoryEntity>>

    @Query("DELETE FROM watch_history")
    suspend fun clearHistory()

    @Query("SELECT COUNT(*) FROM watch_history")
    fun getHistoryCount(): Flow<Int>
}