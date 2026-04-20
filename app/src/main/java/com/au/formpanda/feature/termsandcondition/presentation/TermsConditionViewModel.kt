/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.termsandcondition.data.TermsConditionRepository
import com.au.formpanda.feature.termsandcondition.data.model.TermsConditionRequestModel
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TermsConditionViewModel @Inject constructor(private val termsConditionRepository: TermsConditionRepository) :
    BaseViewModel() {

    val acceptTermsConditionState = SingleLiveEvent<FetchState>()
    val termsConditionResponseState = SingleLiveEvent<FetchState>()

    fun getTermsCondition(isRefresh: Boolean) {
        termsConditionResponseState.postValue(FetchState.Loading())
        ioJob {
            if (isRefresh) {
                termsConditionRepository.deleteTermsConditions()
            }
            val localTermsConditions = termsConditionRepository.getLocalTermsConditions()
            if (localTermsConditions != null) {
                termsConditionResponseState.postValue(FetchState.Success(localTermsConditions))
                return@ioJob
            }
            doNetworkCallAsync {
                termsConditionRepository.getTermsCondition()
            }.awaitForResult().onSuccessResult { termsConditionResponse ->
                if (termsConditionResponse.isSucceeded) {
                    val termsConditions =
                        termsConditionResponse.data.safeCast<TermsConditionResponse>()
                    termsConditionResponseState.postValue(FetchState.Success(termsConditions))
                    termsConditionRepository.saveTermsConditionsLocally(termsConditionResponse = termsConditions)
                }
            }.onFailureResult { errorResponse ->
                termsConditionResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun acceptTermsConditionRequest(termsConditionRequestModel: TermsConditionRequestModel) {
        acceptTermsConditionState.postValue(FetchState.Loading())
        ioJob {
            doNetworkCallAsync {
                termsConditionRepository.acceptTermsCondition(
                    termsConditionRequestModel = termsConditionRequestModel
                )
            }.awaitForResult().onSuccessResult { signatureResponse ->
                acceptTermsConditionState.postValue(FetchState.Success(signatureResponse))

            }.onFailureResult { errorResponse ->
                acceptTermsConditionState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }
}