package com.kuputok.ui.screens.video

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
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
import com.kuputok.data.preferences.models.VideoSettings
import com.kuputok.ui.components.InfoBanner
import com.kuputok.ui.components.KupuTopBar
import com.kuputok.ui.components.SectionHeader
import com.kuputok.ui.components.SettingSliderCard
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun VideoSpeedScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val video by vm.video.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KupuTopBar(
            title = "Скорость воспроизведения",
            subtitle = "Текущая: ${VideoSettings.speedLabel(video.speed)}",
            onBack = { navController.popBackStack() }
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = VideoSettings.speedLabel(video.speed),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Скорость KupuTok Плеера",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(VideoSettings.SPEEDS) { speed ->
                    val selected = video.speed == speed
                    Card(
                        modifier = Modifier.height(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        ),
                        onClick = {
                            vm.setVideo { it.copy(speed = VideoSettings.clampSpeed(speed)) }
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = VideoSettings.speedLabel(speed),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingSliderCard(
                title = "Точная настройка",
                value = video.speed,
                onValueChange = { v ->
                    val snapped = (Math.round(v * 20f) / 20f).coerceIn(0.25f, 3f)
                    vm.setVideo { it.copy(speed = snapped) }
                },
                valueRange = 0.25f..3f,
                description = "Шаг 0.05×",
                valueLabel = { VideoSettings.speedLabel(it) },
                icon = Icons.Filled.Tune
            )

            Spacer(modifier = Modifier.height(10.dp))

            InfoBanner(
                text = "Скорость применяется в KupuTok Плеере и сохраняется между запусками. " +
                    "В официальном приложении TikTok скорость задаётся самой платформой."
            )
        }
    }
}