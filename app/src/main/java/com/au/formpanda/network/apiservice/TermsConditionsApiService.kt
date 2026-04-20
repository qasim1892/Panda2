/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.termsandcondition.data.model.TermsConditionRequestModel
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TermsConditionsApiService {

    @POST("api/account/userTermsAndConditions/accept")
    suspend fun acceptTermsCondition(
        @Body requestBody: TermsConditionRequestModel
    ): Response<SuccessResponse<Any>>

    @GET("api/account/termsandconditions")
    suspend fun getTermsCondition(): Response<SuccessResponse<TermsConditionResponse>>
}