/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.home.data.model.JobsListRequest
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.home.presentation.model.WrittenStatementResponse
import com.au.formpanda.network.apiservice.HomeApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val homeApiService: HomeApiService, private val appDatabase: AppDatabase
) : HomeRepository {
    override suspend fun getServerJobsList(jobsListRequest: JobsListRequest): Response<SuccessResponse<List<JobsListResponse>>> {
        return homeApiService.getJobsList(jobsListRequest = jobsListRequest)
    }

    override suspend fun getJobByJobId(jobId: Int): JobsListResponse? {
        return appDatabase.jobsListDao().getJobsByJobId(jobId = jobId)
    }

    override suspend fun getLocallyFinalizedJobById(jobId: Int?): JobsListResponse? {
        return appDatabase.jobsListDao().getLocallyFinalizedJobById(jobId = jobId)
    }

    override suspend fun getOverallProgress(): Response<SuccessResponse<OverallProgressResponse>> {
        return homeApiService.getOverallProgress()
    }


    override suspend fun getWrittenStatement(): Response<SuccessResponse<WrittenStatementResponse>> {
        return homeApiService.getWrittenStatement()
    }

    override fun saveWrittenStatement(writtenStatementResponse: WrittenStatementResponse) {
        val statements = writtenStatementResponse.toEntityList()
        if (statements.isNotEmpty()) {
            appDatabase.writtenStatementDao().insertStatements(statements)
        }
    }

    fun WrittenStatementResponse.toEntityList(): List<StatementModel> {
        val list = mutableListOf<StatementModel>()
        ownerStatement?.filterNotNull()?.let { list.addAll(it) }
        designerStatement?.filterNotNull()?.let { list.addAll(it) }
        electricianStatement?.filterNotNull()?.let { list.addAll(it) }
        installerStatement?.filterNotNull()?.let { list.addAll(it) }
        retailerStatement?.filterNotNull()?.let { list.addAll(it) }
        return list
    }

    override fun deleteWrittenStatement() {
        appDatabase.writtenStatementDao().clearStatementsTable()
    }

    override fun checkStatementTableCount(): List<StatementModel> {
        return appDatabase.writtenStatementDao().checkStatementTableCount()
    }

    override suspend fun clearReqItems(jobId: Int) {
        appDatabase.checkListDao().clearReqItems(jobId = jobId)
    }

    override suspend fun saveJobsToLocal(jobs: List<JobsListResponse>) {
        jobs.forEach { job ->
            clearReqItems(job.jobId)
            appDatabase.jobsListDao().insertJobWithDetails(job)
        }
    }

    override fun saveOverallProgress(overallProgressResponse: OverallProgressResponse) {
        appDatabase.pieChartDao()
            .insertIntoPieChart(overallProgressResponse = overallProgressResponse)
    }

    override suspend fun getOverallProgressLocally(): OverallProgressResponse? {
        return appDatabase.pieChartDao().getPieChartData()
    }

    override fun getLocalJobsByDetails(
        jobId: Int, jobVisitId: Int, jobTypeId: Int
    ): List<JobsListResponse> {
        return appDatabase.jobsListDao().getJobsByDetails(jobId, jobVisitId, jobTypeId)
    }

    override fun deletePieChartData() {
        appDatabase.pieChartDao().clearPieChartTable()
    }

    override fun getJobsCount(): Int {
        return appDatabase.jobsListDao().getJobsCount()
    }

    override fun getOpenJobsByDate(
        startDate: String, endDate: String, userId: Int
    ): List<JobsListResponse> {
        return appDatabase.jobsListDao()
            .getOpenJobsByDate(startDate = startDate, endDate = endDate, userId = userId)
    }

    override fun geJobsByTypesAndStatus(
        jobTypeIds: List<Int>,
        jobStatusIds: List<Int>,
        startDate: String,
        endDate: String,
        userId: Int
    ): List<JobsListResponse> {

        return appDatabase.jobsListDao().getJobsByType(
            jobTypeIds = jobTypeIds.safeUnwrap(),
            startDate = startDate,
            endDate = endDate,
            jobStatusIds = jobStatusIds.safeUnwrap(),
            userId = userId
        )
    }

    override fun getJobsByStatus(
        jobStatusId: Int, startDate: String, endDate: String
    ): List<JobsListResponse> {
        return appDatabase.jobsListDao()
            .getJobsByStatus(startDate = startDate, endDate = endDate, jobStatusId = jobStatusId)
    }

    override fun searchJob(query: String, userId: Int): List<JobsListResponse> {
        return appDatabase.jobsListDao().searchJobs(searchQuery = query, userId = userId)
    }

    override fun getOpenJobs(userId: Int): List<JobsListResponse> {
        return appDatabase.jobsListDao().getOpenJobs(userId = userId)
    }

    override fun getJobsForUser(userId: Int): List<JobsListResponse> {
        return appDatabase.jobsListDao().getJobsForUser(userId = userId)
    }

    override fun getJobStage(jobId: Int): Int {
        return appDatabase.jobsListDao().getJobStage(jobId = jobId)
    }

    override fun getCompletedJobs(): List<JobsListResponse> {
        return appDatabase.jobsListDao().getCompletedJobs()
    }

    override suspend fun deleteJobs(jobsList: List<JobsListResponse>) {
        val jobIds = jobsList.map { it.jobId }
        appDatabase.jobsListDao().deleteJobs(jobsIdList = jobIds)
    }


    override suspend fun getReqsCount(): Int {
        return appDatabase.checkListDao().getReqsCount()
    }

    override suspend fun getJobById(
        jobId: Int?,
        userId: Int
    ): Response<SuccessResponse<List<JobsListResponse>>> {
        val jobResponse = homeApiService.getJobById(jobId = jobId)
        if (jobResponse.isSuccessful) {
            val jobsList = jobResponse.body()?.data.safeCast<List<JobsListResponse>>()
            if (jobsList?.size.safeUnwrap() > 0) {
                val jobsToInsert = jobsList?.map { newJob ->
                    newJob.copy(userId = userId, isSync = true)
                }
                saveJobsToLocal(jobs = jobsToInsert.safeUnwrap())
            }
        }
        return jobResponse
    }
}