package com.example.test

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {

    @Query("SELECT * FROM mood_history ORDER BY id DESC")
    fun getAllEntries(): Flow<List<MoodEntry>>

    // NEW: Get a single entry by its ID (Tier 3)
    @Query("SELECT * FROM mood_history WHERE id = :id")
    fun getEntryById(id: Int): Flow<MoodEntry?>

    // NEW: Get all entries from a specific start date (Tier 4)
    @Query("SELECT * FROM mood_history WHERE timestamp >= :startDate")
    fun getEntriesSince(startDate: String): Flow<List<MoodEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(moodEntry: MoodEntry)

    // NEW: Update an existing entry (Tier 3)
    @Update
    suspend fun update(moodEntry: MoodEntry)

    @Delete
    suspend fun delete(moodEntry: MoodEntry)
}
