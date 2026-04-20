/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.login.data.model.LoginRequest
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface LoginApiService {
    @POST("api/auth/login")
    suspend fun login(
        @Body loginRequest: LoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    @POST("api/auth/google")
    suspend fun loginGmail(
        @Body socialLoginRequest: SocialLoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    @POST("api/auth/outlook")
    suspend fun loginOutlook(
        @Body socialLoginRequest: SocialLoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    @POST("api/auth/apple")
    suspend fun loginApple(
        @Body socialLoginRequestForApple: SocialLoginRequestForApple
    ): Response<SuccessResponse<LoginResponse>>

    @POST("api/auth/connecteddevices/logout")
    suspend fun logoutConnectedDevice(
        @Body logoutRequest: LogoutRequest
    ): Response<SuccessResponse<Any>>

    @DELETE("api/user/{Id}")
    suspend fun deleteAccount(
        @Path("Id") id: Int = 0
    ): Response<SuccessResponse<Any>>
}