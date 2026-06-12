package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        VisaApplication::class,
        StatusHistory::class,
        DocumentMetadata::class,
        Agency::class,
        EmbassyGuide::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun visaApplicationDao(): VisaApplicationDao
    abstract fun statusHistoryDao(): StatusHistoryDao
    abstract fun documentMetadataDao(): DocumentMetadataDao
    abstract fun agencyDao(): AgencyDao
    abstract fun embassyGuideDao(): EmbassyGuideDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bd_visa_tracker_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
