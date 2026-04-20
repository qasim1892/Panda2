/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.presentation

import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.resources.data.ResourceRepository
import com.au.formpanda.feature.resources.data.model.ResourcePhotosRequest
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ResourceViewModel @Inject constructor(private val referenceRepository: ResourceRepository) :
    BaseViewModel() {
    val titleValue = ObservableField<String>()
    val descValue = ObservableField<String>()
    val errorTitle = MutableLiveData<String>()
    val errorDesc = MutableLiveData<String>()
    val getReferenceResponseState = SingleLiveEvent<FetchState>()
    val addReferenceResponseState = SingleLiveEvent<FetchState>()

    fun getReferencePhotos(jobId: Int, isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                referenceRepository.deleteReference()
            }
            val referenceResponse = referenceRepository.getReferenceLocally(jobId = jobId)
            if (!referenceResponse.isNullOrEmpty()) {
                getReferenceResponseState.postValue(FetchState.Success(referenceResponse))
                return@ioJob
            }
            doNetworkCallAsync {
                referenceRepository.getReferencePhoto(
                    jobId = jobId
                )
            }.awaitForResult().onSuccessResult { refResponse ->
                val referenceResult = refResponse.data.safeCast<List<ResourceResponse>>()
                getReferenceResponseState.postValue(FetchState.Success(referenceResult))
                referenceResult?.let {
                    referenceRepository.saveReference(referenceResponse = it)
                }
            }.onFailureResult { errorResponse ->
                getReferenceResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun addReferencePhoto(
        jobId: Int, refPhotoId: Int, referencePhotosRequest: ResourcePhotosRequest
    ) {
        ioJob {
            doNetworkCallAsync {
                referenceRepository.addReference(
                    jobId = jobId,
                    refPhotoId = refPhotoId,
                    referencePhotosRequest = referencePhotosRequest
                )
            }.awaitForResult().onSuccessResult { refResponse ->
                addReferenceResponseState.postValue(FetchState.Success(refResponse))

            }.onFailureResult { errorResponse ->
                addReferenceResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun validatedRef(titleError: String, descError: String): Boolean {
        if (titleValue.get().isNullOrEmpty()) {
            errorTitle.value = titleError
            return false
        }

        if (descValue.get().isNullOrEmpty()) {
            errorDesc.value = descError
            return false
        }

        return true
    }
}