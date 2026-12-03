package com.kuputok.data.news

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.kuputok.R

data class KupuNewsItem(
    val id: Int,
    val title: String,
    val summary: String,
    val date: String
)

/**
 * Новости проекта KupuTok, встроенные в приложение.
 * Канал @KupuTOK — основной источник новостей; здесь — офлайн-копия ключевых анонсов.
 */
object KupuNews {
    val items = listOf(
        KupuNewsItem(
            id = 4,
            title = "KupuTok 1.0 — стабильный релиз",
            summary = "Полный набор настроек: видео, лента, приватность, библиотека, Telegram-интеграция.",
            date = "04.12.2026"
        ),
        KupuNewsItem(
            id = 3,
            title = "KupuTok Плеер",
            summary = "Локальный плеер со скоростью 0.25×–3×, жестами яркости/громкости и PiP.",
            date = "03.12.2026"
        ),
        KupuNewsItem(
            id = 2,
            title = "Умная лента и библиотека",
            summary = "Правила фильтрации теперь применяются к вашим сохранённым видео.",
            date = "02.12.2026"
        ),
        KupuNewsItem(
            id = 1,
            title = "Защита PIN и приватность",
            summary = "PIN-замок при запуске, локальная история, очистка данных одним экраном.",
            date = "01.12.2026"
        )
    )

    const val CHANNEL_URL = "https://t.me/KupuTOK"
    const val CHANNEL_NAME = "@KupuTOK"

    /**
     * Показывает локальное уведомление о новых анонсах, если пользователь
     * добровольно включил уведомления Telegram.
     */
    fun maybeNotify(context: Context, enabled: Boolean, lastSeenId: Int) {
        if (!enabled) return
        val latest = items.maxByOrNull { it.id } ?: return
        if (latest.id <= lastSeenId) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, "telegram_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("KupuTOK — ${latest.title}")
            .setContentText(latest.summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(latest.summary))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(latest.id + 100, notification)
        } catch (_: SecurityException) {
        }
    }
}