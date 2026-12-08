package com.example.evenementsmshgh.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Transaction

@Dao
interface EventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: Event)

    @Query("SELECT * FROM events")
    fun getAll(): Flow<List<Event>>

    @Query("DELETE FROM events")
    suspend fun deleteAll()

    @Query("DELETE FROM events WHERE cacheKey = :cacheKey")
    suspend fun deleteByCacheKey(cacheKey: String)

    @Transaction
    suspend fun replaceEvents(cacheKey: String, events: List<Event>) {
        deleteByCacheKey(cacheKey)

        for (event in events) {
            insert(event.copy(cacheKey = cacheKey, localId = 0))
        }
    }
}