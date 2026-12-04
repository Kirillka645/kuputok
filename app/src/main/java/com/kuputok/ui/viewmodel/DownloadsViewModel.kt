package com.kuputok.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kuputok.KupuTokApplication
import com.kuputok.data.model.Download
import com.kuputok.data.model.DownloadStatus
import com.kuputok.data.preferences.SettingsRepository
import com.kuputok.data.preferences.dataStore
import com.kuputok.data.repository.DownloadRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DownloadsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = DownloadRepository(
        application,
        (application as KupuTokApplication).database.downloadDao()
    )
    private val settings = SettingsRepository(application.dataStore)

    val downloads: StateFlow<List<Download>> = repo.downloads
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        startStatusPolling()
    }

    private fun startStatusPolling() {
        viewModelScope.launch {
            while (isActive) {
                try {
                    repo.refreshActive()
                } catch (_: Exception) {
                }
                delay(2000)
            }
        }
    }

    fun startDownload(title: String, url: String, quality: String, author: String = "") {
        viewModelScope.launch {
            if (title.isBlank()) {
                _message.value = "Укажите название"
                return@launch
            }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                _message.value = "Ссылка должна начинаться с http:// или https://"
                return@launch
            }
            val downloadSettings = settings.downloadSettings.first()
            if (!downloadSettings.enabled) {
                _message.value = "Загрузки отключены в настройках"
                return@launch
            }
            repo.enqueue(title, url, quality, author, downloadSettings)
                .onSuccess { _message.value = "Загрузка добавлена" }
                .onFailure { _message.value = "Ошибка: ${it.message}" }
        }
    }

    fun cancel(download: Download) {
        viewModelScope.launch { repo.cancel(download.id) }
    }

    fun delete(download: Download) {
        viewModelScope.launch {
            repo.delete(download.id)
            _message.value = "Удалено из истории"
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repo.deleteAll()
            _message.value = "История загрузок очищена"
        }
    }

    fun consumeMessage() {
        _message.value = null
    }

    val activeCount: Int
        get() = downloads.value.count {
            it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PENDING
        }
}
