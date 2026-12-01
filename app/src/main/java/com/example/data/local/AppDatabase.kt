package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgencyStateEntity::class,
        TalentEntity::class,
        ScheduleTaskEntity::class,
        ChatMessageEntity::class,
        BrandCollabEntity::class,
        CrewMemberEntity::class,
        AchievementEntity::class,
        CollectionItemEntity::class,
        NotificationLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun agencyDao(): AgencyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vstar_agency_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
