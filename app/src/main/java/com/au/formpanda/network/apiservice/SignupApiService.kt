/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.feature.signup.data.model.ElectricianDataRequest
import com.au.formpanda.feature.signup.data.model.SaveElectricianRequest
import com.au.formpanda.feature.signup.data.model.SignupRequest
import com.au.formpanda.feature.signup.presentation.model.GetElectricianResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SignupApiService {
    @POST("api/auth/user/register/electrician")
    suspend fun signup(
        @Body signupRequest: SignupRequest
    ): Response<SuccessResponse<LoginResponse>>

    @GET("api/user/{userId}/profiledata/electrician/get")
    suspend fun getElectrician(
        @Path("userId") userId: Int,
    ): Response<SuccessResponse<GetElectricianResponse>>

    @POST("api/user/{userId}/profiledata/electrician/save")
    suspend fun saveElectrician(
        @Path("userId") userId: Int,
        @Body saveElectricianRequest: SaveElectricianRequest,
    ): Response<SuccessResponse<Any>>

    @POST("api/auth/check/installer/exist")
    suspend fun getExistingElectricianData(
        @Body electricianDataRequest: ElectricianDataRequest,
    ): Response<SuccessResponse<GetElectricianResponse>>
}

