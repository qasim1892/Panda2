/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface UpdateVisitDelegate {
    val updateVisitResponseState: SingleLiveEvent<FetchState>
    fun updateVisitStatus(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        visitStatusRequest: VisitStatusRequest
    )
    // to update job status in room db offline
    fun updateJobVisitStatusOffline(
        viewModelScope: CoroutineScope,
        jobId: Int,
        visitStatus: String,
        visitStatusId: Int
    )

    fun updateIsFinalizedStatus(
        viewModelScope: CoroutineScope,
        jobId: Int,
        isSync: Boolean
    )
}