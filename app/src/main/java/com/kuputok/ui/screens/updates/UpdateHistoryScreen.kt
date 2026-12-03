package com.kuputok.ui.screens.updates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.kuputok.ui.components.*

private data class Release(
    val version: String,
    val date: String,
    val highlights: List<String>,
    val current: Boolean = false
)

private val releases = listOf(
    Release(
        version = "1.0.0",
        date = "04.12.2026",
        highlights = listOf(
            "Полноценный релиз KupuTok: 12 разделов настроек",
            "KupuTok Плеер: скорость 0.25×–3×, жесты, PiP, автоповтор",
            "Умная лента: правила фильтрации для библиотеки",
            "Библиотека: коллекции, избранное, заметки, поиск",
            "Менеджер загрузок на системном DownloadManager",
            "PIN-замок и панель приватности",
            "Telegram-интеграция @KupuTOK",
            "AMOLED-тема, Material You, акцентные цвета",
            "Резервное копирование настроек (Android Backup)",
            "Проверка обновлений через GitHub Releases"
        ),
        current = true
    )
)

@Composable
fun UpdateHistoryScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KupuTopBar(
            title = "История изменений",
            subtitle = "Версии KupuTok",
            onBack = { navController.popBackStack() }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(releases) { release ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Версия ${release.version}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (release.current) StatusBadge("Текущая")
                        }
                        Text(
                            release.date,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        release.highlights.forEach { line ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}