package com.kuputok.ui.screens.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.DownloadsViewModel
import com.kuputok.ui.viewmodel.LibraryViewModel
import com.kuputok.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ClearDataScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings: SettingsViewModel = viewModel()
    val library: LibraryViewModel = viewModel()
    val downloads: DownloadsViewModel = viewModel()

    val savedCount by library.savedCount.collectAsState()
    val historyCount by library.historyCount.collectAsState()
    val downloadsCount by downloads.downloads.collectAsState()

    var cacheSize by remember { mutableLongStateOf(0L) }
    var confirmAction by remember { mutableStateOf<ConfirmAction?>(null) }
    var resultMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        cacheSize = withContext(Dispatchers.IO) { dirSize(context.cacheDir) }
    }

    fun clearCache() {
        scope.launch {
            withContext(Dispatchers.IO) {
                context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            }
            cacheSize = withContext(Dispatchers.IO) { dirSize(context.cacheDir) }
            resultMessage = "Кэш очищен"
        }
    }

    confirmAction?.let { action ->
        KupuConfirmDialog(
            visible = true,
            title = action.title,
            text = action.text,
            confirmLabel = "Удалить",
            onConfirm = {
                action.action()
                resultMessage = "Готово"
            },
            onDismiss = { confirmAction = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Очистка данных",
            subtitle = "Локальные данные приложения",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoBanner(
                text = "Удаляются только локальные данные KupuTok. Данные вашего аккаунта TikTok " +
                    "на серверах платформы этим действием не затрагиваются."
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Занято кэшем",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        formatBytes(cacheSize),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            SettingActionCard(
                title = "Очистить кэш",
                description = "Временные файлы приложения",
                icon = Icons.Filled.CleaningServices,
                value = formatBytes(cacheSize),
                onClick = { clearCache() }
            )

            SettingActionCard(
                title = "Очистить историю просмотра",
                description = "Записей: $historyCount",
                icon = Icons.Filled.History,
                onClick = {
                    confirmAction = ConfirmAction(
                        "Очистить историю?",
                        "Локальная история просмотра будет удалена без возможности восстановления."
                    ) { library.clearHistory() }
                }
            )

            SettingActionCard(
                title = "Очистить библиотеку",
                description = "Сохранённых видео: $savedCount",
                icon = Icons.Filled.CollectionsBookmark,
                onClick = {
                    confirmAction = ConfirmAction(
                        "Очистить библиотеку?",
                        "Все сохранённые видео, заметки и коллекции будут удалены."
                    ) { library.deleteAllSaved() }
                }
            )

            SettingActionCard(
                title = "Очистить историю загрузок",
                description = "Записей: ${downloadsCount.size}",
                icon = Icons.Filled.Download,
                onClick = {
                    confirmAction = ConfirmAction(
                        "Очистить историю загрузок?",
                        "Записи о загрузках будут удалены. Сами файлы останутся в Download/KupuTok."
                    ) { downloads.deleteAll() }
                }
            )

            SettingActionCard(
                title = "Сбросить все настройки",
                description = "Вернуть KupuTok к состоянию первого запуска",
                icon = Icons.Filled.SettingsBackupRestore,
                onClick = {
                    confirmAction = ConfirmAction(
                        "Сбросить всё?",
                        "Все настройки KupuTok будут сброшены к значениям по умолчанию. " +
                            "Библиотека и история не затрагиваются — очистите их отдельно."
                    ) { settings.resetAll() }
                }
            )

            if (resultMessage != null) {
                InfoBanner(
                    text = resultMessage!!,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private data class ConfirmAction(val title: String, val text: String, val action: () -> Unit)

private fun dirSize(dir: File): Long {
    if (!dir.exists()) return 0
    return dir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000 -> "%.1f МБ".format(bytes / 1_000_000.0)
    bytes >= 1_000 -> "%.0f КБ".format(bytes / 1_000.0)
    else -> "$bytes Б"
}