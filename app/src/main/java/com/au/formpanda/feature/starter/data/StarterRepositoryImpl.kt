/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.starter.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.starter.data.model.AppConfigRequest
import com.au.formpanda.feature.starter.data.model.UploadRequestedPhotosModel
import com.au.formpanda.feature.starter.presentation.model.AppConfigResponse
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse
import com.au.formpanda.network.apiservice.ChecklistApiService
import com.au.formpanda.network.apiservice.StarterApiService
import com.au.formpanda.network.response.SuccessResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import javax.inject.Inject

class StarterRepositoryImpl @Inject constructor(
    private val starterApiService: StarterApiService, private val appDatabase: AppDatabase,private val checklistApiService: ChecklistApiService
) : StarterRepository {

    override suspend fun getLoginUserDetails(): Response<SuccessResponse<LoginUserDetailsResponse>> {
        return starterApiService.getLoginUser()
    }

    override suspend fun saveUser(userData: LoginUserDetailsResponse) {
        return appDatabase.loginUserDAO().saveUser(loginUserData = userData)
    }

    override suspend fun getLocalLoginUser(email: String): LoginUserDetailsResponse? {
        return appDatabase.loginUserDAO().getUserByEmail(email = email)
    }

    override suspend fun deleteLocalLoginUser() {
        withContext(Dispatchers.IO) {
            appDatabase.loginUserDAO().clearLoginUserDetailsTable()
        }
    }

    override suspend fun getAppConfig(appConfigRequest: AppConfigRequest): Response<SuccessResponse<List<AppConfigResponse>>> {
        return starterApiService.getAppConfig(appConfigRequest = appConfigRequest)
    }

    override suspend fun getIdentifier(): Response<SuccessResponse<List<GetIdentifierResponse>>> {
        return checklistApiService.getIdentifier()
    }

    override suspend fun uploadRequiredImages(
        uploadRequestedPhotosModel: UploadRequestedPhotosModel, jobId: Int
    ): Response<SuccessResponse<Any>> {
        return checklistApiService.uploadRequestedPhoto(
            uploadRequestedPhotosModel = uploadRequestedPhotosModel, jobId = jobId
        )
    }

}

