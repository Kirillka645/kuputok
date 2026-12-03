package com.kuputok.ui.screens.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.models.DownloadSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun DownloadSettingsScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val settings by vm.downloads.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Настройки скачивания",
            subtitle = "Качество, формат, поведение",
            onBack = { navController.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingSwitchCard(
                title = "Скачивание включено",
                description = "Разрешить добавление загрузок",
                checked = settings.enabled,
                onCheckedChange = { c -> vm.setDownloads { it.copy(enabled = c) } },
                icon = Icons.Filled.Download
            )

            SectionHeader("Качество по умолчанию")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val qualities = DownloadSettings.QUALITIES
                    SegmentedOptions(
                        options = qualities,
                        selectedIndex = qualities.indexOf(settings.defaultQuality).coerceAtLeast(0),
                        onSelect = { i ->
                            vm.setDownloads { it.copy(defaultQuality = qualities[i]) }
                        }
                    )
                }
            }

            SectionHeader("Формат")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val formats = DownloadSettings.FORMATS
                    SegmentedOptions(
                        options = formats.map { it.uppercase() },
                        selectedIndex = formats.indexOf(settings.format).coerceAtLeast(0),
                        onSelect = { i -> vm.setDownloads { it.copy(format = formats[i]) } }
                    )
                }
            }

            SectionHeader("Дополнительно")
            SettingSwitchCard(
                title = "Только аудио",
                description = "Сохранять звуковую дорожку",
                checked = settings.audioOnly,
                onCheckedChange = { c -> vm.setDownloads { it.copy(audioOnly = c) } },
                icon = Icons.Filled.MusicNote
            )
            SettingSwitchCard(
                title = "Сохранять изображения",
                description = "Разрешённые к сохранению изображения",
                checked = settings.saveImages,
                onCheckedChange = { c -> vm.setDownloads { it.copy(saveImages = c) } },
                icon = Icons.Filled.Image
            )
            SettingSwitchCard(
                title = "Сохранять свои публикации",
                description = "Собственные посты — при поддержке платформой",
                checked = settings.saveOwnPosts,
                onCheckedChange = { c -> vm.setDownloads { it.copy(saveOwnPosts = c) } },
                icon = Icons.Filled.Person
            )
            SettingSwitchCard(
                title = "Только Wi-Fi",
                description = "Не скачивать через мобильную сеть",
                checked = settings.wifiOnly,
                onCheckedChange = { c -> vm.setDownloads { it.copy(wifiOnly = c) } },
                icon = Icons.Filled.Wifi
            )

            SettingActionCard(
                title = "Папка загрузок",
                description = settings.downloadPath,
                icon = Icons.Filled.Folder,
                onClick = { }
            )

            InfoBanner(
                text = "Файлы сохраняются в общую папку Download/KupuTok и доступны другим приложениям. " +
                    "Качество и формат применяются к загрузкам KupuTok; исходное качество зависит от источника."
            )

            SettingActionCard(
                title = "Сбросить настройки загрузок",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = { vm.setDownloads { DownloadSettings() } }
            )
        }
    }
}