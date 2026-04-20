package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.forgotpassword.data.model.ResetPasswordRequest
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

fun interface ForgotPasswordApiService {
    @POST("api/auth/reset-password")
    suspend fun resetPassword(
        @Body resetPasswordRequest: ResetPasswordRequest
    ): Response<SuccessResponse<Any>>


}