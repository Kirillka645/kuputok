package com.kuputok.ui.screens.personalization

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.models.AppearanceSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun PersonalizationScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val appearance by vm.appearance.collectAsState()

    val hideHero by remember { vm.repository.getBoolean(PreferenceKeys.UI_HIDE_HERO, false) }
        .collectAsState(initial = false)
    val hideSearch by remember { vm.repository.getBoolean(PreferenceKeys.UI_HIDE_SEARCH, false) }
        .collectAsState(initial = false)
    val hideStats by remember { vm.repository.getBoolean(PreferenceKeys.UI_HIDE_STATS, false) }
        .collectAsState(initial = false)
    val hideTelegram by remember { vm.repository.getBoolean(PreferenceKeys.UI_HIDE_TELEGRAM, false) }
        .collectAsState(initial = false)

    val scope = rememberCoroutineScope()

    fun setUiFlag(key: String, value: Boolean) {
        scope.launch { vm.repository.setBoolean(key, value) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Персонализация",
            subtitle = "Иконки, прозрачность, редактор интерфейса",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader("Набор иконок")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val packs = AppearanceSettings.ICON_PACKS
                    SegmentedOptions(
                        options = packs,
                        selectedIndex = packs.indexOf(appearance.iconPack).coerceAtLeast(0),
                        onSelect = { i -> vm.setAppearance { it.copy(iconPack = packs[i]) } }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Стиль применяется к иконкам внутри приложения. Системная иконка " +
                            "KupuTok задаётся адаптивной иконкой и меняется в лаунчере.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }
            }

            SectionHeader("Прозрачность и масштаб")
            SettingSliderCard(
                title = "Прозрачность элементов",
                value = appearance.transparencyLevel,
                onValueChange = { v -> vm.setAppearance { it.copy(transparencyLevel = v) } },
                valueRange = 0.3f..1f,
                steps = 6,
                description = "Меньше — прозрачнее поверхности",
                valueLabel = { "${(it * 100).toInt()}%" },
                icon = Icons.Filled.Opacity
            )
            SettingSliderCard(
                title = "Масштаб интерфейса",
                value = appearance.uiScale,
                onValueChange = { v -> vm.setAppearance { it.copy(uiScale = v) } },
                valueRange = 0.8f..1.3f,
                steps = 4,
                description = "Размер элементов KupuTok",
                valueLabel = { "${(it * 100).toInt()}%" },
                icon = Icons.Filled.AspectRatio
            )

            SettingSwitchCard(
                title = "Анимации",
                description = "Плавные переходы между экранами",
                checked = appearance.animationsEnabled,
                onCheckedChange = { c -> vm.setAppearance { it.copy(animationsEnabled = c) } },
                icon = Icons.Filled.Animation
            )

            SectionHeader("Защита OLED")
            SettingSwitchCard(
                title = "Защита от выгорания",
                description = "Приглушать статичные элементы в плеере и тёмных экранах",
                checked = appearance.oledBurnInProtection,
                onCheckedChange = { c -> vm.setAppearance { it.copy(oledBurnInProtection = c) } },
                icon = Icons.Filled.HealthAndSafety
            )

            SectionHeader("Редактор интерфейса", "Скрыть блоки главного экрана")
            SettingSwitchCard(
                title = "Скрыть шапку KupuTok",
                description = "Верхний градиентный блок",
                checked = hideHero,
                onCheckedChange = { setUiFlag(PreferenceKeys.UI_HIDE_HERO, it) },
                icon = Icons.Filled.ViewAgenda
            )
            SettingSwitchCard(
                title = "Скрыть поиск",
                description = "Строка поиска на главной",
                checked = hideSearch,
                onCheckedChange = { setUiFlag(PreferenceKeys.UI_HIDE_SEARCH, it) },
                icon = Icons.Filled.SearchOff
            )
            SettingSwitchCard(
                title = "Скрыть статистику",
                description = "Плитки с числами на главной",
                checked = hideStats,
                onCheckedChange = { setUiFlag(PreferenceKeys.UI_HIDE_STATS, it) },
                icon = Icons.Filled.QueryStats
            )
            SettingSwitchCard(
                title = "Скрыть промо Telegram",
                description = "Карточка канала на главной",
                checked = hideTelegram,
                onCheckedChange = { setUiFlag(PreferenceKeys.UI_HIDE_TELEGRAM, it) },
                icon = Icons.Filled.Campaign
            )

            InfoBanner(
                text = "Изменения интерфейса применяются сразу и сохраняются. " +
                    "Скрытые блоки можно вернуть в любой момент."
            )
        }
    }
}