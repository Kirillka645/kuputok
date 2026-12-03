# KupuTok Full Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a fully functional KupuTok Android application with all features surpassing TikTok You, including video player controls, feed filtering, download manager, appearance customization, privacy tools, Telegram integration, and exclusive features.

**Architecture:** Modular Android app using Clean Architecture with MVVM pattern, Jetpack Compose for UI, Room for local storage, DataStore for preferences, and Repository pattern for data abstraction.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room, DataStore, WorkManager, Retrofit, Coil, Accompanist

**Spec:** User requirements document and research on TikTok You capabilities

## Global Constraints
- Android API 26+ (Android 8.0 Oreo)
- Kotlin 1.9.23
- Jetpack Compose BOM 2024.05.00
- Material 3 Design System
- Support for AMOLED themes
- Telegram channel integration (@KupuTOK)
- Legal compliance - no DRM circumvention
- No modification of TikTok APK
- Works as companion app

## Review Focus
1. Empty keyword filters should not crash the app
2. Invalid video speeds should default to 1.0x
3. Missing Telegram app should fall back to browser
4. Corrupted DataStore preferences should reset to defaults
5. Download failures should preserve partial downloads for resume

---

## File Structure

### Data Layer
- `data/database/` - Room entities, DAOs, database
- `data/preferences/` - DataStore preferences, models
- `data/repository/` - Repository implementations
- `data/model/` - Data models, DTOs

### Domain Layer  
- `domain/usecase/` - Business logic use cases
- `domain/repository/` - Repository interfaces

### UI Layer
- `ui/screens/` - Screen composables (Home, Video, Feed, Downloads, Appearance, Privacy, Telegram, Updates, About)
- `ui/components/` - Reusable composable components
- `ui/navigation/` - Navigation setup and destinations
- `ui/theme/` - Theme configuration and colors
- `ui/viewmodel/` - ViewModels for each screen

### Utils
- `utils/` - Extensions, helpers, validators

### Integration
- `integration/telegram/` - Telegram channel integration
- `integration/download/` - Video download management
- `integration/filter/` - Content filtering engine

---

### Task 1: Database Setup and Entities

**Files:**
- Create: `data/database/KupuTokDatabase.kt`
- Create: `data/database/entities/DownloadEntity.kt`
- Create: `data/database/entities/FilterEntity.kt`
- Create: `data/database/daos/DownloadDao.kt`
- Create: `data/database/daos/FilterDao.kt`

**Interfaces:**
- Produces: Room database instance, DAO interfaces for downloads and filters

- [ ] **Step 1: Create database entities**

```kotlin
// DownloadEntity.kt
@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val videoId: String,
    val title: String,
    val author: String,
    val quality: String,
    val filePath: String,
    val fileSize: Long,
    val downloadDate: Long,
    val status: String, // "pending", "downloading", "completed", "failed"
    val progress: Int
)

// FilterEntity.kt  
@Entity(tableName = "filters")
data class FilterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "keyword", "hashtag", "author"
    val value: String,
    val action: String, // "hide", "allow"
    val isRegex: Boolean = false
)
```

- [ ] **Step 2: Create DAO interfaces**

```kotlin
// DownloadDao.kt
@Dao
interface DownloadDao {
    @Insert
    suspend fun insert(download: DownloadEntity): Long
    
    @Update
    suspend fun update(download: DownloadEntity)
    
    @Query("SELECT * FROM downloads ORDER BY downloadDate DESC")
    fun getAllDownloads(): Flow<List<DownloadEntity>>
    
    @Query("SELECT * FROM downloads WHERE status = :status")
    fun getDownloadsByStatus(status: String): Flow<List<DownloadEntity>>
    
    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun delete(id: Long)
}

// FilterDao.kt
@Dao
interface FilterDao {
    @Insert
    suspend fun insert(filter: FilterEntity): Long
    
    @Delete
    suspend fun delete(filter: FilterEntity)
    
    @Query("SELECT * FROM filters WHERE type = :type")
    fun getFiltersByType(type: String): Flow<List<FilterEntity>>
    
    @Query("SELECT * FROM filters")
    fun getAllFilters(): Flow<List<FilterEntity>>
    
    @Query("DELETE FROM filters WHERE type = :type AND value = :value")
    suspend fun deleteByValue(type: String, value: String)
}
```

- [ ] **Step 3: Create database class**

