package com.kuputok.ui.screens.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.models.NotificationSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun NotificationsScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val notifications by vm.notifications.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val hasPermission = remember {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Уведомления",
            subtitle = "Обновления, загрузки, Telegram",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                SettingActionCard(
                    title = "Разрешить уведомления",
                    description = "Требуется системное разрешение Android 13+",
                    icon = Icons.Filled.NotificationsActive,
                    value = "Разрешить",
                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }

            SettingSwitchCard(
                title = "Уведомления включены",
                description = "Главный переключатель",
                checked = notifications.generalEnabled,
                onCheckedChange = { c -> vm.setNotifications { it.copy(generalEnabled = c) } },
                icon = Icons.Filled.Notifications
            )

            SettingSwitchCard(
                title = "Обновления приложения",
                description = "Новые версии KupuTok",
                checked = notifications.updateNotifications,
                onCheckedChange = { c -> vm.setNotifications { it.copy(updateNotifications = c) } },
                icon = Icons.Filled.SystemUpdate,
                enabled = notifications.generalEnabled
            )

            SettingSwitchCard(
                title = "Загрузки",
                description = "Завершение загрузок",
                checked = notifications.downloadNotifications,
                onCheckedChange = { c -> vm.setNotifications { it.copy(downloadNotifications = c) } },
                icon = Icons.Filled.Download,
                enabled = notifications.generalEnabled
            )

            SettingSwitchCard(
                title = "Новости Telegram",
                description = "Важные обновления канала @KupuTOK",
                checked = notifications.telegramNotifications,
                onCheckedChange = { c ->
                    vm.setNotifications { it.copy(telegramNotifications = c) }
                    vm.setTelegramNotifications(c)
                },
                icon = com.kuputok.ui.icons.KupuIcons.Telegram,
                enabled = notifications.generalEnabled
            )

            SettingSwitchCard(
                title = "Звук",
                description = "Звуковое сопровождение уведомлений",
                checked = notifications.soundEnabled,
                onCheckedChange = { c -> vm.setNotifications { it.copy(soundEnabled = c) } },
                icon = Icons.Filled.VolumeUp,
                enabled = notifications.generalEnabled
            )

            SettingSwitchCard(
                title = "Вибрация",
                description = "Вибросигнал уведомлений",
                checked = notifications.vibrationEnabled,
                onCheckedChange = { c -> vm.setNotifications { it.copy(vibrationEnabled = c) } },
                icon = Icons.Filled.Vibration,
                enabled = notifications.generalEnabled
            )

            InfoBanner(
                text = "Уведомления о новостях Telegram работают, когда вы добровольно включили их. " +
                    "Подписка на канал не требуется для использования приложения."
            )

            SettingActionCard(
                title = "Сбросить настройки уведомлений",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = { vm.setNotifications { NotificationSettings() } }
            )
        }
    }
}