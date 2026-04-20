/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class LogoutDelegateImpl @Inject constructor(
    private val loginRepository: LoginRepository,
    private val contextProvider: CoroutineContextProvider
) : LogoutDelegate {

    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()
    override val logoutResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("logoutResponseState")
    override val deleteAccountResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("deleteAccountResponseState")
    override val loginResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("loginResponseState")

    override fun logout(
        viewModelScope: CoroutineScope, apiCallJobs: MutableList<Job>, logoutRequest: LogoutRequest
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                loginRepository.logoutConnectedDevice(
                    logoutRequest = logoutRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                logoutResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                logoutResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun deleteAccount(
        viewModelScope: CoroutineScope, apiCallJobs: MutableList<Job>
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                loginRepository.deleteAccount()
            }.awaitForResult().onSuccessResult { response ->
                deleteAccountResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                deleteAccountResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun loginGmail(
        viewModelScope: CoroutineScope,
        socialLoginRequest: SocialLoginRequest,
        apiCallJobs: MutableList<Job>
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                loginRepository.loginGmail(socialLoginRequest = socialLoginRequest)
            }.awaitForResult().onSuccessResult { response ->
                loginResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                loginResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun loginOutlook(
        viewModelScope: CoroutineScope,
        socialLoginRequest: SocialLoginRequest,
        apiCallJobs: MutableList<Job>
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                loginRepository.loginOutlook(socialLoginRequest = socialLoginRequest)
            }.awaitForResult().onSuccessResult { response ->
                loginResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                loginResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun loginApple(
        viewModelScope: CoroutineScope,
        socialLoginRequestForApple: SocialLoginRequestForApple,
        apiCallJobs: MutableList<Job>
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                loginRepository.loginApple(socialLoginRequestForApple = socialLoginRequestForApple)
            }.awaitForResult().onSuccessResult { response ->
                loginResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                loginResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

}