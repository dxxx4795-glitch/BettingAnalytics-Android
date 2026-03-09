package com.bettinganalytics.data.api

import com.bettinganalytics.data.models.PerformanceStats
import com.bettinganalytics.data.models.TipResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BettingApiService {

    @GET("/api/trpc/analytics.getTodaysTips")
    suspend fun getTodaysTips(): ApiResponse<List<TipResponse>>

    @GET("/api/trpc/analytics.getHighConfidenceTips")
    suspend fun getHighConfidenceTips(): ApiResponse<List<TipResponse>>

    @GET("/api/trpc/analytics.getPreviousTips")
    suspend fun getPreviousTips(
        @Query("input") input: String? = null
    ): ApiResponse<List<TipResponse>>

    @GET("/api/trpc/analytics.getPerformanceStats")
    suspend fun getPerformanceStats(): ApiResponse<PerformanceStats>
}

data class ApiResponse<T>(
    val result: ApiResult<T>
)

data class ApiResult<T>(
    val data: ApiData<T>
)

data class ApiData<T>(
    val json: T
)
