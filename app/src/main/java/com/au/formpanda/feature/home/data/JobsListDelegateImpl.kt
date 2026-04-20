/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.home.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.home.data.model.JobsListRequest
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

class JobsListDelegateImpl @Inject constructor(
    private val homeRepository: HomeRepository,
    private val contextProvider: CoroutineContextProvider,
) : JobsListDelegate {

    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override fun getServerJobsList(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        userId: Int,
        jobsListRequest: JobsListRequest,
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                homeRepository.getServerJobsList(
                    jobsListRequest = jobsListRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                val onlineJobs = response.data.safeCast<List<JobsListResponse>>()
                if (onlineJobs != null) {
                    viewModelScope.launch(contextProvider.io) {
                        insertOrUpdateJobs(jobs = onlineJobs, userId = userId)
                        val updatedJobs = homeRepository.getJobsForUser(userId)
                        delay(1000)
                        serverJobsResponseState.postValue(FetchState.Success(updatedJobs))
                    }

                }
            }.onFailureResult { errorResponse ->
                serverJobsResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    private suspend fun insertOrUpdateJobs(jobs: List<JobsListResponse>, userId: Int) {
        val localJobs = homeRepository.getJobsForUser(userId)
        val apiJobIds = jobs.map { it.jobId }.toSet()
        val jobsToDelete = localJobs.filter { it.jobId !in apiJobIds && it.isSync }
        if (jobsToDelete.isNotEmpty()) {
            homeRepository.deleteJobs(jobsList = jobsToDelete)
        }
        val jobsToInsert = jobs.map { newJob ->
            val existingJob = homeRepository.getLocallyFinalizedJobById(newJob.jobId.safeUnwrap())
            if (existingJob != null) {
                newJob.copy(
                    isSync = existingJob.isSync,
                    userId = userId,
                    visitStatus = existingJob.visitStatus,
                    jobVisitId = existingJob.jobVisitId,
                    visitStatusId = existingJob.visitStatusId,
                )
            } else {
                newJob.copy(isSync = true, userId = userId)
            }
        }

        homeRepository.saveJobsToLocal(jobsToInsert)
    }

    override fun getJobByJobId(
        viewModelScope: CoroutineScope, jobId: Int
    ) {
        viewModelScope.launch(contextProvider.io) {
            val jobDetails = homeRepository.getJobByJobId(jobId = jobId)
            if (jobDetails != null) {
                jobByIdResponseState.postValue(FetchState.Success(jobDetails))
            }
        }
    }

    override fun getOpenJobsByDate(
        viewModelScope: CoroutineScope, startDate: String, endDate: String, userId: Int
    ) {
        viewModelScope.launch(contextProvider.io) {
            val jobsByDate = homeRepository.getOpenJobsByDate(
                startDate = startDate, endDate = endDate, userId = userId
            )
            localJobsByDateResponseState.postValue(FetchState.Success(jobsByDate))
        }
    }

    override fun getOpenJobs(viewModelScope: CoroutineScope, userId: Int) {
        viewModelScope.launch(contextProvider.io) {
            val openJobs = homeRepository.getOpenJobs(userId = userId)
            openJobsResponseState.postValue(FetchState.Success(openJobs))
        }
    }

    override fun getJobStage(viewModelScope: CoroutineScope, jobId: Int) {
        viewModelScope.launch(contextProvider.io) {
            val jobStage = homeRepository.getJobStage(jobId = jobId)
            jobStageResponseState.postValue(FetchState.Success(jobStage))
        }
    }

    override fun getCompletedJobs(viewModelScope: CoroutineScope) {
        viewModelScope.launch(contextProvider.io) {
            val completedJobs = homeRepository.getCompletedJobs()
            completedJobsResponseState.postValue(FetchState.Success(completedJobs))
        }
    }

    override fun getJobsByTypesAndStatus(
        viewModelScope: CoroutineScope,
        startDate: String,
        endDate: String,
        jobTypeIds: List<Int>,
        jobStatusIds: List<Int>,
        userId: Int
    ) {
        viewModelScope.launch(contextProvider.io) {
            val jobByTypes = homeRepository.geJobsByTypesAndStatus(
                jobTypeIds = jobTypeIds,
                jobStatusIds = jobStatusIds,
                startDate = startDate,
                endDate = endDate,
                userId = userId
            )
            jobTypeResponseState.postValue(FetchState.Success(jobByTypes))

        }
    }

    override fun searchJobs(viewModelScope: CoroutineScope, query: String, userId: Int) {
        viewModelScope.launch(contextProvider.io) {
            val jobByTypes = homeRepository.searchJob(
                query = query, userId = userId
            )
            searchJobsResponseState.postValue(FetchState.Success(jobByTypes))
        }
    }


    override val serverJobsResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("serverJobsResponseState")

    override val openJobsResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("openJobsResponseState")

    override val completedJobsResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("completedJobsResponseState")

    override val localJobsByDateResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("localJobsByDateResponseState")

    override val jobTypeResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("jobTypeResponseState")

    override val searchJobsResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("searchJobsResponseState")

    override val jobStageResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("jobStageResponseState")

    override val jobByIdResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("jobByIdResponseState")
}
