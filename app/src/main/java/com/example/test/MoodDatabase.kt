package com.example.test

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// UPDATED: Removed autoMigrations as schema '1.json' is missing.
// We will rely on fallbackToDestructiveMigration() for schema changes.
@Database(
    entities = [MoodEntry::class],
    version = 2, // Keep version 2 as MoodEntry now has the 'note' field
    exportSchema = true
)
abstract class MoodDatabase : RoomDatabase() {

    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: MoodDatabase? = null

        fun getDatabase(context: Context): MoodDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MoodDatabase::class.java,
                    "mood_database"
                )
                // This will prevent crashes from schema changes by recreating the database.
                // It's crucial now that autoMigrations is removed.
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
