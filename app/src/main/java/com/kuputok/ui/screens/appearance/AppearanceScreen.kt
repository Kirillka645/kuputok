package com.kuputok.ui.screens.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.models.AppearanceSettings
import com.kuputok.data.preferences.models.ThemeMode
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun AppearanceScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val appearance by vm.appearance.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Внешний вид",
            subtitle = "Темы, цвета, AMOLED",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Превью
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Предпросмотр",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "KupuTok",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Так выглядит акцентный цвет",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            SectionHeader("Режим темы")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val modes = ThemeMode.entries
                    SegmentedOptions(
                        options = listOf("Системная", "Светлая", "Тёмная"),
                        selectedIndex = modes.indexOf(appearance.themeMode).coerceAtLeast(0),
                        onSelect = { i -> vm.setThemeMode(modes[i]) }
                    )
                }
            }

            SettingSwitchCard(
                title = "Динамические цвета",
                description = "Палитра Material You на основе обоев",
                checked = appearance.dynamicColors,
                onCheckedChange = { c -> vm.setAppearance { it.copy(dynamicColors = c) } },
                icon = Icons.Filled.Palette
            )

            SettingSwitchCard(
                title = "AMOLED тема",
                description = "Истинно чёрный фон — экономия батареи на OLED",
                checked = appearance.amoledTheme,
                onCheckedChange = { c -> vm.setAppearance { it.copy(amoledTheme = c) } },
                icon = Icons.Filled.Contrast
            )

            SectionHeader("Акцентный цвет", "Выбор отключает динамические цвета")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(AppearanceSettings.ACCENT_COLORS) { accent ->
                    val selected = appearance.accentColorName == accent.name && !appearance.dynamicColors
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(64.dp)
                            .clickable { vm.setAccent(accent.name, accent.value) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color(accent.value), CircleShape)
                                .then(
                                    if (selected) Modifier.border(
                                        3.dp, MaterialTheme.colorScheme.onBackground, CircleShape
                                    ) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            accent.name,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            SettingActionCard(
                title = "Вернуть палитру KupuTok",
                description = "Сбросить акцент и включить динамические цвета",
                icon = Icons.Filled.Palette,
                onClick = {
                    vm.setAppearance {
                        it.copy(
                            accentColorName = "Purple",
                            accentColorValue = 0xFF9C27B0,
                            dynamicColors = true
                        )
                    }
                }
            )

            InfoBanner(
                text = "AMOLED-тема и акцентные цвета применяются ко всем экранам KupuTok " +
                    "и сохраняются после перезапуска."
            )
        }
    }
}