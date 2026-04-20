package com.au.formpanda.feature.starter.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.mergeBase64Parts
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.starter.data.model.AppConfigRequest
import com.au.formpanda.feature.starter.data.model.UploadRequestedPhotosModel
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.service.SyncCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

class StarterDelegateImp @Inject constructor(
    private val starterRepository: StarterRepository,
    private val contextProvider: CoroutineContextProvider,
    private val appDatabase: AppDatabase,
) : StarterDelegate {
    val apiCallJobs = mutableListOf<Job>()
    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override fun uploadRequiredImage(
        identifier: ArrayList<GetIdentifierResponse>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    ) {
        if (identifier.isNotEmpty()) {
            coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                val requestedPhoto = appDatabase.checkListPhotoDao()
                    .getPhotoByIdentifier(identifier = identifier.first().identifier)
                if (requestedPhoto == null) {
                    identifier.removeAt(0)
                    uploadRequiredImage(
                        identifier = identifier,
                        callback = callback,
                        coroutineScope = coroutineScope
                    )
                } else {
                    val finalBase64 = mergeBase64Parts(
                        part1 = requestedPhoto.photoBase64,
                        part2 = requestedPhoto.photoBase64Part2,
                        part3 = requestedPhoto.photoBase64Part3
                    )

                    if (identifier.isNotEmpty()) {
                        async(contextProvider.io) {
                            starterRepository.uploadRequiredImages(
                                uploadRequestedPhotosModel = UploadRequestedPhotosModel(
                                    identifier = identifier.first().identifier,
                                    photoBase64 = finalBase64
                                ), jobId = requestedPhoto.jobID.safeUnwrap()
                            )
                        }.awaitForResult(callback = callback).onSuccessResult { response ->
                            if (response.isSucceeded && response.statusCode == 200) {
                                uploadImageRequest(
                                    identifier = identifier,
                                    coroutineScope = coroutineScope,
                                    callback = callback
                                )

                            } else {
                                uploadImageRequest(
                                    identifier = identifier,
                                    coroutineScope = coroutineScope,
                                    callback = callback
                                )
                            }

                        }.onFailureResult {
                            uploadImageRequest(
                                identifier = identifier,
                                coroutineScope = coroutineScope,
                                callback = callback
                            )
                        }
                    }
                }
            }.also { apiCallJobs.add(it) }

        } else {
            stopService(callback = callback)
        }
    }

    private fun uploadImageRequest(
        identifier: ArrayList<GetIdentifierResponse>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    ) {
        identifier.removeAt(0)
        if (identifier.isNotEmpty()) {
            uploadRequiredImage(
                identifier = identifier, callback = callback, coroutineScope = coroutineScope
            )
        } else {
            stopService(callback = callback)
        }
    }

    private fun stopService(callback: SyncCallback) {
        cancelAllServiceJobs()
        callback.onSyncFinished()
    }

    private fun cancelAllServiceJobs() {
        apiCallJobs.forEach { it.cancel() }
        apiCallJobs.clear()
    }

    override val appConfigResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent("appConfigResponseState")

    override fun getAppConfig(
        sKey: String, viewModelScope: CoroutineScope, apiCallJobs: MutableList<Job>
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                starterRepository.getAppConfig(
                    appConfigRequest = AppConfigRequest(key = sKey)
                )
            }.awaitForResult().onSuccessResult { successResponse ->
                appConfigResponseState.postValue(FetchState.Success(successResponse))

            }.onFailureResult {
                appConfigResponseState.postValue(FetchState.Failure(it))
            }
        }.also { apiCallJobs.add(it) }
    }
}