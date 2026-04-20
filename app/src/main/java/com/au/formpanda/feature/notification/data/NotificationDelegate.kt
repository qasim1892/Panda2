/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.model.News
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface NotificationDelegate {
    val notificationResponseState: SingleLiveEvent<FetchState>
    fun getNotifications(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        notificationRequestModel: NotificationRequestModel,
        isRefresh:Boolean
    )

}