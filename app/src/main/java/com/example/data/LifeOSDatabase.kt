package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DocumentEntity::class,
        InsightEntity::class,
        LearningTaskEntity::class,
        CoachingMessageEntity::class,
        DailyCheckInEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class LifeOSDatabase : RoomDatabase() {

    abstract fun lifeOSDao(): LifeOSDao

    companion object {
        @Volatile
        private var INSTANCE: LifeOSDatabase? = null

        fun getDatabase(context: Context): LifeOSDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LifeOSDatabase::class.java,
                    "life_os_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
