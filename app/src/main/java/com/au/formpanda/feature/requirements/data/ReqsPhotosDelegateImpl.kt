/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data

import android.content.Context
import android.util.Base64
import com.au.formpanda.BuildConfig
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getLiveEvent
import com.au.formpanda.extensions.identifier
import com.au.formpanda.extensions.isBase64Image
import com.au.formpanda.extensions.mergeBase64Parts
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.joboverview.data.JobDetailRepository
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import com.au.formpanda.feature.requirements.data.model.ChecklistPhotosRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DownloadZipRequest
import com.au.formpanda.feature.requirements.data.model.Photo
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.service.SyncCallback
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.ChecklistKeys
import com.au.formpanda.utils.enums.StatusCodesEnum
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.System.currentTimeMillis
import javax.inject.Inject

class ReqsPhotosDelegateImpl @Inject constructor(
    private val checklistRepository: ReqsRepository,
    private val jobDetailRepository: JobDetailRepository,
    private val contextProvider: CoroutineContextProvider,
    private val appDatabase: AppDatabase,
    private val context: Context,
) : ReqsPhotosDelegate {
    private val liveEventMap = mutableMapOf<String, SingleLiveEvent<*>>()

    override val updateVisitStatus: SingleLiveEvent<Boolean>
        get() {
            return liveEventMap.getLiveEvent("updateVisitStatus")
        }

    val apiCallJobs = mutableListOf<Job>()

    override fun cancelAllServiceJobs() {
        apiCallJobs.forEach { it.cancel() }
        apiCallJobs.clear()
    }


    override fun uploadCheckListPhotosForSync(
        offlinePhotosList: ArrayList<CheckListPhoto>,
        checklistPhotosRequest: ChecklistPhotosRequest,
        identifier: String,
        apiCallJobs: MutableList<Job>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    ) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io, start = CoroutineStart.LAZY) {
                checklistRepository.postChecklistPhotos(
                    checklistPhotosRequest = checklistPhotosRequest, identifier = identifier
                )
            }.awaitForResult(callback = callback).onSuccessResult { response ->
                launch {
                    if (response.isSucceeded) {
                        if (offlinePhotosList.isNotEmpty()) {
                            if (!response.data.isNullOrEmpty()) {
                                response.data.forEach { checkListPhoto ->
                                    // Update the database only if 'data' is not empty
                                    withContext(Dispatchers.IO) {
                                        appDatabase.checkListPhotoDao()
                                            .updateIsSyncStatusByIdentifier(
                                                id = checkListPhoto.id.safeUnwrap(),
                                                createdByID = checkListPhoto.createdByID,
                                                photoURL = checkListPhoto.photoURL.safeUnwrap(),
                                                scannedCode = checkListPhoto.scannedCode.safeUnwrap(),
                                                jobID = checkListPhoto.jobID.safeUnwrap(),
                                                checklistClassTypeID = checkListPhoto.checklistClassTypeID,
                                                jobChecklistTemplateItemID = checkListPhoto.jobChecklistTemplateItemID,
                                                createdOn = checkListPhoto.createdOn.safeUnwrap(),
                                                latitude = checkListPhoto.latitude.safeUnwrap(),
                                                longitude = checkListPhoto.longitude.safeUnwrap(),
                                                isDeleted = checkListPhoto.isDeleted.safeUnwrap(),
                                                photoCaptureTime = checkListPhoto.photoCaptureTime,
                                                timestamp = checkListPhoto.timestamp.safeUnwrap(),
                                                identifier = checkListPhoto.identifier.safeUnwrap(),
                                                source = checkListPhoto.source.safeUnwrap()
                                            )
                                    }
                                }
                            }
                            delay(2000)
                            // Move to the next photo or stop the service if done
                            if (offlinePhotosList.isNotEmpty()) {
                                offlinePhotosList.removeAt(0)
                                if (offlinePhotosList.isNotEmpty()) {
                                    val nextPhoto = offlinePhotosList.first()
                                    // Handle Base64 dynamically based on file type
                                    val finalBase64 = when (nextPhoto.fileExtension) {
                                        Utils.PDF_DOC -> {
                                            try {
                                                val pdfFile = File(nextPhoto.photoPath.safeUnwrap())
                                                if (pdfFile.exists()) {
                                                    val pdfBytes = pdfFile.readBytes()
                                                    Base64.encodeToString(pdfBytes, Base64.NO_WRAP)
                                                } else {
                                                    ""
                                                }
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                                ""
                                            }
                                        }

                                        else -> mergeBase64Parts(
                                            part1 = nextPhoto.photoBase64,
                                            part2 = nextPhoto.photoBase64Part2,
                                            part3 = nextPhoto.photoBase64Part3
                                        )
                                    }

                                    uploadCheckListPhotosForSync(
                                        offlinePhotosList = offlinePhotosList,
                                        identifier = nextPhoto.identifier.safeUnwrap(),
                                        checklistPhotosRequest = ChecklistPhotosRequest(
                                            jobID = nextPhoto.jobID.safeUnwrap(),
                                            checklistClassTypeID = nextPhoto.checklistClassTypeID.safeUnwrap(),
                                            performedByID = nextPhoto.createdByID,
                                            photo = arrayListOf(
                                                Photo(
                                                    fileExtension = nextPhoto.fileExtension.safeUnwrap(),
                                                    photoBase64 = finalBase64,
                                                    photoCaptureTime = nextPhoto.photoCaptureTime,
                                                    scannedCode = nextPhoto.scannedCode,
                                                    latitude = nextPhoto.latitude,
                                                    longitude = nextPhoto.longitude,
                                                    isDeleted = nextPhoto.isDeleted,
                                                    timestamp = nextPhoto.timestamp,
                                                    identifier = nextPhoto.identifier,
                                                    source = nextPhoto.source,
                                                    ipAddress = Utils.getDeviceIpAddress()
                                                        .safeUnwrap(),
                                                    userDeviceID = callback.context.getAndroidId(),
                                                    uploadTypeId = nextPhoto.uploadTypeId,
                                                    appVersion = BuildConfig.VERSION_NAME,
                                                    isOnlineCapture = nextPhoto.isOnlineCapture.safeUnwrap()
                                                )
                                            ),
                                            jobVisitID = 0,
                                            jobChecklistTemplateItemID = nextPhoto.jobChecklistTemplateItemID,
                                            uploadTime = currentTimeMillis().getCurrentDateTime()
                                                .safeUnwrap(),
                                            appVersion = BuildConfig.VERSION_NAME
                                        ),
                                        callback = callback,
                                        apiCallJobs = apiCallJobs,
                                        coroutineScope = coroutineScope
                                    )
                                } else {
                                    getUnsyncedSignaturesForAllJobs(callback, coroutineScope)
                                }
                            } else {
                                getUnsyncedSignaturesForAllJobs(callback, coroutineScope)
                            }
                        } else {
                            getUnsyncedSignaturesForAllJobs(callback, coroutineScope)
                        }
                    } else {
                        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                            when (response.statusCode) {
                                StatusCodesEnum.SCANNED_CODE_ALREADY_EXISTS.value -> {
                                    appDatabase.checkListPhotoDao().deleteCheckListPhotoScannedCode(
                                        scannedCode = offlinePhotosList.first().scannedCode.safeToString()
                                    )
                                    getUnSyncPhotosList(
                                        offlinePhotosList = offlinePhotosList,
                                        callback = callback,
                                        coroutineScope = coroutineScope
                                    )
                                }

                                else -> {
                                    // For all other errors, just continue with the remaining list.
                                    getUnSyncPhotosList(
                                        offlinePhotosList = offlinePhotosList,
                                        callback = callback,
                                        coroutineScope = coroutineScope
                                    )
                                }
                            }
                        }
                    }
                }
            }.onFailureResult {
                coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                    getUnSyncPhotosList(
                        offlinePhotosList = offlinePhotosList,
                        callback = callback,
                        coroutineScope = coroutineScope
                    )
                }
            }
        }.also { apiCallJobs.add(it) }
    }

    private fun getUnSyncPhotosList(
        offlinePhotosList: ArrayList<CheckListPhoto>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    ) {
        if (offlinePhotosList.isNotEmpty()) {
            offlinePhotosList.removeAt(0)
            if (offlinePhotosList.isNotEmpty()) {
                val firstItem = offlinePhotosList.first()
                val fileBase64 = when (firstItem.fileExtension.safeUnwrap()) {
                    Utils.PDF_DOC -> {
                        try {
                            val pdfFile = File(firstItem.photoPath.safeUnwrap())
                            if (pdfFile.exists()) {
                                val pdfBytes = pdfFile.readBytes()
                                Base64.encodeToString(pdfBytes, Base64.NO_WRAP)
                            } else ""
                        } catch (e: Exception) {
                            e.printStackTrace()
                            ""
                        }
                    }

                    else -> mergeBase64Parts(
                        part1 = firstItem.photoBase64,
                        part2 = firstItem.photoBase64Part2,
                        part3 = firstItem.photoBase64Part3
                    )
                }
                uploadCheckListPhotosForSync(
                    offlinePhotosList = offlinePhotosList,
                    identifier = firstItem.identifier,
                    checklistPhotosRequest = ChecklistPhotosRequest(
                        jobID = firstItem.jobID.safeUnwrap(),
                        checklistClassTypeID = firstItem.checklistClassTypeID.safeUnwrap(),
                        performedByID = firstItem.createdByID,
                        photo = arrayListOf(
                            Photo(
                                fileExtension = firstItem.fileExtension.safeUnwrap(),
                                photoBase64 = fileBase64,
                                photoCaptureTime = firstItem.photoCaptureTime,
                                scannedCode = firstItem.scannedCode,
                                latitude = firstItem.latitude,
                                longitude = firstItem.longitude,
                                isDeleted = firstItem.isDeleted,
                                timestamp = firstItem.timestamp,
                                identifier = firstItem.identifier,
                                source = firstItem.source,
                                ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                                userDeviceID = callback.context.getAndroidId(),
                                uploadTypeId = firstItem.uploadTypeId.safeUnwrap(),
                                appVersion = BuildConfig.VERSION_NAME,
                                isOnlineCapture = firstItem.isOnlineCapture.safeUnwrap()
                            )
                        ),
                        jobVisitID = 0,
                        jobChecklistTemplateItemID = firstItem.jobChecklistTemplateItemID,
                        uploadTime = currentTimeMillis().getCurrentDateTime().safeUnwrap(),
                        appVersion = BuildConfig.VERSION_NAME
                    ),
                    callback = callback,
                    apiCallJobs = apiCallJobs,
                    coroutineScope = coroutineScope
                )
            } else {
                coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                    getUnsyncedSignaturesForAllJobs(
                        callback = callback, coroutineScope = coroutineScope
                    )
                }
            }
        } else {
            coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                getUnsyncedSignaturesForAllJobs(
                    callback = callback, coroutineScope = coroutineScope
                )
            }
        }
    }

    override fun deleteCheckListPhotosForSync(
        coroutineScope: CoroutineScope,
        callback: SyncCallback,
        apiCallJobs: MutableList<Job>,
        deleteChecklistRequest: DeleteRequest
    ) {
        val job = coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                checklistRepository.deleteCheckListPhotos(deleteChecklistRequest)
            }.awaitForResult(callback = callback).onSuccessResult { result ->
                if (result.isSucceeded) {
                    launch(contextProvider.io) {
                        val syncedPhotoIds =
                            (result.data.safeCast<List<Map<String, Any>>>())?.filter { it["isSynced"] == true }
                                ?.flatMap { it["photoIds"].safeCast<List<Int>>() ?: emptyList() }

                        syncedPhotoIds?.let {
                            appDatabase.checkListPhotoDao().updateIsSyncAndIsDeletedStatusByIds(it)
                        }
                    }
                }
                launch {
                    _deleteCheckListPhotosResponseStateForSync.emit(FetchState.Success(result))
                }
            }.onFailureResult { error ->
                launch {
                    _deleteCheckListPhotosResponseStateForSync.emit(FetchState.Failure(error))
                }
            }
        }
        apiCallJobs.add(job)
    }

    override fun downloadZip(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        downloadZipRequest: DownloadZipRequest
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                checklistRepository.downloadZip(
                    downloadZipRequest = downloadZipRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                downloadResponseState.postValue(FetchState.Success(response))
            }.onFailureResult { errorResponse ->
                downloadResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }.also { apiCallJobs.add(it) }
    }

    override fun saveSignatureRequest(
        viewModelScope: CoroutineScope,
        signatureURL: String?,
        signatureBase64: String?,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        signatureTypeId: Int,
        isSync: Boolean,
        isDesignModified: Boolean?,
        signatureSelfie: String?,
        isGridConnected: Boolean?,
        isThirdGroup: Boolean?,
        gridConnectionTypeId: Int,
        isEmployee: Boolean?,
        latitude: String?,
        longitude: String?,
        photoCaptureTime: String?,
        isGpsAvailable: Boolean,
        isOTPVerified: Boolean,
        isSignatureCaptured: Boolean,
        identifier: String?,
        isOnlineCapture: Boolean?
    ) {
        viewModelScope.launch(contextProvider.io) {
            val existingSignature = appDatabase.signatureDao().getSignature(
                jobID = jobId,
                signatureTypeID = signatureTypeId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID
            )
            val updatedSignatureBase64 = when {
                signatureBase64?.isNotEmpty() == true -> signatureBase64
                existingSignature?.signatureBase64?.isBase64Image() == true -> existingSignature.signatureBase64
                else -> ""
            }

            appDatabase.signatureDao().saveSignatureRequest(
                signatureURL = signatureURL.safeToString(),
                signatureBase64 = updatedSignatureBase64,
                jobId = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                signatureTypeId = signatureTypeId,
                isSync = isSync,
                isEmployee = isEmployee,
                isGridConnected = isGridConnected,
                isDesignModified = isDesignModified,
                isThirdGroup = isThirdGroup,
                gridConnectionTypeId = gridConnectionTypeId,
                latitude = latitude.safeUnwrap(),
                longitude = longitude.toString(),
                photoCaptureTime = photoCaptureTime.safeUnwrap(),
                identifier = identifier,
                source = Keys.PLATFORM_ANDROID,
                isOTPVerified = isOTPVerified,
                signatureSelfie = signatureSelfie,
                isOnlineCapture = isOnlineCapture
            )
            appDatabase.signatureDao().updateInfo(
                jobID = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                signatureTypeID = signatureTypeId,
                isGpsAvaliable = isGpsAvailable,
                isOTPVerified = isOTPVerified,
                isSignatureCaptured = isSignatureCaptured
            )
        }
    }

    override fun getOfflinePhotos(viewModelScope: CoroutineScope, jobId: Int, templateId: Int) {
        viewModelScope.launch(contextProvider.io) {
            try {
                val offlinePhotos = appDatabase.checkListPhotoDao()
                    .getOfflinePhotosList(jobId = jobId, templateId = templateId)
                val photos = offlinePhotos.map { checkListPhoto ->
                    checkListPhoto.let {
                        Photo(
                            photoBase64 = it.photoURL,
                            fileExtension = it.fileExtension.safeUnwrap(),
                            photoCaptureTime = it.photoCaptureTime.safeUnwrap(),
                            scannedCode = it.scannedCode,
                            latitude = it.latitude,
                            longitude = it.longitude,
                            timestamp = it.timestamp,
                            source = Keys.PLATFORM_ANDROID,
                            identifier = String.identifier(),
                            ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                            userDeviceID = context.getAndroidId(),
                            uploadTypeId = it.uploadTypeId.safeUnwrap(),
                            appVersion = BuildConfig.VERSION_NAME,
                            isOnlineCapture = it.isOnlineCapture

                        )
                    }
                }
                offlinePhotosResponseState.postValue(FetchState.Success(photos))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getActivePhotos(
        viewModelScope: CoroutineScope, jobId: Int, templateId: Int, identifier: String?
    ) {
        viewModelScope.launch(contextProvider.io) {
            val offlinePhotos = appDatabase.checkListPhotoDao().getActivePhotos(
                jobId = jobId, templateId = templateId, identifier = identifier.safeUnwrap()
            )
            val orderedPhotos = ArrayList(offlinePhotos.sortedByDescending { it.createdOn })
            val wrappedLocalPhotos = ChecklistPhotosResponse(
                jobChecklistPhotosResponse = orderedPhotos
            )
            checkListItemsResponseState.postValue(FetchState.Success(wrappedLocalPhotos))
        }
    }

    override fun getPhotos(
        viewModelScope: CoroutineScope,
        jobId: Int,
        templateId: Int,
        performedBy: Int,
        isRefresh: Boolean,
        classTypeId: Int
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler(isEventCall = false)) {
            var localPhotos =
                checklistRepository.getLocalPhotosByJobId(jobId = jobId, templateId = templateId)

            if (isRefresh || localPhotos.isEmpty()) {
                if (isConnectionOn(context = context)) {
                    val response = async(contextProvider.io) {
                        checklistRepository.getPhotos(jobId, templateId, performedBy)
                    }.awaitForResult()

                    response.onSuccessResult { checkListPhotoResponse ->
                        val mergedPhotos = ArrayList<CheckListPhoto>()
                        val onlinePhotos =
                            checkListPhotoResponse.data?.jobChecklistPhotosResponse?.filter { it.identifier.isNotBlank() }
                        if (onlinePhotos != null) {
                            onlinePhotos.forEach {
                                it.isSync = true
                                it.checklistClassTypeID = classTypeId
                            }

                            val onlinePhotosMap = onlinePhotos.associateBy { it.identifier }
                            mergedPhotos.addAll(onlinePhotos)

                            localPhotos.forEach { localPhoto ->
                                if (!onlinePhotosMap.containsKey(localPhoto.identifier)) {
                                    mergedPhotos.add(localPhoto)
                                }
                            }
                            viewModelScope.launch(contextProvider.io) {
                                checklistRepository.savePhotosToLocal(photos = mergedPhotos)
                                delay(1000)
                                localPhotos = checklistRepository.getLocalPhotosByJobId(
                                    jobId = jobId, templateId = templateId
                                )
                                val orderedPhotos =
                                    ArrayList(localPhotos.sortedByDescending { it.createdOn })
                                val wrappedLocalPhotos = ChecklistPhotosResponse(
                                    jobChecklistPhotosResponse = orderedPhotos
                                )
                                checkListItemsResponseState.postValue(
                                    FetchState.Success(
                                        wrappedLocalPhotos
                                    )
                                )
                            }
                        } else {
                            val wrappedLocalPhotos = ChecklistPhotosResponse(
                                jobChecklistPhotosResponse = localPhotos
                            )
                            checkListItemsResponseState.postValue(
                                FetchState.Success(
                                    wrappedLocalPhotos
                                )
                            )
                        }
                    }.onFailureResult { errorResponse ->
                        if (localPhotos.isNotEmpty()) {
                            val orderedPhotos = ArrayList(localPhotos.sortedByDescending { it.createdOn })
                            val wrappedLocalPhotos = ChecklistPhotosResponse(
                                jobChecklistPhotosResponse = orderedPhotos
                            )
                            checkListItemsResponseState.postValue(FetchState.Success(wrappedLocalPhotos))
                        } else {
                            checkListItemsResponseState.postValue(FetchState.Failure(errorResponse))
                        }
                    }
                } else {
                    val wrappedLocalPhotos = ChecklistPhotosResponse(
                        jobChecklistPhotosResponse = localPhotos
                    )
                    checkListItemsResponseState.postValue(FetchState.Success(wrappedLocalPhotos))
                }

            } else {
                val orderedPhotos = ArrayList(localPhotos.sortedByDescending { it.createdOn })
                val wrappedLocalPhotos = ChecklistPhotosResponse(
                    jobChecklistPhotosResponse = orderedPhotos
                )
                checkListItemsResponseState.postValue(FetchState.Success(wrappedLocalPhotos))
            }
        }
    }

    override fun getLocalDeletedPhotos(
        viewModelScope: CoroutineScope,
        jobId: Int,
        templateId: Int,
        performedBy: Int,
        classTypeId: Int
    ) {
        viewModelScope.launch(contextProvider.io) {
            val localDeletedPhotos =
                checklistRepository.getLocallayDeletedPhotosByJobIdAndTemplateId(jobId, templateId)

            val orderedPhotos = ArrayList(localDeletedPhotos.sortedByDescending { it.createdOn })

            val wrappedPhotos = ChecklistPhotosResponse(
                jobChecklistPhotosResponse = orderedPhotos
            )

            localDeletedPhotosResponseState.postValue(FetchState.Success(wrappedPhotos))
        }
    }


    override fun updateSelfieTime(
        viewModelScope: CoroutineScope, jobId: Int, time: String, selfieTypeId: Int
    ) {
        viewModelScope.launch(contextProvider.io) {
            appDatabase.checkListDao()
                .updateSelfieTime(jobId = jobId, selfieTime = time, selfieTypeId = selfieTypeId)
            selfieUpdateLiveData.postValue(selfieTypeId to time)
        }
    }

    override fun updateIsCheckedStatus(
        viewModelScope: CoroutineScope,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        isChecked: Boolean
    ) {
        viewModelScope.launch(contextProvider.io) {
            appDatabase.checkListDao().updateIsChecked(
                jobId = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = isChecked
            )
        }
    }

    override fun updateUploadedCount(
        viewModelScope: CoroutineScope,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        uploadedCount: Int
    ) {
        viewModelScope.launch(contextProvider.io + exceptionHandler()) {
            appDatabase.checkListDao().updateUploadedCount(
                jobId = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                uploadedCount = uploadedCount
            )
        }
    }


    override fun getAllOfflinePhotos(callback: SyncCallback, coroutineScope: CoroutineScope) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            val offlinePhotosList = appDatabase.checkListPhotoDao().getAllOfflinePhotosList()
                .safeCast<ArrayList<CheckListPhoto>>() ?: arrayListOf()
            if (offlinePhotosList.isNotEmpty()) {
                val firstItem = offlinePhotosList.first()
                val fileBase64 = when (firstItem.fileExtension.safeUnwrap()) {
                    Utils.PDF_DOC -> {
                        try {
                            val pdfFile = File(firstItem.photoPath.safeUnwrap())
                            if (pdfFile.exists()) {
                                val pdfBytes = pdfFile.readBytes()
                                Base64.encodeToString(pdfBytes, Base64.NO_WRAP)
                            } else ""
                        } catch (e: Exception) {
                            e.printStackTrace()
                            ""
                        }
                    }

                    else -> mergeBase64Parts(
                        part1 = firstItem.photoBase64,
                        part2 = firstItem.photoBase64Part2,
                        part3 = firstItem.photoBase64Part3
                    )
                }
                uploadCheckListPhotosForSync(
                    identifier = firstItem.identifier,
                    offlinePhotosList = offlinePhotosList,
                    checklistPhotosRequest = ChecklistPhotosRequest(
                        jobID = firstItem.jobID.safeUnwrap(),
                        checklistClassTypeID = firstItem.checklistClassTypeID.safeUnwrap(),
                        performedByID = firstItem.createdByID,
                        photo = arrayListOf(
                            Photo(
                                fileExtension = firstItem.fileExtension.safeUnwrap(),
                                photoBase64 = fileBase64,
                                photoCaptureTime = firstItem.photoCaptureTime,
                                scannedCode = firstItem.scannedCode,
                                latitude = firstItem.latitude,
                                longitude = firstItem.longitude,
                                isDeleted = firstItem.isDeleted,
                                timestamp = firstItem.timestamp,
                                identifier = firstItem.identifier,
                                source = firstItem.source,
                                ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                                userDeviceID = callback.context.getAndroidId(),
                                uploadTypeId = firstItem.uploadTypeId.safeUnwrap(),
                                appVersion = BuildConfig.VERSION_NAME,
                                isOnlineCapture = firstItem.isOnlineCapture.safeUnwrap()

                            )
                        ),
                        jobVisitID = 0,
                        jobChecklistTemplateItemID = firstItem.jobChecklistTemplateItemID,
                        uploadTime = currentTimeMillis().getCurrentDateTime().safeUnwrap(),
                        appVersion = BuildConfig.VERSION_NAME
                    ),
                    callback = callback,
                    apiCallJobs = apiCallJobs,
                    coroutineScope = coroutineScope
                )
            } else {
                getUnsyncedSignaturesForAllJobs(
                    callback = callback, coroutineScope = coroutineScope
                )
            }
        }
    }

    override suspend fun getUnsyncedSignaturesForAllJobs(
        callback: SyncCallback, coroutineScope: CoroutineScope
    ) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            val unsyncedSignaturesOfAllJobs =
                appDatabase.signatureDao().getUnsyncedSignaturesOfAllJobs()
                    .safeCast<ArrayList<Signature>>() ?: arrayListOf()
            if (unsyncedSignaturesOfAllJobs.isNotEmpty()) {
                sendSignatureRequestForSync(
                    unsyncedSignaturesList = unsyncedSignaturesOfAllJobs,
                    callback = callback,
                    coroutineScope = coroutineScope
                )
            } else {
                getAllDataInQueueJobs(callback = callback, coroutineScope = coroutineScope)
            }
        }
    }

    private fun uploadSignaturesForSync(
        checklistPhotosRequest: ChecklistPhotosRequest,
        unsyncedSignaturesList: ArrayList<Signature>,
        apiCallJobs: MutableList<Job>,
        callback: SyncCallback,
        identifier: String,
        coroutineScope: CoroutineScope
    ) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                checklistRepository.postChecklistPhotos(
                    checklistPhotosRequest = checklistPhotosRequest, identifier = identifier
                )
            }.awaitForResult(callback = callback).onSuccessResult { response ->
                if (response.isSucceeded) {
                    val checklistPhoto =
                        response.safeCast<SuccessResponse<ArrayList<CheckListPhoto>>>()
                    if (checklistPhoto != null && !checklistPhoto.data.isNullOrEmpty()) {
                        if (unsyncedSignaturesList.isNotEmpty()) {
                            val signatureTypeID = unsyncedSignaturesList[0].signatureTypeID
                            checklistPhoto.data[0].photoURL?.let { photoUrl ->
                                coroutineScope.launch(contextProvider.io + exceptionHandler()) {
                                    saveSignatureRequestForSync(
                                        signatureTypeId = signatureTypeID,
                                        jobId = unsyncedSignaturesList[0].jobID,
                                        jobChecklistTemplateItemID = unsyncedSignaturesList[0].jobChecklistTemplateItemID,
                                        signatureURL = photoUrl,
                                        signatureBase64 = unsyncedSignaturesList[0].signatureBase64,
                                        isSync = true,
                                        isEmployee = unsyncedSignaturesList[0].isEmployee,
                                        isGridConnected = unsyncedSignaturesList[0].is_Grid_Connected,
                                        isDesignModified = unsyncedSignaturesList[0].is_Design_Modified,
                                        isThirdGroup = unsyncedSignaturesList[0].is_Third_Group,
                                        gridConnectionTypeId = unsyncedSignaturesList[0].gridConnectionTypeId,
                                        latitude = unsyncedSignaturesList[0].latitude,
                                        longitude = unsyncedSignaturesList[0].longitude,
                                        photoCaptureTime = unsyncedSignaturesList[0].photoCaptureTime,
                                        isGpsAvailable = unsyncedSignaturesList[0].isGPSLOCAvailable,
                                        isOTPVerified = unsyncedSignaturesList[0].isOTPVerified,
                                        isSignatureCaptured = unsyncedSignaturesList[0].isSignatureCaptured,
                                        identifier = unsyncedSignaturesList[0].identifier.safeUnwrap(),
                                        signatureSelfie = unsyncedSignaturesList[0].signatureSelfie.safeUnwrap(),
                                        isOnlineCapture = unsyncedSignaturesList[0].isOnlineCapture.safeUnwrap(),
                                        coroutineScope = coroutineScope,
                                    )
                                    delay(1000)
                                    unsyncedSignaturesList.removeAt(0)
                                    delay(1000)
                                    // Check for more signatures
                                    if (unsyncedSignaturesList.isNotEmpty()) {
                                        sendSignatureRequestForSync(
                                            unsyncedSignaturesList = unsyncedSignaturesList,
                                            callback = callback,
                                            coroutineScope = coroutineScope
                                        )
                                    } else {
                                        getAllDataInQueueJobs(
                                            callback = callback, coroutineScope = coroutineScope
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        getAllDataInQueueJobs(callback = callback, coroutineScope = coroutineScope)
                    }
                } else {
                    when (response.statusCode) {
                        StatusCodesEnum.NOT_ALLOWED_TO_UPLOAD.value -> sendSignatureRequestForSync(
                            unsyncedSignaturesList = unsyncedSignaturesList,
                            callback = callback,
                            coroutineScope = coroutineScope
                        )

                        else -> {
                            sendSignatureRequestForSync(
                                unsyncedSignaturesList = unsyncedSignaturesList,
                                callback = callback,
                                coroutineScope = coroutineScope
                            )
                        }
                    }
                }
            }.onFailureResult {
                getAllDataInQueueJobs(callback = callback, coroutineScope = coroutineScope)
            }
        }.also { apiCallJobs.add(it) }
    }

    private fun saveSignatureRequestForSync(
        signatureURL: String,
        signatureBase64: String?,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        signatureTypeId: Int,
        isSync: Boolean,
        isDesignModified: Boolean?,
        isGridConnected: Boolean?,
        isThirdGroup: Boolean?,
        gridConnectionTypeId: Int,
        isEmployee: Boolean?,
        latitude: String?,
        longitude: String?,
        photoCaptureTime: String?,
        isGpsAvailable: Boolean,
        isOTPVerified: Boolean,
        isSignatureCaptured: Boolean,
        isOnlineCapture: Boolean,
        identifier: String,
        coroutineScope: CoroutineScope,
        signatureSelfie: String
    ) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            val existingSignature = appDatabase.signatureDao().getSignature(
                jobID = jobId,
                signatureTypeID = signatureTypeId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID
            )
            val updatedSignatureBase64 = when {
                signatureBase64?.isNotEmpty() == true -> signatureBase64
                existingSignature?.signatureBase64?.isBase64Image() == true -> existingSignature.signatureBase64
                else -> ""
            }

            appDatabase.signatureDao().saveSignatureRequest(
                signatureURL = signatureURL,
                signatureBase64 = updatedSignatureBase64,
                jobId = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                signatureTypeId = signatureTypeId,
                isSync = isSync,
                isEmployee = isEmployee,
                isGridConnected = isGridConnected,
                isDesignModified = isDesignModified,
                isThirdGroup = isThirdGroup,
                gridConnectionTypeId = gridConnectionTypeId,
                latitude = latitude.safeUnwrap(),
                longitude = longitude.toString(),
                photoCaptureTime = photoCaptureTime.safeUnwrap(),
                identifier = identifier,
                source = Keys.PLATFORM_ANDROID,
                isOTPVerified = isOTPVerified,
                signatureSelfie = signatureSelfie,
                isOnlineCapture = isOnlineCapture.safeUnwrap()
            )
            appDatabase.signatureDao().updateInfo(
                jobID = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                signatureTypeID = signatureTypeId,
                isGpsAvaliable = isGpsAvailable,
                isOTPVerified = isOTPVerified,
                isSignatureCaptured = isSignatureCaptured
            )
        }
    }

    private fun sendSignatureRequestForSync(
        unsyncedSignaturesList: ArrayList<Signature>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    ) {
        val firstItemSignature = unsyncedSignaturesList.first()
        signatureDetailsRequestForSync(
            callback = callback,
            coroutineScope = coroutineScope,
            unsyncedSignaturesList = unsyncedSignaturesList,
            performedById = callback.userId,
            jobId = firstItemSignature.jobID,
            signatureImage = firstItemSignature.signatureBase64,
            signatureTypeId = firstItemSignature.signatureTypeID,
            signatureTypeUserId = firstItemSignature.signatureTypeUserID,
            signatureTypePhoneNo = firstItemSignature.mobileNumber.safeUnwrap(),
            isEmployee = firstItemSignature.isEmployee.safeUnwrap(),
            isGridConnected = firstItemSignature.is_Grid_Connected.safeUnwrap(),
            isDesignModified = firstItemSignature.is_Design_Modified.safeUnwrap(),
            isThirdGroup = firstItemSignature.is_Third_Group.safeUnwrap(),
            gridTypeId = firstItemSignature.gridConnectionTypeId.safeUnwrap(),
            latitude = firstItemSignature.latitude.safeUnwrap(),
            longitude = firstItemSignature.longitude.safeUnwrap(),
            photoCaptureTime = firstItemSignature.photoCaptureTime.safeUnwrap(),
            jobChecklistTemplateItemID = firstItemSignature.jobChecklistTemplateItemID,
            isOTPVerified = firstItemSignature.isOTPVerified.safeUnwrap(),
            signatureSelfie = firstItemSignature.signatureSelfie.safeUnwrap(),
            identifier = firstItemSignature.identifier.safeUnwrap(),
            isOnlineCapture = firstItemSignature.isOnlineCapture.safeUnwrap()
        )
    }

    private fun signatureDetailsRequestForSync(
        callback: SyncCallback,
        coroutineScope: CoroutineScope,
        unsyncedSignaturesList: ArrayList<Signature>,
        performedById: Int,
        jobId: Int,
        signatureImage: String?,
        signatureTypeId: Int,
        signatureTypeUserId: Int,
        signatureTypePhoneNo: String,
        isEmployee: Boolean,
        isGridConnected: Boolean,
        isDesignModified: Boolean,
        isThirdGroup: Boolean,
        gridTypeId: Int,
        photoCaptureTime: String,
        latitude: String,
        longitude: String,
        jobChecklistTemplateItemID: Int,
        isOTPVerified: Boolean,
        signatureSelfie: String?,
        identifier: String,
        isOnlineCapture: Boolean
    ) {
        val signaturePhotosList: ArrayList<Photo> = arrayListOf()
        signaturePhotosList.clear()
        signaturePhotosList.add(
            Photo(
                photoBase64 = signatureImage.safeUnwrap(),
                fileExtension = Utils.JPEG_IMAGE,
                photoCaptureTime = photoCaptureTime,
                latitude = latitude,
                longitude = longitude,
                source = Keys.PLATFORM_ANDROID,
                identifier = String.identifier(),
                ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                userDeviceID = callback.context.getAndroidId(),
                signatureSelfie = signatureSelfie,
                isOTPVerified = isOTPVerified,
                appVersion = BuildConfig.VERSION_NAME,
                isOnlineCapture = isOnlineCapture

            )
        )
        uploadSignaturesForSync(
            callback = callback,
            coroutineScope = coroutineScope,
            unsyncedSignaturesList = unsyncedSignaturesList,
            checklistPhotosRequest = ChecklistPhotosRequest(
                signatureTypeUserID = signatureTypeUserId,
                jobID = jobId,
                signatureTypeID = signatureTypeId,
                checklistClassTypeID = ChecklistKeys.SIGNATURE_CLASS_TYPE.value,
                performedByID = performedById,
                photo = signaturePhotosList,
                jobVisitID = 0,
                signatureTypePhoneNo = signatureTypePhoneNo,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                uploadTime = currentTimeMillis().getCurrentDateTime().safeUnwrap(),
                isEmployee = isEmployee,
                is_Grid_Connected = isGridConnected,
                is_Design_Modified = isDesignModified,
                is_Third_Group = isThirdGroup,
                gridConnectionTypeId = gridTypeId,
                appVersion = BuildConfig.VERSION_NAME
            ),
            identifier = identifier,
            apiCallJobs = apiCallJobs
        )
    }


    private fun stopService(callback: SyncCallback) {
        cancelAllServiceJobs()
        callback.onSyncFinished()
    }

    override fun updateVisitStatusForService(
        callback: SyncCallback,
        coroutineScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        jobsList: MutableList<JobsListResponse>,
        visitStatusRequest: VisitStatusRequest,
    ) {
        coroutineScope.launch(contextProvider.io + exceptionHandler()) {
            async(contextProvider.io) {
                jobDetailRepository.updateVisitStatus(
                    visitStatusRequest = visitStatusRequest
                )
            }.awaitForResult(callback = callback).onSuccessResult { response ->
                if (response.isSucceeded && response.statusCode == 200) {
                    jobDetailRepository.updateIsFinalizedStatus(
                        jobId = jobsList[0].jobId, isSync = true
                    )
                    updateVisitStatus.postValue(true)
                    updateJobsStatus(
                        jobsList = jobsList, callback = callback, coroutineScope = coroutineScope
                    )

                } else {
                    updateJobsStatus(
                        jobsList = jobsList, callback = callback, coroutineScope = coroutineScope
                    )
                }


            }.onFailureResult {
                updateJobsStatus(
                    jobsList = jobsList, callback = callback, coroutineScope = coroutineScope
                )
            }
        }.also { apiCallJobs.add(it) }
    }

    private fun updateJobsStatus(
        jobsList: MutableList<JobsListResponse>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope,
    ) {
        jobsList.removeAt(0)
        if (jobsList.isNotEmpty()) {
            updateVisitStatusForService(
                callback = callback,
                coroutineScope = coroutineScope,
                jobsList = jobsList,
                visitStatusRequest = VisitStatusRequest(
                    jobId = jobsList[0].jobId.safeUnwrap(),
                    visitId = jobsList[0].jobVisitId.safeUnwrap(),
                    performedBy = jobsList[0].userId.safeUnwrap(),
                    visitStatusId = jobsList[0].visitStatusId.safeUnwrap()
                ),
                apiCallJobs = apiCallJobs
            )
        } else {
            stopService(callback = callback)

        }

    }

    private fun getAllDataInQueueJobs(callback: SyncCallback, coroutineScope: CoroutineScope) {
        val jobsList = appDatabase.jobsListDao().getAllLocallyFinalizedJobs().toMutableList()
        if (jobsList.isNotEmpty()) {
            updateVisitStatusForService(
                callback = callback,
                coroutineScope = coroutineScope,
                jobsList = jobsList,
                visitStatusRequest = VisitStatusRequest(
                    jobId = jobsList[0].jobId.safeUnwrap(),
                    visitId = jobsList[0].jobVisitId.safeUnwrap(),
                    performedBy = jobsList[0].userId.safeUnwrap(),
                    visitStatusId = jobsList[0].visitStatusId.safeUnwrap()
                ),
                apiCallJobs = apiCallJobs
            )
        } else {
            stopService(callback = callback)
        }
    }

    override fun updateIsDeletedStatusByIdentifier(identifier: String, templateId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            appDatabase.checkListPhotoDao()
                .updateIsDeletedStatusByIdentifier(identifier, templateId)
        }
    }


    override val uploadItemResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "uploadItemResponseState")

    override val updateIsCheckedResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "updateIsCheckedResponseState")

    override val uploadItemResponseStateForSync: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "uploadItemResponseStateForSync")

    override val uploadItemResponseStateForJobCompletion: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "uploadItemResponseStateForJobCompletion")

    override val deleteCheckListPhotosResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "deleteCheckListPhotosResponseState")

    private val _deleteCheckListPhotosResponseStateForSync = MutableSharedFlow<FetchState>()
    override val deleteCheckListPhotosResponseStateForSync: SharedFlow<FetchState> =
        _deleteCheckListPhotosResponseStateForSync

    override val deleteCheckListPhotosResponseStateForJobCompletion: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "deleteCheckListPhotosResponseStateForJobCompletion")

    override val downloadResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "downloadResponseState")

    override val offlinePhotosResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "offlinePhotosResponseState")

    override val allOfflinePhotosResponseStateForSync: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "allOfflinePhotosResponseStateForSync")

    override val getClassTypeIdAndTemplateItemIdResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "getClassTypeIdAndTemplateItemIdResponseState")

    override val checkListItemsResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "checkListItemsResponseState")

    override val localDeletedPhotosResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "localDeletedPhotosResponseState")

    override val updateUploadedCountResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "updateUploadedCountResponseState")

    override val offlineSignaturesForSingleJobResponseState: SingleLiveEvent<FetchState>
        get() = liveEventMap.getLiveEvent(key = "offlineSignaturesForSingleJobResponseState")
    override val selfieUpdateLiveData: SingleLiveEvent<Pair<Int, String>>
        get() = liveEventMap.getLiveEvent(key = "selfieUpdateLiveData")

}
