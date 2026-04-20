/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.main.data.model.FcmTokenRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

fun interface MainApiService {
    @POST("api/jobs/notification/photo-count")
    suspend fun fcmTokenRequest(
        @Body fcmTokenRequest: FcmTokenRequest
    ): Response<SuccessResponse<Any>>

}