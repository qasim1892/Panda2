/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.joboverview.data.model.NmiRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface JobDetailsApiService {
    @PUT("api/job/{jobId}/visit/{visitId}/status/{visitStatusId}/update/{performedById}")
    suspend fun updateVisitStatus(
        @Path("jobId") jobId: Int, @Path("visitId") visitId: Int,
        @Path("visitStatusId") visitStatusId: Int,
        @Path("performedById") performedById: Int,
    ): Response<SuccessResponse<Any>>

    @POST("job/{jobId}/installationdetails/nmi/save")
    suspend fun updateNmi(
        @Path("jobId") jobId: Int,
        @Body nmiRequest: NmiRequest,
    ): Response<SuccessResponse<Any>>
}