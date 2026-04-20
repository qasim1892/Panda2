/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import com.au.formpanda.network.apiservice.NotificationApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(private val notificationApiService: NotificationApiService,private val database: AppDatabase) :
    NotificationRepository {
    override suspend fun getNotification(notificationRequestModel: NotificationRequestModel): Response<SuccessResponse<NotificationResponse>> {
        return notificationApiService.getNotification(notificationRequestModel = notificationRequestModel)
    }
    override suspend fun getNotificationsLocally(): List<NotificationResponse> {
        return database.notificationDao().getAllNotificationResponses()
    }


    override  fun saveNotifications(notificationsResponse: NotificationResponse) {
        database.notificationDao().insertNotificationResponse(notificationResponse = notificationsResponse)
    }

    override  fun deleteNotifications() {
        database.notificationDao().deleteNotifications()
    }

}