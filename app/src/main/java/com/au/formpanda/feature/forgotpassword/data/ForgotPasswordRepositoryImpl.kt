package com.au.formpanda.feature.forgotpassword.data

import com.au.formpanda.feature.forgotpassword.data.model.ResetPasswordRequest
import com.au.formpanda.network.apiservice.ForgotPasswordApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class ForgotPasswordRepositoryImpl @Inject constructor(private val forgotPasswordApiService: ForgotPasswordApiService) :
    ForgotPasswordRepository {
    override suspend fun forgotPasswordResetPassword(resetPasswordRequest: ResetPasswordRequest): Response<SuccessResponse<Any>> {
        return forgotPasswordApiService.resetPassword(
            resetPasswordRequest = resetPasswordRequest
        )
    }
}
