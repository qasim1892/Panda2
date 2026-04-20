/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.data

import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface NotificationRepository {
    suspend fun getNotification(
        notificationRequestModel: NotificationRequestModel
    ): Response<SuccessResponse<NotificationResponse>>

    suspend fun getNotificationsLocally(): List<NotificationResponse>?
     fun saveNotifications(notificationsResponse: NotificationResponse)
     fun deleteNotifications()
}