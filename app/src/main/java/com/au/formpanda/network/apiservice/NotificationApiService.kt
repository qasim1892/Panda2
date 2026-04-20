/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST


fun interface NotificationApiService {
    @POST("notification/news/get")
    suspend fun getNotification(
        @Body notificationRequestModel: NotificationRequestModel
    ): Response<SuccessResponse<NotificationResponse>>
}
