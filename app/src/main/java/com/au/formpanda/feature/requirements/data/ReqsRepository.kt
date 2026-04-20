/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data

import com.au.formpanda.feature.requirements.data.model.ChecklistPhotosRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DownloadZipRequest
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.requirements.presentation.model.GoogleTimeZoneResponse
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.network.response.SuccessResponse
import okhttp3.ResponseBody
import retrofit2.Response

interface ReqsRepository {
    suspend fun getChecklist(
        jobId: Int, jobVisitId: Int
    ): Response<SuccessResponse<List<ReqResponse>>>

    suspend fun postChecklistPhotos(checklistPhotosRequest: ChecklistPhotosRequest,identifier: String): Response<SuccessResponse<List<CheckListPhoto>>>
    suspend fun getPhotos(
        jobId: Int, template: Int, performedBy: Int
    ): Response<SuccessResponse<ChecklistPhotosResponse>>

    suspend fun deleteCheckListPhotos(deleteChecklistRequest: DeleteRequest): Response<SuccessResponse<Any>>
    suspend fun downloadZip(downloadZipRequest: DownloadZipRequest): Response<ResponseBody>
    suspend fun getLocalPhotosByJobId(jobId: Int, templateId: Int): ArrayList<CheckListPhoto>
    suspend fun getLocallayDeletedPhotosByJobIdAndTemplateId(
        jobId: Int, templateId: Int
    ): ArrayList<CheckListPhoto>

    suspend fun getActivePhotos(
        jobId: Int, templateId: Int, identifier: String
    ): List<CheckListPhoto>

    suspend fun savePhotosToLocal(photos: List<CheckListPhoto>)
    suspend fun savePhotoToLocal(photo: CheckListPhoto)
    fun saveChecklistToLocal(photoschecklist: List<ReqResponse>)
    suspend fun getChecklistFromLocal(jobId: Int): List<ReqResponse>
    suspend fun deleteExistingSelfies(newPhoto: CheckListPhoto, jobId: Int, templateId: Int)
    suspend fun getLocalSelfieTime(jobId: Int, templateId: Int, selfieTypeId: Int?): String?
    suspend fun getPhotoCountLocally(jobId: Int, templateId: Int): List<Int>
    suspend fun getUnsyncedPhotoCountLocally(jobId: Int, templateId: Int): List<Int>
    suspend fun getPhotoCount(jobId: Int, templateId: Int): List<Int>
    suspend fun getUnsyncedSignatureCountLocally(jobId: Int, templateId: Int): ArrayList<Signature>
    suspend fun getSignatureCountLocally(jobId: Int, templateId: Int): List<Int>
    suspend fun deleteSyncedPhotosByIdentifier(identifier: String?,jobId: Int,jobChecklistTemplateItemID: Int)
    suspend fun clearReqItems(jobId: Int)
}
