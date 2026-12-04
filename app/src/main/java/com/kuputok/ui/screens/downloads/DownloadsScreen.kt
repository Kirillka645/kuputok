package com.kuputok.ui.screens.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.model.Download
import com.kuputok.data.model.DownloadStatus
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.DownloadsViewModel
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun DownloadsScreen(navController: NavHostController) {
    val vm: DownloadsViewModel = viewModel()
    val settings: SettingsViewModel = viewModel()
    val downloads by vm.downloads.collectAsState()
    val downloadSettings by settings.downloads.collectAsState()
    val message by vm.message.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var inputTitle by remember { mutableStateOf("") }
    var inputUrl by remember { mutableStateOf("") }
    var quality by remember { mutableStateOf(downloadSettings.defaultQuality) }
    var ownContent by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    if (showAddDialog) {
        AddDownloadDialog(
            title = inputTitle,
            url = inputUrl,
            quality = quality,
            ownContent = ownContent,
            onTitleChange = { inputTitle = it },
            onUrlChange = { inputUrl = it },
            onQualityChange = { quality = it },
            onOwnChange = { ownContent = it },
            onConfirm = {
                val isImage = inputUrl.substringBefore('?').lowercase()
                    .let { u -> listOf(".jpg", ".jpeg", ".png", ".webp", ".gif").any { u.endsWith(it) } }
                when {
                    isImage && !downloadSettings.saveImages -> {
                        showAddDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Сохранение изображений отключено в настройках") }
                    }
                    ownContent && !downloadSettings.saveOwnPosts -> {
                        showAddDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Сохранение своих публикаций отключено") }
                    }
                    else -> {
                        vm.startDownload(inputTitle, inputUrl, quality)
                        showAddDialog = false
                        inputTitle = ""
                        inputUrl = ""
                        ownContent = false
                    }
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    KupuConfirmDialog(
        visible = showClearDialog,
        title = "Очистить историю?",
        text = "Все записи о загрузках будут удалены. Скачанные файлы останутся в папке Download/KupuTok.",
        confirmLabel = "Очистить",
        onConfirm = { vm.deleteAll() },
        onDismiss = { showClearDialog = false }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Загрузка") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            KupuTopBar(
                title = "Загрузки",
                subtitle = "${downloads.size} записей",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigateSingle(Routes.DOWNLOAD_SETTINGS) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Настройки")
                    }
                    if (downloads.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Очистить")
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    InfoBanner(
                        text = "Скачиваются только прямые медиа-ссылки, которые вы вправе сохранять " +
                            "(собственные публикации, открытые файлы). KupuTok не обходит DRM и защиту платформы."
                    )
                }

                val active = downloads.filter {
                    it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PENDING
                }
                val completed = downloads.filter { it.status == DownloadStatus.COMPLETED }
                val failed = downloads.filter {
                    it.status == DownloadStatus.FAILED || it.status == DownloadStatus.CANCELLED
                }

                if (downloads.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Filled.Download,
                            title = "Загрузок пока нет",
                            subtitle = "Добавьте прямую ссылку на видео или аудио.",
                            actionLabel = "Добавить загрузку",
                            onAction = { showAddDialog = true }
                        )
                    }
                }

                if (active.isNotEmpty()) {
                    item { SectionHeader("В процессе — ${active.size}") }
                    items(active, key = { it.id }) { d ->
                        DownloadCard(
                            download = d,
                            onCancel = { vm.cancel(d) },
                            onDelete = { vm.delete(d) }
                        )
                    }
                }

                if (completed.isNotEmpty()) {
                    item { SectionHeader("Завершено — ${completed.size}") }
                    items(completed, key = { it.id }) { d ->
                        DownloadCard(
                            download = d,
                            onCancel = { vm.cancel(d) },
                            onDelete = { vm.delete(d) }
                        )
                    }
                }

                if (failed.isNotEmpty()) {
                    item { SectionHeader("Не удалось — ${failed.size}") }
                    items(failed, key = { it.id }) { d ->
                        DownloadCard(
                            download = d,
                            onCancel = { vm.cancel(d) },
                            onDelete = { vm.delete(d) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadCard(
    download: Download,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = download.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${download.quality} • ${formatSize(download.fileSize)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }
                StatusBadge(
                    text = statusLabel(download.status),
                    color = statusColor(download.status)
                )
            }

            if (download.status == DownloadStatus.DOWNLOADING) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { download.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${download.progress}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    TextButton(onClick = onCancel) { Text("Отменить") }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Удалить")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddDownloadDialog(
    title: String,
    url: String,
    quality: String,
    ownContent: Boolean,
    onTitleChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onQualityChange: (String) -> Unit,
    onOwnChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableIntStateOf(
        listOf("360p", "480p", "720p", "1080p").indexOf(quality).coerceAtLeast(2)
    ) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Новая загрузка") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    label = { Text("Прямая ссылка (https://…)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Text("Качество", style = MaterialTheme.typography.labelLarge)
                SegmentedOptions(
                    options = listOf("360p", "480p", "720p", "1080p"),
                    selectedIndex = selected,
                    onSelect = {
                        selected = it
                        onQualityChange(listOf("360p", "480p", "720p", "1080p")[it])
                    }
                )
                CheckRow(
                    text = "Это моя публикация",
                    checked = ownContent,
                    onClick = { onOwnChange(!ownContent) }
                )
                Text(
                    "Ссылка должна вести на прямой медиа-файл, который вы вправе сохранять.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = title.isNotBlank() && url.startsWith("http")
            ) { Text("Скачать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun statusLabel(status: DownloadStatus): String = when (status) {
    DownloadStatus.PENDING -> "Ожидание"
    DownloadStatus.DOWNLOADING -> "Загрузка"
    DownloadStatus.COMPLETED -> "Готово"
    DownloadStatus.FAILED -> "Ошибка"
    DownloadStatus.CANCELLED -> "Отменено"
}

@Composable
private fun statusColor(status: DownloadStatus) = when (status) {
    DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.primary
    DownloadStatus.DOWNLOADING, DownloadStatus.PENDING -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.error
}

fun formatSize(bytes: Long): String = when {
    bytes <= 0 -> "—"
    bytes >= 1_000_000_000 -> "%.1f ГБ".format(bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> "%.1f МБ".format(bytes / 1_000_000.0)
    bytes >= 1_000 -> "%.0f КБ".format(bytes / 1_000.0)
    else -> "$bytes Б"
}