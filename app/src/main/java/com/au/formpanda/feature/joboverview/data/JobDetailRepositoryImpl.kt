/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.joboverview.data.model.NmiRequest
import com.au.formpanda.feature.joboverview.data.model.PhotoCountResult
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import com.au.formpanda.network.apiservice.JobDetailsApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class JobDetailRepositoryImpl @Inject constructor(
    private val jobDetailsApiService: JobDetailsApiService, private val appDatabase: AppDatabase

) : JobDetailRepository {

    override suspend fun updateVisitStatus(
        visitStatusRequest: VisitStatusRequest
    ): Response<SuccessResponse<Any>> {
        return jobDetailsApiService.updateVisitStatus(
            jobId = visitStatusRequest.jobId,
            visitId = visitStatusRequest.visitId,
            visitStatusId = visitStatusRequest.visitStatusId,
            performedById = visitStatusRequest.performedBy
        )
    }

    // to update job status in room db offline
    override fun updateJobVisitStatusOffline(jobId: Int, visitStatus: String, visitStatusId: Int) {
        appDatabase.jobsListDao().updateJobVisitStatus(
            jobId = jobId, visitStatus = visitStatus, visitStatusId = visitStatusId
        )
    }

    override fun updateIsFinalizedStatus(jobId: Int, isSync: Boolean) {
        appDatabase.jobsListDao().updateJobVisitStatusToDataInQueue(jobId = jobId, isSync = isSync)
    }

    override suspend fun updateNmi(
        jobId: Int, nmiRequest: NmiRequest
    ): Response<SuccessResponse<Any>> {
        return jobDetailsApiService.updateNmi(jobId = jobId, nmiRequest = nmiRequest)
    }

    override fun updateNmiLocally(jobId: Int, nmi: String) {
        appDatabase.jobsListDao().updateJobNmi(jobId = jobId, nmi = nmi)
    }

    override fun getReqItemsCount(jobId: Int): List<PhotoCountResult> {
        return appDatabase.checkListDao().getItemsCount(jobId = jobId)
    }
}