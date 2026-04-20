/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.otp.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface OtpDelegate {
    val requestOtpResponseState: SingleLiveEvent<FetchState>
    val verifyOtpResponseState: SingleLiveEvent<FetchState>

    fun requestOtp(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        requestOtpModel: RequestOtpModel
    )

    fun verifyOtp(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>, verifyRequest: VerifyOtpRequestModel
    )
    fun requestOtpAuthorized(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        requestOtpModel: RequestOtpModel
    )

    fun verifyOtpAuthorized(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>, verifyRequest: VerifyOtpRequestModel
    )
}