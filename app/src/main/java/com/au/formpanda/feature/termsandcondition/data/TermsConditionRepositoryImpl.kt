/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.termsandcondition.data.model.TermsConditionRequestModel
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.au.formpanda.network.apiservice.TermsConditionsApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class TermsConditionRepositoryImpl @Inject constructor(
    private val termsConditionsApiService: TermsConditionsApiService,
    private val appDatabase: AppDatabase
) : TermsConditionRepository {
    override suspend fun acceptTermsCondition(termsConditionRequestModel: TermsConditionRequestModel): Response<SuccessResponse<Any>> {
        return termsConditionsApiService.acceptTermsCondition(requestBody = termsConditionRequestModel)
    }

    override suspend fun getTermsCondition(): Response<SuccessResponse<TermsConditionResponse>> {
        return termsConditionsApiService.getTermsCondition()
    }

    override fun saveTermsConditionsLocally(termsConditionResponse: TermsConditionResponse?) {
        termsConditionResponse?.let { appDatabase.termsConditionsDao().saveTermsAndConditions(termsResponse = it) }
    }

    override fun getLocalTermsConditions():TermsConditionResponse? {
     return appDatabase.termsConditionsDao().getLocalTermsConditions()
    }

    override fun deleteTermsConditions() {
    appDatabase.termsConditionsDao().clearLocalTermsConditions()
    }
}