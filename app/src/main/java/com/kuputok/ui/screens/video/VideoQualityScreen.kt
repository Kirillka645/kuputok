package com.kuputok.ui.screens.video

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun VideoQualityScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val video by vm.video.collectAsState()

    val qualities = listOf(
        "auto" to "Авто",
        "144p" to "144p",
        "240p" to "240p",
        "360p" to "360p",
        "480p" to "480p",
        "720p" to "720p HD",
        "1080p" to "1080p Full HD",
        "2k" to "2K",
        "4k" to "4K"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Качество видео",
            subtitle = "Текущее: ${qualityLabel(video.quality)}",
            onBack = { navController.popBackStack() }
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    qualities.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (video.quality == value) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (video.quality == value) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                TextButton(onClick = {
                                    vm.setVideo { it.copy(quality = value) }
                                }) { Text("Выбрать") }
                            }
                        }
                        if (value != qualities.last().first) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                            )
                        }
                    }
                }
            }

            InfoBanner(
                text = "Качество влияет на воспроизведение в KupuTok Плеере и на выбор качества " +
                    "при загрузке. Итоговое качество видео в TikTok определяется платформой.",
                tint = MaterialTheme.colorScheme.tertiary
            )

            SettingActionCard(
                title = "Сбросить качество",
                description = "Вернуть «Авто»",
                icon = Icons.Filled.HighQuality,
                onClick = { vm.setVideo { it.copy(quality = "auto") } }
            )
        }
    }
}