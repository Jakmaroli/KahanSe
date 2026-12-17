package com.jakmaroli.kahanse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StampDao {

    @Insert
    suspend fun insert(stamp: StampEntity): Long

    @Insert
    suspend fun insertAll(stamps: List<StampEntity>)

    @Query("SELECT * FROM stamps ORDER BY givenAt DESC")
    fun observeAll(): Flow<List<StampEntity>>

    /** The distinct brand codes the user has logged a disclosure for; feeds stampedBrands. */
    @Query("SELECT DISTINCT brand FROM stamps WHERE brand IS NOT NULL")
    fun observeStampedBrands(): Flow<List<String>>

    @Query("DELETE FROM stamps")
    suspend fun clear()

    /** Remove only seeded demo rows, leaving the user's real tile/app logs. */
    @Query("DELETE FROM stamps WHERE source = 'demo'")
    suspend fun clearDemo()

    @Query("SELECT COUNT(*) FROM stamps WHERE source = 'demo'")
    suspend fun demoCount(): Int
}
