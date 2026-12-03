package com.kuputok.ui.navigation

data class SettingsEntry(
    val title: String,
    val description: String,
    val route: String,
    val section: String,
    val keywords: String = ""
)

/**
 * Каталог всех функций приложения — источник для поиска по настройкам
 * и карты разделов на главном экране.
 */
object SettingsCatalog {

    val sections = listOf(
        Section("Главная", Routes.HOME, "Обзор, быстрые действия"),
        Section("Видео и проигрыватель", Routes.VIDEO, "Скорость, качество, жесты, плеер"),
        Section("Лента и фильтры", Routes.FEED, "Реклама, LIVE, ключевые слова, хештеги"),
        Section("Скачивание", Routes.DOWNLOADS, "Менеджер загрузок, качество, форматы"),
        Section("Внешний вид", Routes.APPEARANCE, "Темы, AMOLED, акцентные цвета"),
        Section("Персонализация", Routes.PERSONALIZATION, "Иконки, прозрачность, редактор интерфейса"),
        Section("Приватность", Routes.PRIVACY, "История, защита, очистка данных"),
        Section("Уведомления", Routes.NOTIFICATIONS, "Обновления, загрузки, Telegram"),
        Section("Дополнительные возможности", Routes.EXTRAS, "Регион, OLED, серии, коллекции"),
        Section("Telegram KupuTOK", Routes.TELEGRAM, "Канал @KupuTOK, новости, обратная связь"),
        Section("Обновления", Routes.UPDATES, "Проверка версий, канал обновлений"),
        Section("О приложении", Routes.ABOUT, "Версия, лицензии, поддержка")
    )

    data class Section(val title: String, val route: String, val subtitle: String)

