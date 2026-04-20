/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data

import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.LoginRequest
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface LoginRepository {
    suspend fun login(
        signinRequest: LoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    suspend fun loginGmail(
        socialLoginRequest: SocialLoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    suspend fun loginOutlook(
        socialLoginRequest: SocialLoginRequest
    ): Response<SuccessResponse<LoginResponse>>

    suspend fun loginApple(
        socialLoginRequestForApple: SocialLoginRequestForApple
    ): Response<SuccessResponse<LoginResponse>>

    suspend fun logoutConnectedDevice(logoutRequest: LogoutRequest): Response<SuccessResponse<Any>>

    suspend fun deleteAccount(): Response<SuccessResponse<Any>>
}