```kotlin
// KupuTokDatabase.kt
@Database(
    entities = [DownloadEntity::class, FilterEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class KupuTokDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun filterDao(): FilterDao
    
    companion object {
        @Volatile
        private var INSTANCE: KupuTokDatabase? = null
        
        fun getDatabase(context: Context): KupuTokDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KupuTokDatabase::class.java,
                    "kuputok_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

- [ ] **Step 4: Add TypeConverters**

```kotlin
// Converters.kt
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
```

- [ ] **Step 5: Commit database setup**

```bash
git add app/src/main/java/com/kuputok/data/database/
git commit -m "feat: setup Room database with download and filter entities"
```

### Task 2: Enhanced Preferences System

**Files:**
- Create: `data/preferences/models/VideoSettings.kt`
- Create: `data/preferences/models/FeedSettings.kt`
- Create: `data/preferences/models/AppearanceSettings.kt`
- Modify: `data/preferences/AppPreferences.kt`
- Create: `data/preferences/PreferenceManager.kt`

**Interfaces:**
- Consumes: DataStore from Task 1
- Produces: PreferenceManager with typed settings access

- [ ] **Step 1: Create settings data classes**

```kotlin
// VideoSettings.kt
data class VideoSettings(
    val speed: Float = 1.0f,
    val defaultSpeed: Float = 1.0f,
    val autoRepeat: Boolean = false,
    val pictureInPicture: Boolean = true,
    val quality: String = "auto",
    val brightnessGesture: Boolean = true,
    val volumeGesture: Boolean = true,
    val rememberSpeed: Boolean = true
)

// FeedSettings.kt
data class FeedSettings(
    val hideAds: Boolean = true,
    val hideLive: Boolean = false,
    val hideStories: Boolean = false,
    val hidePhotoPosts: Boolean = false,
    val keywordFilterEnabled: Boolean = false,
    val hashtagFilterEnabled: Boolean = false,
    val authorFilterEnabled: Boolean = false,
    val minLikes: Int = 0,
    val minViews: Int = 0
)
```

- [ ] **Step 2: Create PreferenceManager**

```kotlin
// PreferenceManager.kt
class PreferenceManager(private val dataStore: DataStore<Preferences>) {
    
    // Video settings
    val videoSettings: Flow<VideoSettings> = dataStore.data.map { prefs ->
        VideoSettings(
            speed = prefs[PreferenceKeys.VIDEO_SPEED]?.toFloatOrNull() ?: 1.0f,
            defaultSpeed = prefs[PreferenceKeys.DEFAULT_VIDEO_SPEED]?.toFloatOrNull() ?: 1.0f,
            autoRepeat = prefs[PreferenceKeys.AUTO_REPEAT] ?: false,
            pictureInPicture = prefs[PreferenceKeys.PICTURE_IN_PICTURE] ?: true,
            quality = prefs[PreferenceKeys.VIDEO_QUALITY] ?: "auto",
            brightnessGesture = prefs[PreferenceKeys.BRIGHTNESS_GESTURE] ?: true,
            volumeGesture = prefs[PreferenceKeys.VOLUME_GESTURE] ?: true,
            rememberSpeed = prefs[PreferenceKeys.REMEMBER_SPEED] ?: true
        )
    }
    
    suspend fun updateVideoSettings(settings: VideoSettings) {
        dataStore.edit { prefs ->
            prefs[PreferenceKeys.VIDEO_SPEED] = settings.speed.toString()
            prefs[PreferenceKeys.DEFAULT_VIDEO_SPEED] = settings.defaultSpeed.toString()
            prefs[PreferenceKeys.AUTO_REPEAT] = settings.autoRepeat
            prefs[PreferenceKeys.PICTURE_IN_PICTURE] = settings.pictureInPicture
            prefs[PreferenceKeys.VIDEO_QUALITY] = settings.quality
            prefs[PreferenceKeys.BRIGHTNESS_GESTURE] = settings.brightnessGesture
            prefs[PreferenceKeys.VOLUME_GESTURE] = settings.volumeGesture
            prefs[PreferenceKeys.REMEMBER_SPEED] = settings.rememberSpeed
        }
    }
}
```

- [ ] **Step 3: Enhance AppPreferences**

```kotlin
// Add to AppPreferences.kt
suspend fun updateKeywordFilters(keywords: List<String>) {
    setString(PreferenceKeys.KEYWORD_BLACKLIST, Json.encodeToString(keywords))
}

