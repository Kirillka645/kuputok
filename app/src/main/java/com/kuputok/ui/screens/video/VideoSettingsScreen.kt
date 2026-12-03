package com.kuputok.ui.screens.video

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.models.VideoSettings
import com.kuputok.ui.components.*
import com.kuputok.ui.navigation.Routes
import com.kuputok.ui.navigation.navigateSingle
import com.kuputok.ui.player.LocalPlayerActivity
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun VideoSettingsScreen(navController: NavHostController) {
    val vm: SettingsViewModel = viewModel()
    val video by vm.video.collectAsState()
    val context = LocalContext.current
    val scroll = rememberScrollState()

    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            val intent = Intent(context, LocalPlayerActivity::class.java)
                .putExtra(LocalPlayerActivity.EXTRA_URI, uri.toString())
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scroll)
            .padding(bottom = 24.dp)
    ) {
        KupuTopBar(
            title = "Видео и проигрыватель",
            subtitle = "Скорость, качество, жесты",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingActionCard(
                title = "KupuTok Плеер",
                description = "Открыть локальное видео с настройками KupuTok",
                icon = Icons.Filled.PlayCircle,
                value = "Открыть",
                onClick = { pickVideo.launch(arrayOf("video/*")) }
            )

            InfoBanner(
                text = "Плеер работает с локальными видеофайлами и прямыми ссылками. " +
                    "Настройки скорости и жестов применяются в KupuTok Плеере; " +
                    "внутри официального приложения TikTok они не применяются."
            )

            SectionHeader("Воспроизведение")

            SettingActionCard(
                title = "Скорость воспроизведения",
                description = "От 0.25× до 3×",
                icon = Icons.Filled.Speed,
                value = VideoSettings.speedLabel(video.speed),
                onClick = { navController.navigateSingle(Routes.VIDEO_SPEED) }
            )

            SettingSwitchCard(
                title = "Запоминать скорость",
                description = "Восстанавливать выбранную скорость при следующем запуске плеера",
                checked = video.rememberSpeed,
                onCheckedChange = { c -> vm.setVideo { it.copy(rememberSpeed = c) } },
                icon = Icons.Filled.Memory
            )

            SettingSwitchCard(
                title = "Автоповтор",
                description = "Автоматически повторять ролик",
                checked = video.autoRepeat,
                onCheckedChange = { c -> vm.setVideo { it.copy(autoRepeat = c) } },
                icon = Icons.Filled.Repeat
            )

            SettingSwitchCard(
                title = "Картинка в картинке",
                description = "Плавающее окно при сворачивании плеера",
                checked = video.pictureInPicture,
                onCheckedChange = { c -> vm.setVideo { it.copy(pictureInPicture = c) } },
                icon = Icons.Filled.PictureInPictureAlt
            )

            SettingSwitchCard(
                title = "Запоминать позицию",
                description = "Продолжать просмотр с места остановки",
                checked = video.resumePosition,
                onCheckedChange = { c -> vm.setVideo { it.copy(resumePosition = c) } },
                icon = Icons.Filled.Restore
            )

            SettingSwitchCard(
                title = "Режим фокуса",
                description = "Скрывать элементы управления во время просмотра",
                checked = video.focusMode,
                onCheckedChange = { c -> vm.setVideo { it.copy(focusMode = c) } },
                icon = Icons.Filled.VisibilityOff
            )

            SectionHeader("Качество")

            SettingActionCard(
                title = "Качество видео",
                description = "Предпочитаемое качество",
                icon = Icons.Filled.HighQuality,
                value = qualityLabel(video.quality),
                onClick = { navController.navigateSingle(Routes.VIDEO_QUALITY) }
            )

            SectionHeader("Жесты")

            SettingActionCard(
                title = "Управление жестами",
                description = "Яркость, громкость, перемотка",
                icon = Icons.Filled.Gesture,
                onClick = { navController.navigateSingle(Routes.GESTURES) }
            )

            SettingSwitchCard(
                title = "Жест яркости",
                description = "Вертикальный свайп слева — яркость",
                checked = video.brightnessGesture,
                onCheckedChange = { c -> vm.setVideo { it.copy(brightnessGesture = c) } },
                icon = Icons.Filled.Brightness6
            )

            SettingSwitchCard(
                title = "Жест громкости",
                description = "Вертикальный свайп справа — громкость",
                checked = video.volumeGesture,
                onCheckedChange = { c -> vm.setVideo { it.copy(volumeGesture = c) } },
                icon = Icons.Filled.VolumeUp
            )

            SectionHeader("Субтитры")

            SettingSwitchCard(
                title = "Перевод субтитров",
                description = "Перевод доступных субтитров на русский",
                checked = video.subtitleTranslation,
                onCheckedChange = { c -> vm.setVideo { it.copy(subtitleTranslation = c) } },
                icon = Icons.Filled.Subtitles,
                badge = "Бета"
            )

            InfoBanner(
                text = "Перевод субтитров находится в разработке: «Бета» означает, что переключатель " +
                    "включает экспериментальную обработку в KupuTok Плеере, но качество перевода не гарантируется.",
                tint = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingActionCard(
                title = "Сбросить настройки видео",
                description = "Вернуть значения по умолчанию",
                icon = Icons.Filled.RestartAlt,
                onClick = {
                    vm.setVideo { VideoSettings() }
                }
            )
        }
    }
}

fun qualityLabel(q: String): String = when (q) {
    "auto" -> "Авто"
    else -> q
}