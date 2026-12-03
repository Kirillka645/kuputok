package com.kuputok.ui.screens.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.models.PrivacySettings
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.viewmodel.SettingsViewModel
import com.kuputok.utils.Sha256
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun PrivacyScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val privacy by vm.privacy.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pinHashFlow = remember {
        vm.repository.getString(PreferenceKeys.SETTINGS_PIN_HASH, "")
    }
    val pinHash by pinHashFlow.collectAsState(initial = "")

    var showSetPinDialog by remember { mutableStateOf(false) }
    var showRemovePinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    if (showSetPinDialog) {
        AlertDialog(
            onDismissRequest = { showSetPinDialog = false; pinInput = ""; pinError = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text(if (pinHash.isBlank()) "Установить PIN" else "Изменить PIN") },
            text = {
                Column {
                    Text(
                        "PIN будет запрашиваться при запуске KupuTok. Хранится только хеш — сам PIN нигде не сохраняется.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { value ->
                            pinInput = value.filter { it.isDigit() }.take(8)
                            pinError = null
                        },
                        label = { Text("PIN (4–8 цифр)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError != null,
                        supportingText = { pinError?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pinInput.length < 4) {
                        pinError = "Минимум 4 цифры"
                    } else {
                        scope.launch {
                            vm.repository.setString(
                                PreferenceKeys.SETTINGS_PIN_HASH,
                                Sha256.hash(pinInput)
                            )
                            vm.setPrivacy { it.copy(protectSettings = true) }
                        }
                        showSetPinDialog = false
                        pinInput = ""
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showSetPinDialog = false; pinInput = ""; pinError = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    KupuConfirmDialog(
        visible = showRemovePinDialog,
        title = "Удалить PIN?",
        text = "Защита паролем будет отключена, PIN удалён.",
        confirmLabel = "Удалить",
        onConfirm = {
            scope.launch { vm.repository.setString(PreferenceKeys.SETTINGS_PIN_HASH, "") }
            vm.setPrivacy { it.copy(protectSettings = false, biometricAuth = false) }
        },
        onDismiss = { showRemovePinDialog = false }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Приватность",
            subtitle = "Данные остаются на вашем устройстве",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoBanner(
                text = "KupuTok не отправляет ваши данные на серверы TikTok и не может удалять " +
                    "данные с серверов платформы. Всё, что здесь настраивается, действует локально."
            )

            SectionHeader("Локальная история")
            SettingSwitchCard(
                title = "Вести историю просмотра",
                description = "История KupuTok Плеера и сохранённых видео",
                checked = privacy.localHistoryEnabled,
                onCheckedChange = { c -> vm.setPrivacy { it.copy(localHistoryEnabled = c) } },
                icon = Icons.Filled.History
            )
            SettingSwitchCard(
                title = "Очищать историю при выходе",
                description = "Удалять локальную историю при закрытии приложения",
                checked = privacy.clearHistoryOnExit,
                onCheckedChange = { c -> vm.setPrivacy { it.copy(clearHistoryOnExit = c) } },
                icon = Icons.Filled.DeleteSweep
            )
            SettingActionCard(
                title = "История просмотра",
                description = "Просмотреть и очистить локальную историю",
                icon = Icons.Filled.ManageHistory,
                onClick = { navController.navigateSingle(Routes.HISTORY) }
            )

            SectionHeader("Защита настроек")
            SettingSwitchCard(
                title = "Защита паролем",
                description = if (pinHash.isBlank()) "PIN не установлен"
                else "PIN установлен — запрашивается при запуске",
                checked = privacy.protectSettings && pinHash.isNotBlank(),
                onCheckedChange = { c ->
                    if (c) {
                        showSetPinDialog = true
                    } else {
                        showRemovePinDialog = true
                    }
                },
                icon = Icons.Filled.Lock
            )
            SettingActionCard(
                title = if (pinHash.isBlank()) "Установить PIN" else "Изменить PIN",
                description = "4–8 цифр, хранится только хеш",
                icon = Icons.Filled.Password,
                onClick = { showSetPinDialog = true }
            )
            SettingSwitchCard(
                title = "Биометрия устройства",
                description = "Дополнительно предлагать системный отпечаток/лицо",
                checked = privacy.biometricAuth,
                onCheckedChange = { c -> vm.setPrivacy { it.copy(biometricAuth = c) } },
                icon = Icons.Filled.Fingerprint,
                enabled = pinHash.isNotBlank()
            )

            SectionHeader("Данные")
            SettingSwitchCard(
                title = "Скрывать элементы интерфейса",
                description = "Убирать чувствительные блоки из виду",
                checked = privacy.hideUiElements,
                onCheckedChange = { c -> vm.setPrivacy { it.copy(hideUiElements = c) } },
                icon = Icons.Filled.VisibilityOff
            )
            SettingActionCard(
                title = "Очистка данных",
                description = "Кэш, история, библиотека, настройки",
                icon = Icons.Filled.CleaningServices,
                onClick = { navController.navigateSingle(Routes.CLEAR_DATA) }
            )

            SettingActionCard(
                title = "Сбросить настройки приватности",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = { vm.setPrivacy { PrivacySettings() } }
            )
        }
    }
}