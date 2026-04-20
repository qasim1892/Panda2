package com.au.formpanda.feature.otp.data

import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface OtpDialogRepository {

    suspend fun requestOtp(
        requestOtpRequest: RequestOtpModel
    ): Response<SuccessResponse<Any>>

    suspend fun verifyOtp(
        verifyOtpRequest: VerifyOtpRequestModel
    ): Response<SuccessResponse<Any>>

    suspend fun requestOtpAuthorized(
        requestOtpRequest: RequestOtpModel
    ): Response<SuccessResponse<Any>>

    suspend fun verifyOtpAuthorized(
        verifyOtpRequest: VerifyOtpRequestModel
    ): Response<SuccessResponse<Any>>
}