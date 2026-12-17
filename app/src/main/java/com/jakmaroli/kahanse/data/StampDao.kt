package com.jakmaroli.kahanse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StampDao {

    @Insert
    suspend fun insert(stamp: StampEntity): Long

    @Query("SELECT * FROM stamps ORDER BY givenAt DESC")
    fun observeAll(): Flow<List<StampEntity>>

    /** The distinct brand codes the user has logged a disclosure for; feeds stampedBrands. */
    @Query("SELECT DISTINCT brand FROM stamps WHERE brand IS NOT NULL")
    fun observeStampedBrands(): Flow<List<String>>

    @Query("DELETE FROM stamps")
    suspend fun clear()
}
