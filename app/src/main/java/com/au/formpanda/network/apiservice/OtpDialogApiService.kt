package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface OtpDialogApiService {

    @POST("api/auth/request-otp")
    suspend fun sendOtp(
        @Body sendOtpRequest: RequestOtpModel
    ): Response<SuccessResponse<Any>>

    @POST("api/auth/verify-otp")
    suspend fun validateOtp(
        @Body validateOtpRequest: VerifyOtpRequestModel
    ): Response<SuccessResponse<Any>>

    @POST("api/auth/request-otp/authorized")
    suspend fun sendOtpAuthorized(
        @Body sendOtpRequest: RequestOtpModel
    ): Response<SuccessResponse<Any>>

    @POST("api/auth/verify-otp/authorized")
    suspend fun validateOtpAuthorized(
        @Body validateOtpRequest: VerifyOtpRequestModel
    ): Response<SuccessResponse<Any>>
}