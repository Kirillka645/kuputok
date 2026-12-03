package com.kuputok.ui.screens.telegram

import android.content.ActivityNotFoundException
import android.content.Context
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.ui.icons.KupuLogoImage
import com.kuputok.data.news.KupuNews
import com.kuputok.ui.components.*
import com.kuputok.ui.icons.KupuIcons
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun TelegramScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val notifications by vm.notifications.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Telegram KupuTOK",
            subtitle = "Официальный канал проекта",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Карточка проекта
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF0088CC), Color(0xFF25F4EE))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color.White.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                KupuIcons.Telegram,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "KupuTOK",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                KupuNews.CHANNEL_NAME,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        KupuLogoImage(Modifier.size(38.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Новости, анонсы обновлений и обратная связь. " +
                            "Подписка необязательна — все функции KupuTok доступны без неё.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { openTelegram(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0088CC)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                KupuIcons.Telegram,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Подписаться", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { openTelegramInBrowser(context) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("В браузере")
                        }
                    }
                }
            }

            Text(
                KupuNews.CHANNEL_URL,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            SettingSwitchCard(
                title = "Уведомления о новостях",
                description = "Локальные уведомления о важных анонсах KupuTok",
                checked = notifications.telegramNotifications,
                onCheckedChange = { c ->
                    vm.setNotifications { it.copy(telegramNotifications = c) }
                    vm.setTelegramNotifications(c)
                },
                icon = Icons.Filled.NotificationsActive
            )

            SectionHeader("Новости проекта", "Офлайн-лента анонсов")
            KupuNews.items.forEach { news ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                news.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                news.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            news.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            SectionHeader("Связь с проектом")
            SettingActionCard(
                title = "Обратная связь",
                description = "Отзывы, предложения, сообщения об ошибках",
                icon = Icons.Filled.Feedback,
                onClick = { navController.navigateSingle(Routes.FEEDBACK) }
            )
            SettingActionCard(
                title = "Информация о версиях",
                description = "История изменений и канал обновлений",
                icon = Icons.Filled.SystemUpdate,
                onClick = { navController.navigateSingle(Routes.UPDATE_HISTORY) }
            )

            InfoBanner(
                text = "KupuTOK — независимый проект. KupuTok не требует подписки на канал " +
                    "и не ограничивает функции для неподписанных пользователей."
            )
        }
    }
}

fun openTelegram(context: Context) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=KupuTOK"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: ActivityNotFoundException) {
        openTelegramInBrowser(context)
    } catch (_: Exception) {
        openTelegramInBrowser(context)
    }
}

fun openTelegramInBrowser(context: Context) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(KupuNews.CHANNEL_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
    }
}