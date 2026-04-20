/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.data

import com.au.formpanda.feature.joboverview.data.model.NmiRequest
import com.au.formpanda.feature.joboverview.data.model.PhotoCountResult
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface JobDetailRepository {
    suspend fun updateVisitStatus(visitStatusRequest: VisitStatusRequest): Response<SuccessResponse<Any>>
    fun updateJobVisitStatusOffline(jobId: Int, visitStatus: String, visitStatusId: Int)
    fun updateIsFinalizedStatus(jobId: Int, isSync: Boolean)
    suspend fun updateNmi(jobId: Int, nmiRequest: NmiRequest): Response<SuccessResponse<Any>>
    fun updateNmiLocally(jobId: Int, nmi: String)
    fun getReqItemsCount(jobId: Int): List<PhotoCountResult>
}