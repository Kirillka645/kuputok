package com.kuputok.ui.screens.video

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.ui.components.InfoBanner
import com.kuputok.ui.components.KupuTopBar
import com.kuputok.ui.components.SectionHeader
import com.kuputok.ui.components.SettingSwitchCard
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun GestureSettingsScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val video by vm.video.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Управление жестами",
            subtitle = "Жесты KupuTok Плеера",
            onBack = { navController.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingSwitchCard(
                title = "Жест яркости",
                description = "Свайп вверх/вниз по левой части экрана",
                checked = video.brightnessGesture,
                onCheckedChange = { c -> vm.setVideo { it.copy(brightnessGesture = c) } },
                icon = Icons.Filled.Brightness6
            )
            SettingSwitchCard(
                title = "Жест громкости",
                description = "Свайп вверх/вниз по правой части экрана",
                checked = video.volumeGesture,
                onCheckedChange = { c -> vm.setVideo { it.copy(volumeGesture = c) } },
                icon = Icons.Filled.VolumeUp
            )

            SectionHeader("Как это работает")
            InfoBanner(
                text = "• Двойной тап по левой/правой половине — перемотка на 10 секунд\n" +
                    "• Двойной тап по центру — пауза/воспроизведение\n" +
                    "• Свайп слева — яркость, справа — громкость\n" +
                    "• Долгое нажатие — ускорение до 2× пока палец на экране"
            )
            InfoBanner(
                text = "Жесты действуют в KupuTok Плеере. В официальном клиенте TikTok " +
                    "жесты определяются платформой и не изменяются этим приложением.",
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}