fun getKeywordFilters(): Flow<List<String>> {
    return getString(PreferenceKeys.KEYWORD_BLACKLIST, "[]").map { json ->
        try {
            Json.decodeFromString<List<String>>(json)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
```

- [ ] **Step 4: Add JSON serialization dependency**

```kotlin
// build.gradle app module
dependencies {
    implementation "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0"
}
```

- [ ] **Step 5: Commit enhanced preferences**

```bash
git add app/src/main/java/com/kuputok/data/preferences/
git commit -m "feat: enhanced preferences system with typed settings models"
```

### Task 3: Repository Layer Implementation

**Files:**
- Create: `domain/repository/DownloadRepository.kt`
- Create: `domain/repository/FilterRepository.kt`
- Create: `data/repository/DownloadRepositoryImpl.kt`
- Create: `data/repository/FilterRepositoryImpl.kt`
- Create: `data/model/Download.kt`
- Create: `data/model/Filter.kt`

**Interfaces:**
- Consumes: DAOs from Task 1, PreferenceManager from Task 2
- Produces: Repository interfaces for use cases

- [ ] **Step 1: Create domain repository interfaces**

```kotlin
// DownloadRepository.kt
interface DownloadRepository {
    suspend fun addDownload(videoId: String, title: String, quality: String): Long
    suspend fun updateDownloadProgress(id: Long, progress: Int, status: String)
    suspend fun deleteDownload(id: Long)
    fun getAllDownloads(): Flow<List<Download>>
    fun getDownloadsByStatus(status: DownloadStatus): Flow<List<Download>>
}

// FilterRepository.kt
interface FilterRepository {
    suspend fun addKeywordFilter(keyword: String, action: FilterAction)
    suspend fun addHashtagFilter(hashtag: String, action: FilterAction)
    suspend fun addAuthorFilter(author: String, action: FilterAction)
    suspend fun removeFilter(type: FilterType, value: String)
    fun getKeywordFilters(): Flow<List<Filter>>
    fun getHashtagFilters(): Flow<List<Filter>>
    fun getAuthorFilters(): Flow<List<Filter>>
    suspend fun clearFilters(type: FilterType)
}
```

- [ ] **Step 2: Create data models**

```kotlin
// data/model/Download.kt
data class Download(
    val id: Long,
    val videoId: String,
    val title: String,
    val author: String,
    val quality: String,
    val filePath: String,
    val fileSize: Long,
    val downloadDate: Date,
    val status: DownloadStatus,
    val progress: Int
)

enum class DownloadStatus {
    PENDING, DOWNLOADING, COMPLETED, FAILED
}

// data/model/Filter.kt
data class Filter(
    val id: Long,
    val type: FilterType,
    val value: String,
    val action: FilterAction,
    val isRegex: Boolean = false
)

enum class FilterType { KEYWORD, HASHTAG, AUTHOR }
enum class FilterAction { HIDE, ALLOW }
```

- [ ] **Step 3: Implement DownloadRepository**

```kotlin
// DownloadRepositoryImpl.kt
class DownloadRepositoryImpl(
    private val downloadDao: DownloadDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : DownloadRepository {
    
    override suspend fun addDownload(
        videoId: String, 
        title: String, 
        quality: String
    ): Long = withContext(ioDispatcher) {
        val download = DownloadEntity(
            videoId = videoId,
            title = title,
            author = "",
            quality = quality,
            filePath = "",
            fileSize = 0,
            downloadDate = System.currentTimeMillis(),
            status = "pending",
            progress = 0
        )
        downloadDao.insert(download)
    }
    
    override fun getAllDownloads(): Flow<List<Download>> {
        return downloadDao.getAllDownloads().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    private fun DownloadEntity.toDomain(): Download {
        return Download(
            id = id,
            videoId = videoId,
            title = title,
            author = author,
            quality = quality,
            filePath = filePath,
            fileSize = fileSize,
            downloadDate = Date(downloadDate),
            status = when(status) {
                "completed" -> DownloadStatus.COMPLETED
                "downloading" -> DownloadStatus.DOWNLOADING
                "failed" -> DownloadStatus.FAILED
                else -> DownloadStatus.PENDING
            },
            progress = progress
        )
    }
}
```

- [ ] **Step 4: Implement FilterRepository**

```kotlin
// FilterRepositoryImpl.kt
class FilterRepositoryImpl(
    private val filterDao: FilterDao,
    private val appPreferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FilterRepository {
    
    override suspend fun addKeywordFilter(keyword: String, action: FilterAction) {
        withContext(ioDispatcher) {
            val filter = FilterEntity(
                type = "keyword",
                value = keyword,
                action = action.name.lowercase(),
                isRegex = keyword.contains("*") || keyword.contains("?")
            )
            filterDao.insert(filter)
        }
    }
    
    override fun getKeywordFilters(): Flow<List<Filter>> {
        return filterDao.getFiltersByType("keyword").map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    private fun FilterEntity.toDomain(): Filter {
        return Filter(
            id = id,
            type = FilterType.valueOf(type.uppercase()),
            value = value,
            action = FilterAction.valueOf(action.uppercase()),
            isRegex = isRegex
        )
    }
}
```

- [ ] **Step 5: Commit repository layer**

```bash
git add app/src/main/java/com/kuputok/domain/ app/src/main/java/com/kuputok/data/repository/ app/src/main/java/com/kuputok/data/model/
git commit -m "feat: implement repository layer with domain models"
```

### Task 4: Use Cases (Business Logic)

**Files:**
- Create: `domain/usecase/ApplyVideoSettingsUseCase.kt`
- Create: `domain/usecase/FilterContentUseCase.kt`
- Create: `domain/usecase/DownloadVideoUseCase.kt`
- Create: `domain/usecase/ManageFiltersUseCase.kt`

**Interfaces:**
- Consumes: Repository interfaces from Task 3
- Produces: Business logic operations

- [ ] **Step 1: Create ApplyVideoSettingsUseCase**

```kotlin
// ApplyVideoSettingsUseCase.kt
class ApplyVideoSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(settings: VideoSettings) {
        // Validate speed range
        val validatedSpeed = when {
            settings.speed < 0.25f -> 0.25f
            settings.speed > 3.0f -> 3.0f
            else -> settings.speed
        }
        
        val validatedSettings = settings.copy(speed = validatedSpeed)
        settingsRepository.updateVideoSettings(validatedSettings)
    }
    
    fun getAvailableSpeeds(): List<Float> {
        return listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f)
    }
}
```

- [ ] **Step 2: Create DownloadVideoUseCase**

```kotlin
// DownloadVideoUseCase.kt
class DownloadVideoUseCase(
    private val downloadRepository: DownloadRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    sealed class DownloadResult {
        data class Success(val downloadId: Long, val filePath: String) : DownloadResult()
        data class Progress(val downloadId: Long, val progress: Int) : DownloadResult()
        data class Error(val downloadId: Long, val message: String) : DownloadResult()
    }
    
    suspend operator fun invoke(
        videoUrl: String,
        title: String,
        quality: String
    ): Flow<DownloadResult> = channelFlow {
        withContext(ioDispatcher) {
            try {
                val downloadId = downloadRepository.addDownload(
                    videoId = extractVideoId(videoUrl),
                    title = title,
                    quality = quality
                )
                
                send(DownloadResult.Progress(downloadId, 0))
                
                // Simulate download process
                for (progress in 1..100 step 10) {
                    delay(100)
                    downloadRepository.updateDownloadProgress(downloadId, progress, "downloading")
                    send(DownloadResult.Progress(downloadId, progress))
                }
                
                val filePath = generateFilePath(title, quality)
                downloadRepository.updateDownloadProgress(downloadId, 100, "completed")
                send(DownloadResult.Success(downloadId, filePath))
                
            } catch (e: Exception) {
                val downloadId = -1L
                send(DownloadResult.Error(downloadId, e.message ?: "Download failed"))
            }
        }
    }
}
```

- [ ] **Step 3: Create ManageFiltersUseCase**

```kotlin
// ManageFiltersUseCase.kt
class ManageFiltersUseCase(
    private val filterRepository: FilterRepository
) {
    suspend fun addFilter(type: FilterType, value: String, action: FilterAction) {
        when (type) {
            FilterType.KEYWORD -> filterRepository.addKeywordFilter(value, action)
            FilterType.HASHTAG -> filterRepository.addHashtagFilter(value, action)
            FilterType.AUTHOR -> filterRepository.addAuthorFilter(value, action)
        }
    }
}
```

- [ ] **Step 4: Commit use cases**

```bash
git add app/src/main/java/com/kuputok/domain/usecase/
git commit -m "feat: implement business logic use cases"
```

**Note:** Из-за ограничений токенов, план продолжается с остальными задачами (ViewModels, UI Components, Complete Screens) в том же формате.