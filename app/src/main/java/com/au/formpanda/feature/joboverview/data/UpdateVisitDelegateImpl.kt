/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class UpdateVisitDelegateImpl @Inject constructor(
    private val jobDetailRepository: JobDetailRepository,
    private val contextProvider: CoroutineContextProvider
) : UpdateVisitDelegate {
    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override val updateVisitResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("updateVisitResponseState")

    override fun updateVisitStatus(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        visitStatusRequest: VisitStatusRequest
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                jobDetailRepository.updateVisitStatus(
                    visitStatusRequest = visitStatusRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                updateVisitResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                updateVisitResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    // to update job status in room db offline
    override fun updateJobVisitStatusOffline(
        viewModelScope: CoroutineScope,
        jobId: Int,
        visitStatus: String,
        visitStatusId: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            jobDetailRepository.updateJobVisitStatusOffline(
                jobId = jobId,
                visitStatus = visitStatus,
                visitStatusId = visitStatusId
            )
        }
    }

    override fun updateIsFinalizedStatus(
        viewModelScope: CoroutineScope,
        jobId: Int,
        isSync: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            jobDetailRepository.updateIsFinalizedStatus(
                jobId = jobId,
                isSync = isSync
            )
        }
    }

}