package com.kuputok

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import com.kuputok.ui.icons.KupuLogoImage
import com.kuputok.data.news.KupuNews
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.data.preferences.SettingsRepository
import com.kuputok.data.preferences.dataStore
import com.kuputok.data.preferences.models.PrivacySettings
import com.kuputok.data.update.UpdateChecker
import com.kuputok.ui.icons.KupuIcons
import com.kuputok.ui.navigation.AppNavigation
import com.kuputok.ui.theme.KupuTokTheme
import com.kuputok.utils.Sha256
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    companion object {
        /** Разблокировано в текущей сессии процесса. */
        var sessionUnlocked = false
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )

        setContent {
            KupuTokRoot()
        }
    }

    override fun onDestroy() {
        if (!isChangingConfigurations) {
            val app = application as KupuTokApplication
            appScope.launch {
                try {
                    val prefs = SettingsRepository(applicationContext.dataStore)
                    val privacy = prefs.privacySettings.first()
                    if (privacy.clearHistoryOnExit) {
                        withContext(Dispatchers.IO) {
                            app.database.libraryDao().clearHistory()
                        }
                    }
                } catch (_: Exception) {
                }
                appScope.coroutineContext[kotlinx.coroutines.Job]?.cancel()
            }
        }
        super.onDestroy()
    }
}

@Composable
private fun KupuTokRoot() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context.dataStore) }

    val themeMode by repository.getInt(PreferenceKeys.THEME_MODE, 0).collectAsState(initial = 0)
    val dynamicColors by repository.getBoolean(PreferenceKeys.DYNAMIC_COLORS, true).collectAsState(initial = true)
    val amoledTheme by repository.getBoolean(PreferenceKeys.AMOLED_THEME, false).collectAsState(initial = false)
    val accentColor by repository.getString(PreferenceKeys.ACCENT_COLOR, "0").collectAsState(initial = "0")
    val pinHash by repository.getString(PreferenceKeys.SETTINGS_PIN_HASH, "").collectAsState(initial = "")
    val privacy by repository.privacySettings.collectAsState(initial = PrivacySettings())

    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        1 -> false
        2 -> true
        else -> systemDark
    }
    val accentLong = accentColor.toLongOrNull() ?: 0L
    val accent = if (accentLong != 0L) Color(accentLong) else null

    var unlocked by remember { mutableStateOf(MainActivity.sessionUnlocked) }

    // Фоновые проверки при запуске
    LaunchedEffect(Unit) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                val notifications = repository.notificationSettings.first()
                val lastNews = repository.getInt(PreferenceKeys.TELEGRAM_LAST_CHECKED, 0).first()
                val latestNewsId = KupuNews.items.maxOfOrNull { it.id } ?: 0
                if (notifications.generalEnabled && notifications.telegramNotifications && latestNewsId > lastNews) {
                    KupuNews.maybeNotify(context, true, lastNews)
                    repository.setInt(PreferenceKeys.TELEGRAM_LAST_CHECKED, latestNewsId)
                }

                val updates = repository.updateSettings.first()
                if (notifications.generalEnabled && updates.autoCheck && notifications.updateNotifications) {
                    UpdateChecker.check(updates.channel).onSuccess { info ->
                        if (info != null &&
                            UpdateChecker.isNewer(info.version, BuildConfig.VERSION_NAME)
                        ) {
                            val manager =
                                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                            val notification = NotificationCompat.Builder(context, "updates_channel")
                                .setSmallIcon(R.drawable.ic_notification)
                                .setContentTitle("Доступно обновление KupuTok ${info.version}")
                                .setContentText("Откройте раздел «Обновления», чтобы узнать подробности.")
                                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                .setAutoCancel(true)
                                .build()
                            try {
                                manager.notify(1001, notification)
                            } catch (_: SecurityException) {
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    KupuTokTheme(
        darkTheme = isDarkTheme,
        dynamicColor = dynamicColors,
        amoledTheme = amoledTheme,
        accentColor = accent
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            if (privacy.protectSettings && pinHash.isNotBlank() && !unlocked) {
                PinLockScreen(
                    pinHash = pinHash,
                    biometricEnabled = privacy.biometricAuth,
                    onUnlocked = {
                        MainActivity.sessionUnlocked = true
                        unlocked = true
                    }
                )
            } else {
                AppNavigation()
            }
        }
    }
}

@Composable
private fun PinLockScreen(
    pinHash: String,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    val credentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) onUnlocked()
    }

    fun tryBiometric() {
        if (!biometricEnabled) return
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (keyguard.isDeviceSecure) {
            val intent = keyguard.createConfirmDeviceCredentialIntent(
                "KupuTok",
                "Подтвердите личность, чтобы открыть приложение"
            )
            if (intent != null) {
                try {
                    credentialLauncher.launch(intent)
                } catch (_: Exception) {
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (biometricEnabled) tryBiometric()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        KupuLogoImage(Modifier.size(72.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Icon(
            Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "KupuTok защищён",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Введите PIN для продолжения",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = { value ->
                pin = value.filter { it.isDigit() }.take(8)
                error = false
            },
            label = { Text("PIN") },
            isError = error,
            supportingText = { if (error) Text("Неверный PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (Sha256.verify(pin, pinHash)) onUnlocked() else {
                    error = true
                    pin = ""
                }
            },
            enabled = pin.length >= 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Открыть", fontWeight = FontWeight.Bold)
        }
        if (biometricEnabled) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { tryBiometric() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Биометрия устройства")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Забыли PIN? Удалите данные приложения в настройках Android — " +
                "локальные данные будут сброшены.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            textAlign = TextAlign.Center
        )
    }
}
