package com.kuputok.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kuputok.KupuTokApplication
import com.kuputok.data.model.HistoryEntry
import com.kuputok.data.model.SavedVideo
import com.kuputok.data.model.VideoCollection
import com.kuputok.data.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    val repo = LibraryRepository((application as KupuTokApplication).database.libraryDao())

    val savedVideos: StateFlow<List<SavedVideo>> = repo.savedVideos
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favorites: StateFlow<List<SavedVideo>> = repo.favorites
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val collections: StateFlow<List<VideoCollection>> = repo.collections
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val history: StateFlow<List<HistoryEntry>> = repo.history
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val savedCount: StateFlow<Int> = repo.savedCount
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val historyCount: StateFlow<Int> = repo.historyCount
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun save(
        title: String,
        author: String,
        hashtags: List<String>,
        likes: Long,
        views: Long,
        collectionId: Long,
        note: String
    ) {
        viewModelScope.launch {
            if (title.isBlank()) {
                _message.value = "Укажите название видео"
                return@launch
            }
            repo.saveVideo(
                title = title,
                author = author,
                hashtags = hashtags,
                likes = likes,
                views = views,
                collectionId = collectionId,
                note = note
            )
            _message.value = "Сохранено в библиотеку"
        }
    }

    fun toggleFavorite(video: SavedVideo) {
        viewModelScope.launch { repo.toggleFavorite(video) }
    }

    fun delete(video: SavedVideo) {
        viewModelScope.launch {
            repo.deleteVideo(video)
            _message.value = "Удалено"
        }
    }

    fun updateNote(video: SavedVideo, note: String) {
        viewModelScope.launch { repo.updateVideo(video.copy(note = note)) }
    }

    fun moveToCollection(video: SavedVideo, collectionId: Long) {
        viewModelScope.launch { repo.updateVideo(video.copy(collectionId = collectionId)) }
    }

    fun createCollection(name: String, color: Long) {
        viewModelScope.launch {
            if (name.isBlank()) {
                _message.value = "Укажите название коллекции"
                return@launch
            }
            repo.createCollection(name, color)
        }
    }

    fun deleteCollection(collection: VideoCollection) {
        viewModelScope.launch { repo.deleteCollection(collection) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repo.clearHistory()
            _message.value = "История очищена"
        }
    }

    fun addHistory(title: String, author: String) {
        viewModelScope.launch { repo.addHistory(title, author) }
    }

    fun deleteAllSaved() {
        viewModelScope.launch {
            repo.deleteAllSaved()
            _message.value = "Библиотека очищена"
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}