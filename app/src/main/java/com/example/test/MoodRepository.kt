package com.example.test

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MoodRepository(private val moodDao: MoodDao) {

    val allMoods: Flow<List<MoodEntry>> = moodDao.getAllEntries()

    // NEW: Get a single entry by its ID (Tier 3)
    fun getEntryById(id: Int): Flow<MoodEntry?> {
        return moodDao.getEntryById(id)
    }
    
    // NEW: Get entries from the last 7 days (Tier 4)
    fun getEntriesForLast7Days(): Flow<List<MoodEntry>> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startDate = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(calendar.time)
        return moodDao.getEntriesSince(startDate)
    }

    suspend fun insert(moodEntry: MoodEntry) {
        moodDao.insert(moodEntry)
    }

    // NEW: Update an existing entry (Tier 3)
    suspend fun update(moodEntry: MoodEntry) {
        moodDao.update(moodEntry)
    }

    suspend fun delete(moodEntry: MoodEntry) {
        moodDao.delete(moodEntry)
    }
}
