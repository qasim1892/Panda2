/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data

import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.joboverview.data.model.VisitStatusRequest
import com.au.formpanda.feature.requirements.data.model.ChecklistPhotosRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DownloadZipRequest
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.service.SyncCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow

interface ReqsPhotosDelegate {
    val uploadItemResponseState: SingleLiveEvent<FetchState>
    val uploadItemResponseStateForSync: SingleLiveEvent<FetchState>
    val uploadItemResponseStateForJobCompletion: SingleLiveEvent<FetchState>
    val deleteCheckListPhotosResponseState: SingleLiveEvent<FetchState>
    val deleteCheckListPhotosResponseStateForJobCompletion: SingleLiveEvent<FetchState>
    val downloadResponseState: SingleLiveEvent<FetchState>
    val offlinePhotosResponseState: SingleLiveEvent<FetchState>
    val allOfflinePhotosResponseStateForSync: SingleLiveEvent<FetchState>
    val getClassTypeIdAndTemplateItemIdResponseState: SingleLiveEvent<FetchState>
    val checkListItemsResponseState: SingleLiveEvent<FetchState>
    val localDeletedPhotosResponseState: SingleLiveEvent<FetchState>
    val updateIsCheckedResponseState: SingleLiveEvent<FetchState>
    val updateUploadedCountResponseState: SingleLiveEvent<FetchState>
    val offlineSignaturesForSingleJobResponseState: SingleLiveEvent<FetchState>
    val updateVisitStatus: SingleLiveEvent<Boolean>
    val deleteCheckListPhotosResponseStateForSync: SharedFlow<FetchState>
    val selfieUpdateLiveData: SingleLiveEvent<Pair<Int, String>>

    fun cancelAllServiceJobs()

    fun uploadCheckListPhotosForSync(
        offlinePhotosList: ArrayList<CheckListPhoto>,
        checklistPhotosRequest: ChecklistPhotosRequest,
        identifier: String,
        apiCallJobs: MutableList<Job>,
        callback: SyncCallback,
        coroutineScope: CoroutineScope
    )


    fun deleteCheckListPhotosForSync(
        coroutineScope: CoroutineScope,
        callback: SyncCallback,
        apiCallJobs: MutableList<Job>,
        deleteChecklistRequest: DeleteRequest
    )

    fun downloadZip(
        viewModelScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        downloadZipRequest: DownloadZipRequest
    )

    fun saveSignatureRequest(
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
        isOnlineCapture: Boolean?,
    )


    fun getOfflinePhotos(
        viewModelScope: CoroutineScope, jobId: Int, templateId: Int
    )

    fun getActivePhotos(
        viewModelScope: CoroutineScope, jobId: Int, templateId: Int, identifier: String?
    )

    fun getPhotos(
        viewModelScope: CoroutineScope,
        jobId: Int,
        templateId: Int,
        performedBy: Int,
        isRefresh: Boolean,
        classTypeId: Int
    )

    fun getLocalDeletedPhotos(
        viewModelScope: CoroutineScope,
        jobId: Int,
        templateId: Int,
        performedBy: Int,
        classTypeId: Int
    )

    fun updateSelfieTime(
        viewModelScope: CoroutineScope, jobId: Int, time: String, selfieTypeId: Int
    )

    fun updateIsCheckedStatus(
        viewModelScope: CoroutineScope,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        isChecked: Boolean
    )

    fun updateUploadedCount(
        viewModelScope: CoroutineScope,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        uploadedCount: Int
    )

    fun getAllOfflinePhotos(callback: SyncCallback, coroutineScope: CoroutineScope)

    suspend fun getUnsyncedSignaturesForAllJobs(
        callback: SyncCallback, coroutineScope: CoroutineScope
    )

    fun updateVisitStatusForService(
        callback: SyncCallback,
        coroutineScope: CoroutineScope,
        apiCallJobs: MutableList<Job>,
        jobsList: MutableList<JobsListResponse>,
        visitStatusRequest: VisitStatusRequest
    )

    fun updateIsDeletedStatusByIdentifier(identifier: String, templateId: Int)

}