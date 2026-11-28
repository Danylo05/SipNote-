package com.example.sipnote.data.repository

import com.example.sipnote.data.local.TastingDao
import com.example.sipnote.data.local.TastingEntity
import kotlinx.coroutines.flow.Flow

class TastingRepository(private val tastingDao: TastingDao) {
    val allEntries: Flow<List<TastingEntity>> = tastingDao.getAllEntries()

    suspend fun insert(entry: TastingEntity) = tastingDao.insert(entry)
    suspend fun update(entry: TastingEntity) = tastingDao.update(entry)
    suspend fun delete(entry: TastingEntity) = tastingDao.delete(entry)
}