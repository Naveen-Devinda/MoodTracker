package com.example.test

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// UPDATED: MoodEntry now includes a 'note' field (Tier 3)
@Entity(tableName = "mood_history")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mood: String,
    val timestamp: String = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date()),
    val note: String = "" // New field for the journal note
)
