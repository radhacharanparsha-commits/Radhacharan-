package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyProgressDao {
    @Query("SELECT * FROM daily_progress WHERE date = :date LIMIT 1")
    fun getProgressByDate(date: String): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress ORDER BY date DESC")
    fun getAllProgress(): Flow<List<DailyProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: DailyProgress)

    @Query("DELETE FROM daily_progress WHERE date = :date")
    suspend fun deleteProgressByDate(date: String)
}
