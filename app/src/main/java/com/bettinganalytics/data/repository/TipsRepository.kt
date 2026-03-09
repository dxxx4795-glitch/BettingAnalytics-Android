package com.bettinganalytics.data.repository

import com.bettinganalytics.data.api.BettingApiService
import com.bettinganalytics.data.db.BettingDatabase
import com.bettinganalytics.data.models.PerformanceStats
import com.bettinganalytics.data.models.TipEntity
import com.bettinganalytics.data.models.TipUIModel
import com.bettinganalytics.data.models.toEntity
import com.bettinganalytics.data.models.toUIModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TipsRepository(
    private val apiService: BettingApiService,
    private val database: BettingDatabase
) {

    suspend fun getTodaysTips(): Result<List<TipUIModel>> = try {
        val response = apiService.getTodaysTips()
        val tips = response.result.data.json

        // Cache to local database
        database.tipDao().insertTips(tips.map { it.toEntity() })

        Result.success(tips.map { it.toUIModel() })
    } catch (e: Exception) {
        // Fallback to local cache
        try {
            val cachedTips = database.tipDao().getTodaysTips()
            Result.success(cachedTips.map { it.toUIModel() })
        } catch (cacheError: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHighConfidenceTips(): Result<List<TipUIModel>> = try {
        val response = apiService.getHighConfidenceTips()
        val tips = response.result.data.json

        // Cache to local database
        database.tipDao().insertTips(tips.map { it.toEntity() })

        Result.success(tips.map { it.toUIModel() })
    } catch (e: Exception) {
        // Fallback to local cache
        try {
            val cachedTips = database.tipDao().getHighConfidenceTips()
            Result.success(cachedTips.map { it.toUIModel() })
        } catch (cacheError: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPreviousTips(): Result<List<TipUIModel>> = try {
        val response = apiService.getPreviousTips()
        val tips = response.result.data.json

        // Cache to local database
        database.tipDao().insertTips(tips.map { it.toEntity() })

        Result.success(tips.map { it.toUIModel() })
    } catch (e: Exception) {
        // Fallback to local cache
        try {
            val cachedTips = database.tipDao().getPreviousTips()
            Result.success(cachedTips.map { it.toUIModel() })
        } catch (cacheError: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPerformanceStats(): Result<PerformanceStats> = try {
        val response = apiService.getPerformanceStats()
        Result.success(response.result.data.json)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getTipsByType(tipType: String): Result<List<TipUIModel>> = try {
        val cachedTips = database.tipDao().getTipsByType(tipType)
        Result.success(cachedTips.map { it.toUIModel() })
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getTipsByStatus(status: String): Result<List<TipUIModel>> = try {
        val cachedTips = database.tipDao().getTipsByStatus(status)
        Result.success(cachedTips.map { it.toUIModel() })
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateTipStatus(tipId: Int, newStatus: String): Result<Unit> = try {
        val tipEntity = database.tipDao().getTipsByStatus("pending").firstOrNull { it.id == tipId }
        if (tipEntity != null) {
            database.tipDao().updateTip(tipEntity.copy(status = newStatus))
            Result.success(Unit)
        } else {
            Result.failure(Exception("Tip not found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearOldData(daysOld: Int = 30) {
        val timestamp = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
        database.tipDao().deleteOldTips(timestamp)
    }
}
