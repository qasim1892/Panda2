package com.au.formpanda.feature.forgotpassword.data

import com.au.formpanda.feature.forgotpassword.data.model.ResetPasswordRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface ForgotPasswordRepository {
    suspend fun forgotPasswordResetPassword(resetPasswordRequest: ResetPasswordRequest): Response<SuccessResponse<Any>>
}