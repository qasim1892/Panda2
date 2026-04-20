/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.home.data.model.JobsListRequest
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.presentation.model.WrittenStatementResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface HomeApiService {
    @POST("Job/GetJobs")
    suspend fun getJobsList(
        @Body jobsListRequest: JobsListRequest
    ): Response<SuccessResponse<List<JobsListResponse>>>
    @POST("api/job/overallprogress")
    suspend fun getOverallProgress(): Response<SuccessResponse<OverallProgressResponse>>

    @GET("job/{id}/notification")
    suspend fun getJobById(@Path("id") jobId: Int?): Response<SuccessResponse<List<JobsListResponse>>>

    @GET("api/job/written-statement/type/0/get")
    suspend fun getWrittenStatement(): Response<SuccessResponse<WrittenStatementResponse>>
}