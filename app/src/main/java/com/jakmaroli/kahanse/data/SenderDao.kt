package com.jakmaroli.kahanse.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SenderDao {

    @Upsert
    suspend fun upsertAll(senders: List<SenderEntity>)

    @Query("SELECT * FROM senders ORDER BY lastSeen DESC")
    fun observeAll(): Flow<List<SenderEntity>>

    @Query("SELECT COUNT(*) FROM senders WHERE brand IS NOT NULL")
    fun observeCompanyCount(): Flow<Int>

    @Query("DELETE FROM senders")
    suspend fun clear()
}
