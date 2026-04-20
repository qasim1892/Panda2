/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.joboverview.data.UpdateVisitDelegate
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.requirements.data.ReqsRepository
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.requirements.presentation.model.SelfieTimes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReqsViewModel @Inject constructor(
    private val checklistRepository: ReqsRepository,
    private val checklistPhotosDelegate: ReqsPhotosDelegate,
    private val updateVisitDelegate: UpdateVisitDelegate,
    private val jobsListDelegate: JobsListDelegate
) : BaseViewModel(), ReqsPhotosDelegate by checklistPhotosDelegate,
    UpdateVisitDelegate by updateVisitDelegate, JobsListDelegate by jobsListDelegate {

    val checkListResponseState = SingleLiveEvent<FetchState>()
    val localSelfieTime = SingleLiveEvent<SelfieTimes?>()

    fun getCheckList(jobId: Int, jobVisitId: Int, isRefresh: Boolean) {
        ioJob {
            val existingLocalChecklist = checklistRepository.getChecklistFromLocal(jobId)
            // When NOT refreshing, and we already have local data, just use it (offline-first)
            if (!isRefresh && existingLocalChecklist.isNotEmpty()) {
                checkListResponseState.postValue(
                    FetchState.Success(existingLocalChecklist.sortedBy { it.displayOrder })
                )
                return@ioJob
            }

            if (isRefresh) {
                checklistRepository.clearReqItems(jobId = jobId)
            }

            doNetworkCallAsync {
                checklistRepository.getChecklist(jobId = jobId, jobVisitId = jobVisitId)
            }.awaitForResult().onSuccessResult { checkListResponse ->
                if (checkListResponse.isSucceeded) {
                    val onlineChecklist = checkListResponse.data.safeCast<List<ReqResponse>>()

                    // Merge local selfie times into server data
                    val mergedChecklist = onlineChecklist?.map { serverItem ->
                        val localItem = existingLocalChecklist.firstOrNull {
                            it.jobChecklistTemplateItemID == serverItem.jobChecklistTemplateItemID
                        }

                        if (localItem != null) {
                            serverItem.copy(
                                firstSelfieTime = localItem.firstSelfieTime
                                    ?: serverItem.firstSelfieTime,
                                secondSelfieTime = localItem.secondSelfieTime
                                    ?: serverItem.secondSelfieTime
                            )
                        } else {
                            serverItem
                        }
                    }.orEmpty()

                    val sortedChecklist = mergedChecklist.sortedBy { it.displayOrder }
                    checkListResponseState.postValue(FetchState.Success(sortedChecklist))
                    checklistRepository.saveChecklistToLocal(photoschecklist = sortedChecklist)
                } else {
                    FetchState.Success(existingLocalChecklist.sortedBy { it.displayOrder })
                }
            }.onFailureResult { errorResponse ->
                checkListResponseState.postValue(FetchState.Failure(errorResponse))
            }
        }
    }

    fun savePhotoToLocal(photo: CheckListPhoto) {
        ioJob {
            checklistRepository.savePhotoToLocal(photo = photo)
        }
    }

    fun deleteExistingSelfies(photo: CheckListPhoto, jobId: Int, templateId: Int) {
        ioJob {
            checklistRepository.deleteExistingSelfies(
                newPhoto = photo,
                jobId = jobId,
                templateId = templateId,
            )
        }
    }

    fun deleteSyncedSelfies(identifier: String?, jobChecklistTemplateItemID: Int, jobId: Int) {
        ioJob {
            checklistRepository.deleteSyncedPhotosByIdentifier(
                identifier = identifier,
                jobId = jobId,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            )
        }
    }

    fun fetchLocalSelfieTimes(jobId: Int, firstTemplateId: Int, secondTemplateId: Int) {
        ioJob {
            val firstSelfieTime =
                checklistRepository.getLocalSelfieTime(jobId, firstTemplateId, selfieTypeId = 1)
            val secondSelfieTime =
                checklistRepository.getLocalSelfieTime(jobId, secondTemplateId, selfieTypeId = 2)
            localSelfieTime.postValue(
                SelfieTimes(
                    firstSelfieTime = firstSelfieTime, secondSelfieTime = secondSelfieTime
                )
            )
        }
    }

    suspend fun getPhotoCountLocallySuspend(jobId: Int, templateIds: List<Int>): List<Int> {
        return templateIds.map { templateId ->
            checklistRepository.getPhotoCountLocally(jobId, templateId).size
        }
    }

    suspend fun getUnsyncedPhotoCountLocallySuspend(jobId: Int, templateIds: List<Int>): List<Int> {
        return templateIds.map { templateId ->
            checklistRepository.getUnsyncedPhotoCountLocally(jobId, templateId).size
        }
    }

    suspend fun getUnsyncedSignatureCountLocallySuspend(jobId: Int, templateId: Int): Int {
        return checklistRepository.getUnsyncedSignatureCountLocally(jobId, templateId).size
    }

    suspend fun getSignatureCountLocallySuspend(jobId: Int, templateId: Int): Int {
        return checklistRepository.getSignatureCountLocally(jobId, templateId).size

    }

}