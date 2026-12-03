<div align="center">

# KupuTok

**Твой TikTok. Твои правила.**

[![Release](https://img.shields.io/github/v/release/Kirillka645/kuputok?style=for-the-badge&color=9C27B0)](https://github.com/Kirillka645/kuputok/releases)
[![CI](https://img.shields.io/github/actions/workflow/status/Kirillka645/kuputok/ci.yml?style=for-the-badge&label=CI)](https://github.com/Kirillka645/kuputok/actions)
[![Telegram](https://img.shields.io/badge/Telegram-@KupuTOK-0088CC?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/KupuTOK)
[![License](https://img.shields.io/badge/License-GPL--3.0-FE2C55?style=for-the-badge)](LICENSE)

Независимое приложение-компаньон для TikTok: расширенные настройки видео,
умная лента, библиотека с коллекциями, локальный плеер, приватность и Telegram-интеграция.

**Android 8.0+ • Kotlin • Jetpack Compose • Material 3**

</div>

---

## 🎧 Фирменная иконка

Нота с поднимающимся паром и хроматическим свечением — отсылка к языку TikTok,
но с собственным характером KupuTok. Иконка — адаптивная (adaptive icon),
поддерживает монохромный режим Android 13+ и тему Material You.

## ✨ Возможности

| Раздел | Что умеет |
|---|---|
| 🎬 **KupuTok Плеер** | Скорость 0.25×–3×, жесты яркости/громкости, двойной тап ±10 с, PiP, автоповтор, запоминание позиции |
| 🔍 **Лента и фильтры** | Скрытие рекламы / LIVE / Stories / фото-постов, чёрные и белые списки слов, хештегов, авторов, пороги лайков и просмотров |
| 🪄 **Умная лента** | Ваши правила применяются к сохранённой библиотеке — реально, не имитация |
| 📚 **Библиотека** | Коллекции с цветами, избранное, заметки, поиск, статистика |
| 💾 **Загрузки** | Системный DownloadManager, качество/формат, прогресс, отмена, история |
| 🎨 **Внешний вид** | Системная/светлая/тёмная тема, **AMOLED**, Material You, 8 акцентных цветов, редактор интерфейса |
| 🔒 **Приватность** | PIN-замок (SHA-256), биометрия Keyguard, локальная история, очистка данных |
| 📱 **Telegram** | Канал [@KupuTOK](https://t.me/KupuTOK), новости, обратная связь, уведомления — по желанию |
| 🔄 **Обновления** | Проверка GitHub Releases, подписанный APK, SHA-256, без «тихих» OTA |

### Собственные эксклюзивы
- **Редактор интерфейса** — скрывайте блоки главного экрана
- **Защита OLED** — приглушение статичных элементов
- **Заметки к видео** и перенос между коллекциями
- **Офлайн-новости проекта** с локальными уведомлениями
- **Полностью русский интерфейс** и продуманная навигация с поиском по настройкам

## 🚀 Установка

### Готовый APK
Скачайте последний релиз: **[Releases](https://github.com/Kirillka645/kuputok/releases)**

```bash
adb install KupuTok-1.0.0.apk
```

### Сборка из исходников
Требования: JDK 17, Android SDK 34.

```bash
git clone https://github.com/Kirillka645/kuputok.git
cd kuputok
./gradlew :app:assembleDebug        # debug APK
./gradlew :app:assembleRelease      # release (подпись через env, см. ниже)
```

Подпись релиза (переменные окружения):
```bash
export KUPUTOK_KEYSTORE_PATH=/path/to/release.jks
export KUPUTOK_KEYSTORE_PASSWORD=•••
export KUPUTOK_KEY_ALIAS=kuputok
export KUPUTOK_KEY_PASSWORD=•••
./gradlew :app:assembleRelease
```

## 🧱 Архитектура

```
app/src/main/java/com/kuputok/
├── data/
│   ├── database/      # Room: загрузки, библиотека, коллекции, история
│   ├── preferences/   # DataStore: типизированные настройки (SettingsRepository)
│   ├── repository/    # DownloadRepository (DownloadManager), LibraryRepository
│   ├── model/         # Доменные модели
│   ├── news/          # Новости проекта + уведомления
│   └── update/        # Проверка GitHub Releases
├── ui/
│   ├── components/    # Дизайн-система KupuTok (карточки, слайдеры, бейджи)
│   ├── icons/         # Собственные иконки (логотип, Telegram)
│   ├── navigation/    # Routes, NavHost, каталог настроек для поиска
│   ├── player/        # KupuTok Плеер (VideoView + жесты + PiP)
│   ├── screens/       # 20+ экранов
│   ├── theme/         # Material 3, AMOLED, акценты
│   └── viewmodel/     # SettingsViewModel, DownloadsViewModel, LibraryViewModel
└── utils/             # SHA-256, форматирование
```

**Паттерны:** MVVM, Repository, unidirectional data flow (StateFlow), DataStore + Room,
Compose-only UI, отсутствие Hilt — минимум зависимостей ради стабильности сборки.

## 🔐 Безопасность

- PIN хранится **только как SHA-256 хеш**, сам PIN нигде не сохраняется
- Никакой телеметрии, рекламных SDK и сетевых запросов с персональными данными
- Сеть используется только для проверки обновлений (GitHub API) и открытия Telegram
- Обновления **никогда не устанавливаются автоматически** — только ссылка на релиз
- Резервное копирование настроек через Android Backup (правила в `res/xml`)

## ⚠️ Честные ограничения

KupuTok — **независимый компаньон**, а не модификация APK TikTok и не связан с ByteDance.

- Настройки видео действуют в **KupuTok Плеере**; официальное приложение TikTok ими не управляется
- Лента TikTok формируется серверами платформы — фильтры применяются к библиотеке KupuTok
- **Регион**, **серии в чатах** и **расширения комментариев** явно помечены статусом «Ограничено»:
  они требуют доступа, которого у сторонних приложений нет. KupuTok их не имитирует
- Скачивание — только прямые ссылки, которые вы вправе сохранять. DRM не обходится
- Приложение не запрашивает учётные данные TikTok

## 🗺️ Планы

- [ ] Перевод субтитров в плеере (бета → стабильно)
- [ ] Импорт/экспорт библиотеки (JSON)
- [ ] Виджет быстрых переключателей
- [ ] Автоматические резервные копии настроек
- [ ] Локализация: English, Español, Deutsch

## 🤝 Сообщество

- **Telegram:** [@KupuTOK](https://t.me/KupuTOK) — новости, обратная связь
- **Issues:** [github.com/Kirillka645/kuputok/issues](https://github.com/Kirillka645/kuputok/issues)

## 📄 Лицензия

GNU General Public License v3.0 — см. [LICENSE](LICENSE).

KupuTok не аффилирован с TikTok/ByteDance. TikTok является товарным знаком ByteDance Ltd.
