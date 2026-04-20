/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data

import androidx.room.withTransaction
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.requirements.data.model.ChecklistPhotosRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DownloadZipRequest
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.network.apiservice.ChecklistApiService
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.enums.ChecklistKeys
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class ReqsRepositoryImpl @Inject constructor(
    private val checklistApiService: ChecklistApiService, private val appDatabase: AppDatabase
) : ReqsRepository {

    private val checkListPhotoDao = appDatabase.checkListPhotoDao()
    private val checkListDao = appDatabase.checkListDao()
    private val signatureDao = appDatabase.signatureDao()

    override suspend fun getChecklist(
        jobId: Int, jobVisitId: Int
    ): Response<SuccessResponse<List<ReqResponse>>> {
        return checklistApiService.getChecklist(
            jobId = jobId, jobVisitId = jobVisitId
        )
    }

    override suspend fun postChecklistPhotos(
        checklistPhotosRequest: ChecklistPhotosRequest, identifier: String
    ): Response<SuccessResponse<List<CheckListPhoto>>> {
        val response = checklistApiService.postPhotos(
            jobId = checklistPhotosRequest.jobID,
            template = checklistPhotosRequest.jobChecklistTemplateItemID,
            identifier = identifier,
            checklistRequestModel = checklistPhotosRequest
        )
        if (checklistPhotosRequest.checklistClassTypeID != ChecklistKeys.SIGNATURE_CLASS_TYPE.value) {
            response.body()?.data?.let {}
        }

        return response
    }

    override suspend fun getPhotos(
        jobId: Int, template: Int, performedBy: Int
    ): Response<SuccessResponse<ChecklistPhotosResponse>> {
        return checklistApiService.getPhotos(
            jobId = jobId, template = template, performedBy = performedBy
        )
    }

    override suspend fun deleteCheckListPhotos(
        deleteChecklistRequest: DeleteRequest
    ): Response<SuccessResponse<Any>> {
        return checklistApiService.deletePhotos(deleteChecklistRequest)

    }

    override suspend fun downloadZip(
        downloadZipRequest: DownloadZipRequest
    ): Response<ResponseBody> {
        return checklistApiService.downloadZip(downloadZipRequest = downloadZipRequest)
    }

    override suspend fun getLocalPhotosByJobId(
        jobId: Int, templateId: Int
    ): ArrayList<CheckListPhoto> {
        return ArrayList(
            checkListPhotoDao.getPhotosByJobIdAndTemplateId(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun getLocallayDeletedPhotosByJobIdAndTemplateId(
        jobId: Int, templateId: Int
    ): ArrayList<CheckListPhoto> {
        return ArrayList(
            checkListPhotoDao.getLocallayDeletedPhotosByJobIdAndTemplateId(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun getActivePhotos(
        jobId: Int, templateId: Int, identifier: String
    ): List<CheckListPhoto> {
        return checkListPhotoDao.getActivePhotos(
            jobId = jobId, templateId = templateId, identifier = identifier
        )
    }

    override suspend fun savePhotosToLocal(photos: List<CheckListPhoto>) {
        val photosToInsert = mutableListOf<CheckListPhoto>()
        val groupedPhotos = photos.groupBy { it.identifier }

        groupedPhotos.forEach { (identifier, photoList) ->
            if (identifier.isEmpty()) {
                photosToInsert.addAll(photoList)
            } else {
                val photoToSave = photoList.firstOrNull { it.isSync } ?: photoList.first()
                photosToInsert.add(photoToSave)
            }
        }

        checkListPhotoDao.insertCheckListPhotos(photos = photosToInsert)
    }


    override fun saveChecklistToLocal(photoschecklist: List<ReqResponse>) {
        appDatabase.checkListDao().saveChecklistToLocal(checklist = photoschecklist)
    }

    override suspend fun getChecklistFromLocal(jobId: Int): List<ReqResponse> {
        return ArrayList(checkListDao.getChecklistFromLocal(jobId = jobId))
    }

    override suspend fun savePhotoToLocal(photo: CheckListPhoto) {
        checkListPhotoDao.insertCheckListPhoto(photo = photo)
    }

    override suspend fun deleteExistingSelfies(
        newPhoto: CheckListPhoto, jobId: Int, templateId: Int
    ) {
        appDatabase.withTransaction {
            val existingPhotos = checkListPhotoDao.getPhotosByJobIdAndTemplateId(jobId, templateId)

            if (existingPhotos.isNotEmpty()) {
                existingPhotos.forEach { existingPhoto ->
                    checkListPhotoDao.updateIsDeletedStatusByIdentifier(
                        identifier = existingPhoto.identifier,
                        templateId = existingPhoto.jobChecklistTemplateItemID
                    )
                }
            }
            checkListPhotoDao.insertCheckListPhoto(photo = newPhoto)
        }
    }

    override suspend fun getLocalSelfieTime(
        jobId: Int, templateId: Int, selfieTypeId: Int?
    ): String? {
        return appDatabase.checkListDao().getLocalSelfieTime(
            jobId = jobId, templateId = templateId, selfieTypeId = selfieTypeId.safeUnwrap()
        )
    }

    override suspend fun getPhotoCountLocally(
        jobId: Int, templateId: Int
    ): List<Int> {
        return ArrayList(
            checkListPhotoDao.getPhotoCountLocally(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun getUnsyncedPhotoCountLocally(
        jobId: Int, templateId: Int
    ): List<Int> {
        return ArrayList(
            checkListPhotoDao.getUnsyncedPhotoCountLocally(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun getPhotoCount(
        jobId: Int, templateId: Int
    ): List<Int> {
        return checkListPhotoDao.getPhotosCount(jobId = jobId, templateId = templateId)
    }

    override suspend fun getUnsyncedSignatureCountLocally(
        jobId: Int, templateId: Int
    ): ArrayList<Signature> {
        return ArrayList(
            signatureDao.getUnsyncedSignatureCountLocally(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun getSignatureCountLocally(
        jobId: Int, templateId: Int
    ): List<Int> {
        return ArrayList(
            signatureDao.getSignatureCountLocally(
                jobId = jobId, templateId = templateId
            )
        )
    }

    override suspend fun deleteSyncedPhotosByIdentifier(
        identifier: String?, jobId: Int, jobChecklistTemplateItemID: Int
    ) {
        checkListPhotoDao.deleteSyncedPhoto(
            identifier = identifier,
            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            jobId = jobId
        )
    }

    override suspend fun clearReqItems(jobId: Int) {
        checkListDao.clearReqItems(jobId = jobId)
    }

}
