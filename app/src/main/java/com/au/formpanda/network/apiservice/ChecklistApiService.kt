/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.requirements.data.model.ChecklistPhotosRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DownloadZipRequest
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.starter.data.model.UploadRequestedPhotosModel
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.network.response.SuccessResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path


interface ChecklistApiService {

    @GET("job/{jobid}/visit/{jobVisitId}/checklistitems/Get")
    suspend fun getChecklist(
        @Path("jobid") jobId: Int, @Path("jobVisitId") jobVisitId: Int
    ): Response<SuccessResponse<List<ReqResponse>>>

    @POST("api/job/{jobID}/visit/checklistitem/{jobChecklistTemplateItemID}/identifier/{identifier}/upload")
    suspend fun postPhotos(
        @Path("jobID") jobId: Int,
        @Path("jobChecklistTemplateItemID") template: Int,
        @Path("identifier") identifier: String,
        @Body checklistRequestModel: ChecklistPhotosRequest
    ): Response<SuccessResponse<List<CheckListPhoto>>>

    @GET("api/job/{jobID}/jobchecklisttemplateitem/{jobChecklistTemplateItemID}/photos/{performedByID}")
    suspend fun getPhotos(
        @Path("jobID") jobId: Int,
        @Path("jobChecklistTemplateItemID") template: Int,
        @Path("performedByID") performedBy: Int
    ): Response<SuccessResponse<ChecklistPhotosResponse>>

    @PUT("api/job/defaultvisit/photos/delete")
    suspend fun deletePhotos(
        @Body deleteChecklistRequest: DeleteRequest
    ): Response<SuccessResponse<Any>>

    @Headers("Accept: application/zip")
    @POST("job/visit/checklistitems/photos/downloadzip")
    suspend fun downloadZip(
        @Body downloadZipRequest: DownloadZipRequest
    ): Response<ResponseBody>

    @GET("api/job/visit/checklistitem/identifier")
    suspend fun getIdentifier(
    ): Response<SuccessResponse<List<GetIdentifierResponse>>>

    @POST("api/job/{jobId}/visit/checklistitem/identifier/upload")
    suspend fun uploadRequestedPhoto(
        @Path("jobId") jobId: Int, @Body uploadRequestedPhotosModel: UploadRequestedPhotosModel
    ): Response<SuccessResponse<Any>>

}
