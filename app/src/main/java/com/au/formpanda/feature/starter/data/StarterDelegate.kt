package com.au.formpanda.feature.starter.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.starter.data.model.AppConfigRequest
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.service.SyncCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface StarterDelegate {
    fun uploadRequiredImage(
        identifier: ArrayList<GetIdentifierResponse>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    )

    val appConfigResponseState: SingleLiveEvent<FetchState>

    fun getAppConfig(
        sKey: String, viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
    )

}