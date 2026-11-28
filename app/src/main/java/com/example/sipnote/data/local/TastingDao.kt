package com.example.sipnote.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TastingDao {
    @Insert
    suspend fun insert(entry: TastingEntity)

    @Update
    suspend fun update(entry: TastingEntity)

    @Delete
    suspend fun delete(entry: TastingEntity)

    @Query("SELECT * FROM tasting_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<TastingEntity>>
}