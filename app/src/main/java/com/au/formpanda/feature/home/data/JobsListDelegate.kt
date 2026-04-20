/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.home.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.home.data.model.JobsListRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface JobsListDelegate {
    val serverJobsResponseState: SingleLiveEvent<FetchState>
    val localJobsByDateResponseState: SingleLiveEvent<FetchState>
    val openJobsResponseState: SingleLiveEvent<FetchState>
    val completedJobsResponseState: SingleLiveEvent<FetchState>
    val jobByIdResponseState: SingleLiveEvent<FetchState>
    val jobTypeResponseState: SingleLiveEvent<FetchState>
    val searchJobsResponseState: SingleLiveEvent<FetchState>
    val jobStageResponseState: SingleLiveEvent<FetchState>

    fun getServerJobsList(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        userId:Int,
        jobsListRequest: JobsListRequest,
    )
    fun getJobByJobId(viewModelScope: CoroutineScope,jobId: Int)

    fun getOpenJobs(viewModelScope: CoroutineScope, userId :Int)

    fun getJobStage(viewModelScope: CoroutineScope,jobId: Int)

    fun getCompletedJobs(viewModelScope: CoroutineScope)


    fun getOpenJobsByDate( viewModelScope: CoroutineScope, startDate: String, endDate: String, userId: Int)

    fun getJobsByTypesAndStatus(
        viewModelScope: CoroutineScope,
        startDate: String,
        endDate: String,
        jobTypeIds: List<Int>,
        jobStatusIds: List<Int>,
        userId: Int
    )

    fun searchJobs(viewModelScope: CoroutineScope, query: String, userId: Int)

}