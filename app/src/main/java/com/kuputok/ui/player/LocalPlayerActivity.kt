package com.kuputok.ui.player

import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import com.kuputok.KupuTokApplication
import com.kuputok.data.preferences.SettingsRepository
import com.kuputok.data.preferences.dataStore
import com.kuputok.data.preferences.models.VideoSettings
import com.kuputok.ui.theme.KupuTokTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * KupuTok Плеер — локальный видеоплеер с настройками KupuTok:
 * скорость 0.25×–3×, автоповтор, PiP, жесты яркости/громкости,
 * запоминание позиции, защита OLED.
 */
class LocalPlayerActivity : ComponentActivity() {

    companion object {
        const val EXTRA_URI = "extra_uri"
        const val EXTRA_TITLE = "extra_title"
        const val PREFS = "kupu_player"
    }

    private var pipEnabled = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uriString = intent.getStringExtra(EXTRA_URI)
        val title = intent.getStringExtra(EXTRA_TITLE)
            ?: Uri.parse(uriString ?: "").lastPathSegment
            ?: "Видео"

        if (uriString == null) {
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val app = application as KupuTokApplication
                app.database.libraryDao().insertHistory(
                    com.kuputok.data.database.entities.WatchHistoryEntity(
                        title = title,
                        author = "KupuTok Плеер"
                    )
                )
            } catch (_: Exception) {
            }
        }

        setContent {
            KupuTokTheme {
                PlayerScreen(
                    uri = Uri.parse(uriString),
                    title = title,
                    onClose = { finish() },
                    onPipChanged = { enabled -> pipEnabled = enabled }
                )
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (pipEnabled) enterPipIfPossible()
    }

    private fun enterPipIfPossible() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                enterPictureInPictureMode(
                    PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(9, 16))
                        .build()
                )
            } catch (_: Exception) {
            }
        }
    }
}