    val entries = listOf(
        // Видео
        SettingsEntry("Скорость воспроизведения", "От 0.25× до 3×, запоминание скорости", Routes.VIDEO_SPEED, "Видео", "speed скорость замедление ускорение"),
        SettingsEntry("Качество видео", "Предпочитаемое качество воспроизведения", Routes.VIDEO_QUALITY, "Видео", "quality качество 720p 1080p"),
        SettingsEntry("Управление жестами", "Яркость и громкость свайпами", Routes.GESTURES, "Видео", "gesture жесты яркость громкость"),
        SettingsEntry("Автоповтор", "Автоматически повторять ролик", Routes.VIDEO, "Видео", "repeat повтор loop"),
        SettingsEntry("Картинка в картинке", "Воспроизведение в плавающем окне", Routes.VIDEO, "Видео", "pip picture-in-picture окно"),
        SettingsEntry("KupuTok Плеер", "Локальный видеоплеер с настройками KupuTok", Routes.VIDEO, "Видео", "player плеер видео локальный"),
        SettingsEntry("Запоминание позиции", "Продолжать просмотр с места остановки", Routes.VIDEO, "Видео", "resume позиция продолжение"),
        SettingsEntry("Перевод субтитров", "Перевод доступных субтитров (в разработке)", Routes.VIDEO, "Видео", "subtitle субтитры перевод"),

        // Лента
        SettingsEntry("Скрыть рекламу", "Скрывать рекламные публикации", Routes.FEED, "Лента", "ads реклама"),
        SettingsEntry("Скрыть LIVE", "Скрывать прямые трансляции", Routes.FEED, "Лента", "live трансляции эфир"),
        SettingsEntry("Скрыть истории", "Скрывать Stories", Routes.FEED, "Лента", "stories истории"),
        SettingsEntry("Скрыть фото-посты", "Скрывать публикации с фото", Routes.FEED, "Лента", "photo фото посты"),
        SettingsEntry("Ключевые слова", "Чёрный и белый списки слов", Routes.FILTER_KEYWORD, "Лента", "keyword слова фильтр"),
        SettingsEntry("Хештеги", "Фильтрация по хештегам", Routes.FILTER_HASHTAG, "Лента", "hashtag теги фильтр"),
        SettingsEntry("Авторы", "Скрывать публикации авторов", Routes.FILTER_AUTHOR, "Лента", "author авторы блогеры"),
        SettingsEntry("Минимум лайков", "Порог лайков для показа", Routes.FEED, "Лента", "likes лайки порог"),
        SettingsEntry("Минимум просмотров", "Порог просмотров для показа", Routes.FEED, "Лента", "views просмотры порог"),
        SettingsEntry("Скрыть просмотренные", "Убирать уже просмотренное", Routes.FEED, "Лента", "watched просмотрено"),
        SettingsEntry("Умная лента", "Собственная лента с правилами KupuTok", Routes.SMART_FEED, "Лента", "smart feed умная лента"),

        // Загрузки
        SettingsEntry("Менеджер загрузок", "История и управление загрузками", Routes.DOWNLOADS, "Загрузки", "download загрузки скачивание"),
        SettingsEntry("Качество загрузок", "Качество сохраняемых видео", Routes.DOWNLOAD_SETTINGS, "Загрузки", "quality качество"),
        SettingsEntry("Формат загрузок", "MP4, WEBM, MKV", Routes.DOWNLOAD_SETTINGS, "Загрузки", "format формат"),
        SettingsEntry("Скачивать аудио", "Сохранять только звук", Routes.DOWNLOAD_SETTINGS, "Загрузки", "audio аудио звук"),
        SettingsEntry("Только Wi-Fi", "Не тратить мобильный трафик", Routes.DOWNLOAD_SETTINGS, "Загрузки", "wifi вайфай трафик"),

        // Внешний вид
        SettingsEntry("Тема", "Системная, светлая, тёмная", Routes.APPEARANCE, "Внешний вид", "theme тема светлая тёмная"),
        SettingsEntry("Динамические цвета", "Material You палитра", Routes.APPEARANCE, "Внешний вид", "material you динамические цвета"),
        SettingsEntry("AMOLED тема", "Истинно чёрный фон", Routes.APPEARANCE, "Внешний вид", "amoled чёрный oled"),
        SettingsEntry("Акцентный цвет", "Цвет интерфейса KupuTok", Routes.APPEARANCE, "Внешний вид", "accent акцент цвет"),
        SettingsEntry("Набор иконок", "Стиль иконок приложения", Routes.PERSONALIZATION, "Персонализация", "icons иконки"),
        SettingsEntry("Прозрачность", "Прозрачность элементов", Routes.PERSONALIZATION, "Персонализация", "transparency прозрачность"),
        SettingsEntry("Редактор интерфейса", "Скрытие элементов оформления", Routes.PERSONALIZATION, "Персонализация", "editor редактор элементы"),
        SettingsEntry("Анимации", "Включить плавные переходы", Routes.PERSONALIZATION, "Персонализация", "animations анимации"),

        // Приватность
        SettingsEntry("История просмотра", "Локальная история и её очистка", Routes.HISTORY, "Приватность", "history история"),
        SettingsEntry("Очистка данных", "Кэш и локальные данные модификации", Routes.CLEAR_DATA, "Приватность", "clear очистка кэш данные"),
        SettingsEntry("Защита настроек", "Пароль или биометрия на настройки", Routes.PRIVACY, "Приватность", "protect защита пароль"),
        SettingsEntry("Скрытие элементов", "Скрывать элементы интерфейса", Routes.PRIVACY, "Приватность", "hide скрытие ui"),

        // Уведомления
        SettingsEntry("Общие уведомления", "Включить уведомления", Routes.NOTIFICATIONS, "Уведомления", "notifications уведомления"),
        SettingsEntry("Уведомления об обновлениях", "Новые версии KupuTok", Routes.NOTIFICATIONS, "Уведомления", "updates обновления"),
        SettingsEntry("Уведомления о загрузках", "Статус загрузок", Routes.NOTIFICATIONS, "Уведомления", "downloads загрузки"),
        SettingsEntry("Звук и вибрация", "Параметры уведомлений", Routes.NOTIFICATIONS, "Уведомления", "sound vibration звук вибрация"),

        // Дополнительно
        SettingsEntry("Регион", "Региональные настройки в поддерживаемых пределах", Routes.EXTRAS, "Дополнительно", "region регион"),
        SettingsEntry("Защита OLED", "Защита от выгорания пикселей", Routes.EXTRAS, "Дополнительно", "oled выгорание burn-in"),
        SettingsEntry("Серии в чатах", "Напоминания о сериях", Routes.EXTRAS, "Дополнительно", "streak серии"),
        SettingsEntry("Коллекции видео", "Собственные подборки и заметки", Routes.LIBRARY, "Дополнительно", "collections коллекции избранное"),
        SettingsEntry("Расширения комментариев", "Дополнительные настройки комментариев", Routes.EXTRAS, "Дополнительно", "comments комментарии"),

        // Telegram / обновления / о приложении
        SettingsEntry("Telegram KupuTOK", "Канал @KupuTOK и новости", Routes.TELEGRAM, "Telegram", "telegram канал новости"),
        SettingsEntry("Обратная связь", "Отзывы и предложения", Routes.FEEDBACK, "Telegram", "feedback отзыв связь"),
        SettingsEntry("Проверка обновлений", "Проверить новую версию", Routes.UPDATES, "Обновления", "update обновление версия"),
        SettingsEntry("История изменений", "Список версий KupuTok", Routes.UPDATE_HISTORY, "Обновления", "changelog изменения"),
        SettingsEntry("О приложении", "Версия, лицензии, поддержка", Routes.ABOUT, "О приложении", "about версия лицензия")
    )

    fun search(query: String): List<SettingsEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return entries.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.description.lowercase().contains(q) ||
                entry.section.lowercase().contains(q) ||
                entry.keywords.lowercase().contains(q)
        }
    }
}