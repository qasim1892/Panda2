/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.data

import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class ProfileDelegateImpl @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val contextProvider: CoroutineContextProvider
) : ProfileDelegate {
    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override val uploadResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("uploadResponseState")

    override fun uploadDocument(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        uploadDocumentRequest: UploadDocumentRequest
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            uploadResponseState.postValue(FetchState.Loading())
            async(contextProvider.io) {
                profileRepository.uploadDocument(
                    uploadDocumentRequest = uploadDocumentRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                uploadResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                uploadResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

}