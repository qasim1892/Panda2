/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.data

import com.au.formpanda.feature.home.data.model.JobsListRequest
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.home.presentation.model.WrittenStatementResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface HomeRepository {
    suspend fun getServerJobsList(jobsListRequest: JobsListRequest): Response<SuccessResponse<List<JobsListResponse>>>

    suspend fun getJobByJobId(jobId: Int): JobsListResponse?

    suspend fun getLocallyFinalizedJobById(jobId: Int?): JobsListResponse?

    suspend fun getOverallProgress(): Response<SuccessResponse<OverallProgressResponse>>

    suspend fun getWrittenStatement(): Response<SuccessResponse<WrittenStatementResponse>>

    fun saveWrittenStatement(writtenStatementResponse: WrittenStatementResponse)

    fun deleteWrittenStatement()

    fun checkStatementTableCount(): List<StatementModel>

    suspend fun saveJobsToLocal(jobs: List<JobsListResponse>)

    fun saveOverallProgress(overallProgressResponse: OverallProgressResponse)

    suspend fun getOverallProgressLocally(): OverallProgressResponse?

    fun getLocalJobsByDetails(jobId: Int, jobVisitId: Int, jobTypeId: Int): List<JobsListResponse>

    fun deletePieChartData()

    fun getJobsCount(): Int

    fun getOpenJobsByDate(startDate: String, endDate: String, userId: Int): List<JobsListResponse>

    fun geJobsByTypesAndStatus(
        jobTypeIds: List<Int>,
        jobStatusIds: List<Int>,
        startDate: String,
        endDate: String,
        userId: Int
    ): List<JobsListResponse>

    fun getJobsByStatus(
        jobStatusId: Int, startDate: String, endDate: String
    ): List<JobsListResponse>

    fun searchJob(query: String, userId: Int): List<JobsListResponse>

    fun getOpenJobs(userId: Int): List<JobsListResponse>

    fun getJobsForUser(userId: Int): List<JobsListResponse>

    fun getJobStage(jobId: Int): Int

    fun getCompletedJobs(): List<JobsListResponse>

    suspend fun deleteJobs(jobsList: List<JobsListResponse>)

    suspend fun getReqsCount(): Int

    suspend fun getJobById(
        jobId: Int?, userId: Int
    ): Response<SuccessResponse<List<JobsListResponse>>>

    suspend fun clearReqItems(jobId: Int)

}