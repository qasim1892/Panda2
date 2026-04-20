/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.data

import com.au.formpanda.feature.termsandcondition.data.model.TermsConditionRequestModel
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface TermsConditionRepository {
    suspend fun acceptTermsCondition(termsConditionRequestModel: TermsConditionRequestModel): Response<SuccessResponse<Any>>
    suspend fun getTermsCondition(): Response<SuccessResponse<TermsConditionResponse>>
    fun saveTermsConditionsLocally(termsConditionResponse: TermsConditionResponse?)
    fun getLocalTermsConditions():TermsConditionResponse?
    fun deleteTermsConditions()
}