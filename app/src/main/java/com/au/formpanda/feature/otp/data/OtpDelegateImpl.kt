/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.otp.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class OtpDelegateImpl @Inject constructor(
    private val otpDialogRepository: OtpDialogRepository,
    private val contextProvider: CoroutineContextProvider
) : OtpDelegate {

    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override val requestOtpResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("requestOtpResponseState")

    override val verifyOtpResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("verifyOtpResponseState")

    override fun requestOtp(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        requestOtpModel: RequestOtpModel
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                otpDialogRepository.requestOtp(
                    requestOtpRequest = requestOtpModel
                )
            }.awaitForResult().onSuccessResult { response ->
                requestOtpResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                requestOtpResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun verifyOtp(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        verifyRequest: VerifyOtpRequestModel
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                otpDialogRepository.verifyOtp(
                    verifyOtpRequest = verifyRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                verifyOtpResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                verifyOtpResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun requestOtpAuthorized(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        requestOtpModel: RequestOtpModel
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                otpDialogRepository.requestOtpAuthorized(
                    requestOtpRequest = requestOtpModel
                )
            }.awaitForResult().onSuccessResult { response ->
                requestOtpResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                requestOtpResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun verifyOtpAuthorized(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        verifyRequest: VerifyOtpRequestModel
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                otpDialogRepository.verifyOtpAuthorized(
                    verifyOtpRequest = verifyRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                verifyOtpResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                verifyOtpResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }
}