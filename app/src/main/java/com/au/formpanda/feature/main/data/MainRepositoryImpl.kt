package com.au.formpanda.feature.main.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.main.data.model.FcmTokenRequest
import com.au.formpanda.network.apiservice.MainApiService
import com.au.formpanda.network.response.SuccessResponse
import kotlinx.coroutines.Job
import retrofit2.Response
import javax.inject.Inject

class MainRepositoryImpl @Inject constructor(
    private val appDatabase: AppDatabase,
    private val mainApiService: MainApiService
) : MainRepository {
    val apiCallJobs = mutableListOf<Job>()

    override fun cancelAllServiceJobs() {
        apiCallJobs .forEach { it.cancel() }
    }

    override suspend fun clearLocalDbTables() {
        appDatabase.apply {
            loginUserDAO().clearLoginUserDetailsTable()
            checkListDao().clearReqsTable()
            jobsListDao().clearJobsTable()
            writtenStatementDao().clearStatementsTable()
            profileDao().clearLocalProfileTable()
            pieChartDao().clearPieChartTable()
            referenceDao().deleteReferencesTable()
            notificationDao().deleteNotifications()
            termsConditionsDao().clearLocalTermsConditions()
            linkedDevicesDao().clearLocalDevicesTable()
        }

    }

    override suspend fun fcmTokenRequest(fcmTokenRequest: FcmTokenRequest): Response<SuccessResponse<Any>> {
        return mainApiService.fcmTokenRequest(fcmTokenRequest = fcmTokenRequest)
    }
}