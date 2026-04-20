/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.starter.data

import com.au.formpanda.feature.starter.data.model.UploadRequestedPhotosModel
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.feature.starter.data.model.AppConfigRequest
import com.au.formpanda.feature.starter.presentation.model.AppConfigResponse
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface StarterRepository {
    suspend fun getLoginUserDetails(): Response<SuccessResponse<LoginUserDetailsResponse>>
    suspend fun getLocalLoginUser(email: String): LoginUserDetailsResponse?
    suspend fun deleteLocalLoginUser()
    suspend fun saveUser(userData: LoginUserDetailsResponse)
    suspend fun getAppConfig(appConfigRequest: AppConfigRequest): Response<SuccessResponse<List<AppConfigResponse>>>
    suspend fun getIdentifier(
    ): Response<SuccessResponse<List<GetIdentifierResponse>>>
    suspend fun uploadRequiredImages(
        uploadRequestedPhotosModel: UploadRequestedPhotosModel,jobId: Int
    ): Response<SuccessResponse<Any>>

}