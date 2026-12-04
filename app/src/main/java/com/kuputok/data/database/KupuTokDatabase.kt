package com.kuputok.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kuputok.data.database.daos.DownloadDao
import com.kuputok.data.database.daos.LibraryDao
import com.kuputok.data.database.entities.CollectionEntity
import com.kuputok.data.database.entities.DownloadEntity
import com.kuputok.data.database.entities.SavedVideoEntity
import com.kuputok.data.database.entities.WatchHistoryEntity

@Database(
    entities = [
        DownloadEntity::class,
        SavedVideoEntity::class,
        CollectionEntity::class,
        WatchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class KupuTokDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun libraryDao(): LibraryDao

    companion object {
        @Volatile
        private var INSTANCE: KupuTokDatabase? = null

        fun getDatabase(context: Context): KupuTokDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KupuTokDatabase::class.java,
                    "kuputok_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
