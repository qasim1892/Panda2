/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.signaturedetails.presentation.model.SignatureDetailResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SignatureDetailsApiService {
    @POST("job/{jobid}/visit/{jobvisitid}/jobchecklistitem/{jobChecklistTemplateItemID}/signaturesdetails/get")
    suspend fun getSignatureDetails(
        @Path("jobid") jobId: Int,
        @Path("jobvisitid") jobVisitId: Int,
        @Path("jobChecklistTemplateItemID") template: Int,
    ): Response<SuccessResponse<SignatureDetailResponse>>

    @GET("api/job/{jobId}/signature/email/requestto/{signatureTypeId}/{sendType}")
    suspend fun sendSignature(
        @Path("jobId") jobId: Int,
        @Path("signatureTypeId") signatureTypeId: Int,
        @Path("sendType") sendType: Int,
    ): Response<SuccessResponse<Any>>
}
