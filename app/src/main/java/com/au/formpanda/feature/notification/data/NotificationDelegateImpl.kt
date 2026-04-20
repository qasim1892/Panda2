/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class NotificationDelegateImpl @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val contextProvider: CoroutineContextProvider
) : NotificationDelegate {

    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override val notificationResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("notificationResponseState")

    override fun getNotifications(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        notificationRequestModel: NotificationRequestModel,
        isRefresh: Boolean
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            if (isRefresh) {
                notificationRepository.deleteNotifications()
            }
            val localNotificationsResponse = notificationRepository.getNotificationsLocally()
            if (!localNotificationsResponse.isNullOrEmpty()) {
                notificationResponseState.postValue(FetchState.Success(localNotificationsResponse))
                return@launch
            }
            async(contextProvider.io) {
                notificationRepository.getNotification(
                    notificationRequestModel = notificationRequestModel
                )
            }.awaitForResult().onSuccessResult { response ->
                val notificationsResponse = response.data.safeCast<NotificationResponse>()
                notificationResponseState.postValue(FetchState.Success(response))
                notificationsResponse?.let {
                    notificationRepository.saveNotifications(
                        notificationsResponse = it
                    )
                }
            }.onFailureResult { errorResponse ->
                notificationResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

}