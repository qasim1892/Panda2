package com.au.formpanda.feature.otp.data

import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import com.au.formpanda.network.apiservice.OtpDialogApiService

import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class OtpDialogRepositoryImpl @Inject constructor(private val otpDialogApiService: OtpDialogApiService) :
    OtpDialogRepository {
    override suspend fun requestOtp(requestOtpRequest: RequestOtpModel): Response<SuccessResponse<Any>> {
        return otpDialogApiService.sendOtp(sendOtpRequest = requestOtpRequest)
    }

    override suspend fun verifyOtp(verifyOtpRequest: VerifyOtpRequestModel): Response<SuccessResponse<Any>> {
        return otpDialogApiService.validateOtp(validateOtpRequest = verifyOtpRequest)
    }

    override suspend fun requestOtpAuthorized(requestOtpRequest: RequestOtpModel): Response<SuccessResponse<Any>> {
        return otpDialogApiService.sendOtpAuthorized(sendOtpRequest = requestOtpRequest)
    }

    override suspend fun verifyOtpAuthorized(verifyOtpRequest: VerifyOtpRequestModel): Response<SuccessResponse<Any>> {
        return otpDialogApiService.validateOtpAuthorized(validateOtpRequest = verifyOtpRequest)
    }
}