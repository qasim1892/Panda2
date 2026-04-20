package com.au.formpanda.feature.main.data

import com.au.formpanda.feature.main.data.model.FcmTokenRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface MainRepository {
    suspend fun clearLocalDbTables()
    fun cancelAllServiceJobs()
    suspend fun fcmTokenRequest(fcmTokenRequest: FcmTokenRequest): Response<SuccessResponse<Any>>
}