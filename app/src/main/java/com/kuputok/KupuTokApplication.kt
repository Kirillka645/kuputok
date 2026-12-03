package com.kuputok

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.kuputok.data.database.KupuTokDatabase

class KupuTokApplication : Application() {

    companion object {
        lateinit var instance: KupuTokApplication
            private set
    }

    val database: KupuTokDatabase by lazy {
        KupuTokDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Канал для обновлений
            val updatesChannel = NotificationChannel(
                "updates_channel",
                "Обновления",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Уведомления о новых версиях KupuTok"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 250, 250)
            }

            // Канал для загрузок
            val downloadsChannel = NotificationChannel(
                "downloads_channel",
                "Загрузки",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Уведомления о загрузках контента"
                enableVibration(false)
            }

            // Канал для Telegram
            val telegramChannel = NotificationChannel(
                "telegram_channel",
                "Telegram KupuTOK",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Новости и обновления из Telegram канала"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }

            notificationManager.createNotificationChannels(
                listOf(updatesChannel, downloadsChannel, telegramChannel)
            )
        }
    }
}