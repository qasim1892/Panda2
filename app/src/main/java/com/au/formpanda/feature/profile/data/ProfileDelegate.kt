/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

interface ProfileDelegate {
    val uploadResponseState: SingleLiveEvent<FetchState>
    fun uploadDocument(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
       uploadDocumentRequest: UploadDocumentRequest
    )

}