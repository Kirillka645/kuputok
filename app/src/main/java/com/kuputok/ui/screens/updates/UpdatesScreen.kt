package com.kuputok.ui.screens.updates

import android.content.Intent
import android.net.Uri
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
import com.kuputok.BuildConfig
import com.kuputok.data.preferences.models.UpdateSettings
import com.kuputok.data.update.UpdateChecker
import com.kuputok.data.update.UpdateInfo
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun UpdatesScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val updates by vm.updates.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<UpdateInfo?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var checkedOnce by remember { mutableStateOf(false) }

    fun check() {
        if (checking) return
        checking = true
        error = null
        scope.launch {
            val res = withContext(Dispatchers.IO) { UpdateChecker.check(updates.channel) }
            checking = false
            checkedOnce = true
            res.onSuccess { info ->
                result = info
                vm.setUpdates { it.copy(lastCheck = System.currentTimeMillis()) }
            }.onFailure {
                error = "Не удалось проверить обновления. Проверьте подключение к интернету."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Обновления",
            subtitle = "Текущая версия ${BuildConfig.VERSION_NAME}",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "KupuTok ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "versionCode ${BuildConfig.VERSION_CODE}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { check() },
                        enabled = !checking,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Проверка…")
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Проверить обновления")
                        }
                    }
                }
            }

            if (error != null) {
                InfoBanner(text = error!!, tint = MaterialTheme.colorScheme.error)
            }

            if (checkedOnce && result == null && error == null) {
                InfoBanner(
                    text = "Релизов пока нет или сервер недоступен. Следите за анонсами в @KupuTOK.",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }

            result?.let { info ->
                val newer = UpdateChecker.isNewer(info.version, BuildConfig.VERSION_NAME)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Последний релиз: ${info.version}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(
                                text = if (newer) "Доступно" else "Актуально",
                                color = if (newer) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.tertiary
                            )
                        }
                        if (info.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                info.notes.take(600),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl)))
                                } catch (_: Exception) {
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Открыть страницу релиза")
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "APK в релизе подписан ключом сборки. KupuTok не устанавливает обновления автоматически.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            SectionHeader("Настройки обновлений")
            SettingSwitchCard(
                title = "Автопроверка",
                description = "Проверять наличие новой версии при запуске",
                checked = updates.autoCheck,
                onCheckedChange = { c -> vm.setUpdates { it.copy(autoCheck = c) } },
                icon = Icons.Filled.Autorenew
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Канал обновлений", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    val channels = UpdateSettings.CHANNELS
                    SegmentedOptions(
                        options = listOf("Stable", "Beta", "Alpha"),
                        selectedIndex = channels.indexOf(updates.channel).coerceAtLeast(0),
                        onSelect = { i -> vm.setUpdates { it.copy(channel = channels[i]) } }
                    )
                }
            }

            SettingActionCard(
                title = "История изменений",
                description = "Список версий KupuTok",
                icon = Icons.Filled.History,
                onClick = { navController.navigateSingle(Routes.UPDATE_HISTORY) }
            )

            InfoBanner(
                text = "Проверка использует публичный GitHub Releases. Приложение не загружает " +
                    "исполняемые файлы без вашего участия и не выполняет «тихие» обновления."
            )
        }
    }
}