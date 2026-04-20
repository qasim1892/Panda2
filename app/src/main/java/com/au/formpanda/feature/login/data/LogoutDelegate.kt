/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface LogoutDelegate {
    val logoutResponseState: SingleLiveEvent<FetchState>
    val deleteAccountResponseState: SingleLiveEvent<FetchState>
    val loginResponseState: SingleLiveEvent<FetchState>

    fun logout(
        viewModelScope: CoroutineScope, apiCallJobs: MutableList<Job>, logoutRequest: LogoutRequest
    )

    fun deleteAccount(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>, )

    fun loginGmail(
        viewModelScope: CoroutineScope,
        socialLoginRequest: SocialLoginRequest,
        apiCallJobs: MutableList<Job>
    )

    fun loginOutlook(
        viewModelScope: CoroutineScope,
        socialLoginRequest: SocialLoginRequest,
        apiCallJobs: MutableList<Job>
    )

    fun loginApple(
        viewModelScope: CoroutineScope,
        socialLoginRequestForApple: SocialLoginRequestForApple,
        apiCallJobs: MutableList<Job>
    )
}