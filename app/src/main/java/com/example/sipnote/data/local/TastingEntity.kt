package com.example.sipnote.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasting_entries")
data class TastingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val beverageName: String,
    val type: String,
    val origin: String,
    val tastingNotes: String,
    val rating: Int,
    val timestamp: Long = System.currentTimeMillis()
)