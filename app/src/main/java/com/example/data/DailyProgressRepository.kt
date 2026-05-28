package com.example.data

import kotlinx.coroutines.flow.Flow

class DailyProgressRepository(private val dailyProgressDao: DailyProgressDao) {
    val allProgress: Flow<List<DailyProgress>> = dailyProgressDao.getAllProgress()

    fun getProgressByDate(date: String): Flow<DailyProgress?> {
        return dailyProgressDao.getProgressByDate(date)
    }

    suspend fun insertProgress(progress: DailyProgress) {
        dailyProgressDao.insertProgress(progress)
    }

    suspend fun deleteProgressByDate(date: String) {
        dailyProgressDao.deleteProgressByDate(date)
    }
}
