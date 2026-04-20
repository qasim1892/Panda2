/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data

import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.LoginRequest
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.network.apiservice.LoginApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class LoginRepositoryImpl @Inject constructor(private val loginApiService: LoginApiService) :
    LoginRepository {
    override suspend fun login(signinRequest: LoginRequest): Response<SuccessResponse<LoginResponse>> {
        return loginApiService.login(loginRequest = signinRequest)
    }

    override suspend fun loginGmail(socialLoginRequest: SocialLoginRequest): Response<SuccessResponse<LoginResponse>> {
       return loginApiService.loginGmail(socialLoginRequest = socialLoginRequest)
    }

    override suspend fun loginOutlook(socialLoginRequest: SocialLoginRequest): Response<SuccessResponse<LoginResponse>> {
        return loginApiService.loginOutlook(socialLoginRequest = socialLoginRequest)
    }

    override suspend fun loginApple(socialLoginRequestForApple: SocialLoginRequestForApple): Response<SuccessResponse<LoginResponse>> {
        return loginApiService.loginApple(socialLoginRequestForApple = socialLoginRequestForApple)
    }

    override suspend fun logoutConnectedDevice(
        logoutRequest: LogoutRequest
    ): Response<SuccessResponse<Any>> {
        return loginApiService.logoutConnectedDevice(
            logoutRequest = logoutRequest
        )
    }

    override suspend fun deleteAccount(): Response<SuccessResponse<Any>> {
        return loginApiService.deleteAccount()
    }
}

