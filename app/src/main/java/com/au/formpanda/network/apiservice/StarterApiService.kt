/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.starter.data.model.UploadRequestedPhotosModel
import com.au.formpanda.feature.starter.data.model.AppConfigRequest
import com.au.formpanda.feature.starter.presentation.model.AppConfigResponse
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface StarterApiService {
    @GET("api/account/get/loginuserdetail")
    suspend fun getLoginUser(): Response<SuccessResponse<LoginUserDetailsResponse>>

    @POST("api/account/app-config-get")
    suspend fun getAppConfig(
        @Body appConfigRequest: AppConfigRequest
    ): Response<SuccessResponse<List<AppConfigResponse>>>

}