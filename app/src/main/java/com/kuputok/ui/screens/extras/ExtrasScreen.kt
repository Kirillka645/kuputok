package com.kuputok.ui.screens.extras

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.models.ExtrasSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun ExtrasScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val extras by vm.extras.collectAsState()

    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    infoDialog?.let { (title, text) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) { Text("Понятно") }
            }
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
            title = "Дополнительные возможности",
            subtitle = "Инструменты KupuTok",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoBanner(
                text = "Функции ниже честно разделены: работающие в KupuTok отмечены переключателем, " +
                    "зависящие от серверов TikTok — статусом «Ограничено»."
            )

            SectionHeader("Библиотека и анализ")
            SettingActionCard(
                title = "Коллекции и избранное",
                description = "Подборки, заметки, поиск по сохранённому",
                icon = Icons.Filled.CollectionsBookmark,
                onClick = { navController.navigateSingle(Routes.LIBRARY) }
            )
            SettingSwitchCard(
                title = "Менеджер избранного",
                description = "Показывать избранное в библиотеке",
                checked = extras.favoritesManager,
                onCheckedChange = { c -> vm.setExtras { it.copy(favoritesManager = c) } },
                icon = Icons.Filled.Bookmark
            )
            SettingSwitchCard(
                title = "Заметки к видео",
                description = "Личные заметки к сохранённым роликам",
                checked = extras.videoNotes,
                onCheckedChange = { c -> vm.setExtras { it.copy(videoNotes = c) } },
                icon = Icons.Filled.Notes
            )
            SettingSwitchCard(
                title = "Коллекции видео",
                description = "Группировать сохранённое по коллекциям",
                checked = extras.videoCollections,
                onCheckedChange = { c -> vm.setExtras { it.copy(videoCollections = c) } },
                icon = Icons.Filled.Folder
            )
            SettingActionCard(
                title = "История просмотра",
                description = "Локальная история KupuTok Плеера",
                icon = Icons.Filled.History,
                onClick = { navController.navigateSingle(Routes.HISTORY) }
            )
            SettingActionCard(
                title = "Умная лента",
                description = "Правила фильтрации на сохранённых видео",
                icon = Icons.Filled.AutoAwesome,
                onClick = { navController.navigateSingle(Routes.SMART_FEED) }
            )

            SectionHeader("Плеер и экран")
            SettingSwitchCard(
                title = "Запоминание позиции",
                description = "Продолжать видео с места остановки",
                checked = extras.watchPositionRemembering,
                onCheckedChange = { c -> vm.setExtras { it.copy(watchPositionRemembering = c) } },
                icon = Icons.Filled.Restore
            )
            SettingSwitchCard(
                title = "Защита OLED от выгорания",
                description = "Приглушать статичные элементы в плеере",
                checked = extras.oledBurnInProtection,
                onCheckedChange = { c ->
                    vm.setExtras { it.copy(oledBurnInProtection = c) }
                    vm.setAppearance { it.copy(oledBurnInProtection = c) }
                },
                icon = Icons.Filled.HealthAndSafety
            )

            SectionHeader("Ограничено платформой")
            SettingActionCard(
                title = "Регион контента",
                description = "Статус: ограничено — регион задаётся серверами TikTok",
                icon = Icons.Filled.Public,
                value = "Ограничено",
                onClick = {
                    infoDialog = "Регион контента" to
                        "Регион ленты определяется серверами TikTok и настройками самого приложения TikTok. " +
                        "KupuTok — независимый компаньон и не может изменять регион вашего аккаунта " +
                        "или подменять геолокацию платформы. Мы не имитируем эту функцию."
                }
            )
            SettingActionCard(
                title = "Автоматизация серий в чатах",
                description = "Статус: ограничено — требуется доступ к личным сообщениям TikTok",
                icon = Icons.Filled.LocalFireDepartment,
                value = "Ограничено",
                onClick = {
                    infoDialog = "Серии в чатах" to
                        "Автоматическая отправка сообщений для поддержания серий требует доступа " +
                        "к личным сообщениям TikTok, который недоступен сторонним приложениям. " +
                        "KupuTok не запрашивает и не хранит ваши учётные данные TikTok."
                }
            )
            SettingActionCard(
                title = "Расширения комментариев",
                description = "Статус: в разработке",
                icon = Icons.Filled.Comment,
                value = "В разработке",
                onClick = {
                    infoDialog = "Расширения комментариев" to
                        "Дополнительные инструменты комментариев (фильтры, шаблоны) находятся в разработке " +
                        "и появятся в будущих версиях, когда будет доступна безопасная интеграция."
                }
            )
            SettingActionCard(
                title = "Перевод субтитров",
                description = "Локальный перевод в KupuTok Плеере (бета)",
                icon = Icons.Filled.Translate,
                value = "Бета",
                onClick = {
                    infoDialog = "Перевод субтитров" to
                        "Перевод субтитров реализуется в KupuTok Плеере и пока работает в бета-режиме: " +
                        "поддерживаются видео с встроенными субтитрами, качество перевода зависит от источника."
                }
            )

            SettingActionCard(
                title = "Сбросить дополнительные настройки",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = { vm.setExtras { ExtrasSettings() } }
            )
        }
    }
}