@Composable
private fun PlayerScreen(
    uri: Uri,
    title: String,
    onClose: () -> Unit,
    onPipChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val prefs: SharedPreferences = remember {
        context.getSharedPreferences(LocalPlayerActivity.PREFS, Context.MODE_PRIVATE)
    }

    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(true) }
    var isPrepared by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1.0f) }
    var autoRepeat by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(false) }
    var brightnessGesture by remember { mutableStateOf(true) }
    var volumeGesture by remember { mutableStateOf(true) }
    var resumePosition by remember { mutableStateOf(true) }
    var oledProtection by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var controlsVisible by remember { mutableStateOf(true) }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    // Настройки KupuTok
    LaunchedEffect(Unit) {
        try {
            val repo = SettingsRepository(context.dataStore)
            val settings = repo.videoSettings.first()
            val appearance = repo.appearanceSettings.first()
            speed = settings.speed
            autoRepeat = settings.autoRepeat
            focusMode = settings.focusMode
            brightnessGesture = settings.brightnessGesture
            volumeGesture = settings.volumeGesture
            resumePosition = settings.resumePosition
            oledProtection = appearance.oledBurnInProtection
            onPipChanged(settings.pictureInPicture)
        } catch (_: Exception) {
        }
    }

    // Применение скорости
    LaunchedEffect(speed, player, isPrepared) {
        val mp = player ?: return@LaunchedEffect
        if (!isPrepared) return@LaunchedEffect
        try {
            mp.playbackParams = mp.playbackParams.setSpeed(speed)
        } catch (_: Exception) {
        }
    }

    // Позиция
    LaunchedEffect(player, isPrepared) {
        while (player != null) {
            try {
                player?.let { mp ->
                    if (isPrepared) {
                        position = mp.currentPosition.toLong()
                        duration = mp.duration.toLong().coerceAtLeast(0)
                        isPlaying = mp.isPlaying
                    }
                }
            } catch (_: Exception) {
            }
            delay(350)
        }
    }

    // Автоскрытие контролов
    LaunchedEffect(controlsVisible, isPlaying, focusMode) {
        if (controlsVisible && isPlaying) {
            delay(if (focusMode) 1500 else 3500)
            controlsVisible = false
        }
    }

    // Сохранение позиции и освобождение плеера
    DisposableEffect(Unit) {
        onDispose {
            try {
                if (resumePosition && isPrepared) {
                    prefs.edit().putLong("pos_${uri.hashCode()}", position).apply()
                }
                player?.release()
                player = null
            } catch (_: Exception) {
            }
        }
    }

    fun togglePlay() {
        val mp = player ?: return
        try {
            if (mp.isPlaying) mp.pause() else mp.start()
            isPlaying = mp.isPlaying
        } catch (_: Exception) {
        }
    }

    fun seekRelative(deltaMs: Int) {
        val mp = player ?: return
        try {
            val target = (mp.currentPosition + deltaMs).coerceIn(0, mp.duration.coerceAtLeast(0))
            mp.seekTo(target)
        } catch (_: Exception) {
        }
    }

    fun adjustBrightness(delta: Float) {
        activity ?: return
        val attrs = activity.window.attributes
        val current = if (attrs.screenBrightness < 0f) 0.5f else attrs.screenBrightness
        attrs.screenBrightness = (current + delta).coerceIn(0.05f, 1f)
        activity.window.attributes = attrs
    }

    fun adjustVolume(raise: Boolean) {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (raise) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            0
        )
    }

    val controlAlpha = if (oledProtection) 0.55f else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(brightnessGesture, volumeGesture) {
                    detectVerticalDragGestures(
                        onDragStart = { controlsVisible = !focusMode },
                        onVerticalDrag = { change, dragAmount ->
                            val width = size.width.toFloat()
                            val x = change.position.x
                            val delta = -dragAmount / size.height.toFloat()
                            when {
                                x < width / 2 && brightnessGesture -> adjustBrightness(delta)
                                x >= width / 2 && volumeGesture -> adjustVolume(delta > 0)
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = { offset ->
                            val third = size.width / 3f
                            when {
                                offset.x < third -> seekRelative(-10_000)
                                offset.x > size.width - third -> seekRelative(10_000)
                                else -> togglePlay()
                            }
                        },
                        onLongPress = {
                            player?.let { mp ->
                                try {
                                    mp.playbackParams = mp.playbackParams.setSpeed(2f)
                                } catch (_: Exception) {
                                }
                            }
                        }
                    )
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    SurfaceView(ctx).apply {
                        holder.addCallback(object : SurfaceHolder.Callback {
                            override fun surfaceCreated(holder: SurfaceHolder) {
                                val mp = MediaPlayer()
                                try {
                                    mp.setDataSource(ctx, uri)
                                    mp.setSurface(holder.surface)
                                    mp.setOnPreparedListener { prepared ->
                                        player = prepared
                                        isPrepared = true
                                        try {
                                            prepared.playbackParams =
                                                prepared.playbackParams.setSpeed(speed)
                                        } catch (_: Exception) {
                                        }
                                        if (resumePosition) {
                                            val saved = prefs.getLong("pos_${uri.hashCode()}", 0L)
                                            if (saved > 0) prepared.seekTo(saved.toInt())
                                        }
                                        prepared.start()
                                        isPlaying = true
                                    }
                                    mp.setOnCompletionListener {
                                        if (autoRepeat) {
                                            it.seekTo(0)
                                            it.start()
                                            isPlaying = true
                                        } else {
                                            isPlaying = false
                                        }
                                    }
                                    mp.setOnErrorListener { _, _, _ ->
                                        isPlaying = false
                                        true
                                    }
                                    mp.prepareAsync()
                                } catch (e: Exception) {
                                    try {
                                        mp.release()
                                    } catch (_: Exception) {
                                    }
                                }
                            }

                            override fun surfaceChanged(
                                holder: SurfaceHolder,
                                format: Int,
                                width: Int,
                                height: Int
                            ) = Unit

                            override fun surfaceDestroyed(holder: SurfaceHolder) {
                                try {
                                    player?.release()
                                } catch (_: Exception) {
                                }
                                player = null
                                isPrepared = false
                            }
                        })
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Верхняя панель
        if (controlsVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f * controlAlpha))
                    .padding(start = 8.dp, end = 8.dp, top = 40.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = Color.White)
                }
                Text(
                    text = title,
                    color = Color.White.copy(alpha = controlAlpha),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { autoRepeat = !autoRepeat }) {
                    Icon(
                        Icons.Filled.Repeat,
                        contentDescription = "Автоповтор",
                        tint = if (autoRepeat) Color(0xFF25F4EE) else Color.White
                    )
                }
            }
        }

        // Нижние контролы
        if (controlsVisible) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f * controlAlpha))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val progress = if (duration > 0) position.toFloat() / duration else 0f
                Slider(
                    value = progress.coerceIn(0f, 1f),
                    onValueChange = { p ->
                        try {
                            player?.seekTo((duration * p).toInt())
                        } catch (_: Exception) {
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF25F4EE),
                        activeTrackColor = Color(0xFF25F4EE),
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatTime(position)} / ${formatTime(duration)}",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { togglePlay() }) {
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Пауза/воспроизведение",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Speed,
                            contentDescription = null,
                            tint = Color(0xFF25F4EE),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = VideoSettings.speedLabel(speed),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { s ->
                        val selected = speed == s
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) Color(0xFF25F4EE) else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(vertical = 8.dp)
                                .pointerInput(s) {
                                    detectTapGestures(onTap = { speed = s })
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = VideoSettings.speedLabel(s),
                                color = if (selected) Color.Black else Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (!isPlaying && !controlsVisible && isPrepared) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Пауза",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}