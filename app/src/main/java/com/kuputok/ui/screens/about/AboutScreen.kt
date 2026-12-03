package com.kuputok.ui.screens.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.kuputok.ui.icons.KupuLogoImage
import com.kuputok.BuildConfig
import com.kuputok.ui.components.*
import com.kuputok.ui.icons.KupuIcons

@Composable
fun AboutScreen(navController: NavHostController) {
    val context = LocalContext.current
    var dialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    dialog?.let { (title, text) ->
        AlertDialog(
            onDismissRequest = { dialog = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text(title) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(text, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Закрыть") } }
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
            title = "О приложении",
            subtitle = "KupuTok ${BuildConfig.VERSION_NAME}",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF1B1035), Color(0xFF667EEA))),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .background(Color.White.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        KupuLogoImage(Modifier.size(60.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "KupuTok",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        "Твой TikTok. Твои правила.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("v${BuildConfig.VERSION_NAME}", Color(0xFF25F4EE))
                        StatusBadge("GPL-3.0", Color(0xFFFE2C55))
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "KupuTok — независимый приложение-компаньон для TikTok: расширенные настройки " +
                            "видео, фильтры, библиотека, локальный плеер и приватность.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "KupuTok не связан с ByteDance/TikTok, не модифицирует официальное приложение " +
                            "и не запрашивает доступ к вашему аккаунту TikTok.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            SettingActionCard(
                title = "Telegram-канал",
                description = "@KupuTOK",
                icon = KupuIcons.Telegram,
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/KupuTOK")))
                    } catch (_: Exception) {
                    }
                }
            )

            SettingActionCard(
                title = "Исходный код",
                description = "github.com/Kirillka645/kuputok",
                icon = Icons.Filled.Code,
                onClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Kirillka645/kuputok"))
                        )
                    } catch (_: Exception) {
                    }
                }
            )

            SettingActionCard(
                title = "Политика конфиденциальности",
                description = "Данные остаются на устройстве",
                icon = Icons.Filled.PrivacyTip,
                onClick = {
                    dialog = "Политика конфиденциальности" to
                        "KupuTok не собирает и не передаёт персональные данные. " +
                        "Все настройки, история, библиотека и коллекции хранятся только на устройстве. " +
                        "Сетевой доступ используется исключительно для проверки обновлений (GitHub) и " +
                        "открытия ссылки Telegram-канала. Приложение не отправляет телеметрию и не " +
                        "содержит рекламных SDK."
                }
            )

            SettingActionCard(
                title = "Условия использования",
                description = "Правовая информация",
                icon = Icons.Filled.Gavel,
                onClick = {
                    dialog = "Условия использования" to
                        "KupuTok — независимый продукт, не связанный с TikTok/ByteDance. " +
                        "Приложение предназначено для настройки личного опыта использования и не " +
                        "обходит DRM, серверную защиту или ограничения платформы. " +
                        "Скачивайте только те материалы, на которые у вас есть права. " +
                        "Программное обеспечение предоставляется «как есть», без гарантий; " +
                        "лицензия GPL-3.0."
                }
            )

            SettingActionCard(
                title = "Лицензии открытого ПО",
                description = "Jetpack Compose, Room, DataStore, Coil",
                icon = Icons.Filled.Description,
                onClick = {
                    dialog = "Открытые лицензии" to
                        "KupuTok использует AndroidX/Jetpack Compose, Room, DataStore, " +
                        "Kotlin Coroutines и другие библиотеки под лицензией Apache 2.0. " +
                        "Сам KupuTok распространяется под GNU GPL v3.0. Полный список зависимостей " +
                        "доступен в файле app/build.gradle репозитория."
                }
            )

            SettingActionCard(
                title = "Поделиться приложением",
                description = "Отправить ссылку на релиз",
                icon = Icons.Filled.Share,
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "KupuTok — расширенные настройки для TikTok. " +
                                "Скачать: https://github.com/Kirillka645/kuputok/releases • " +
                                "Канал: https://t.me/KupuTOK"
                        )
                    }
                    context.startActivity(Intent.createChooser(share, "Поделиться KupuTok"))
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "© 2026 KupuTok Project • Сделано с ❤️ для сообщества",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}