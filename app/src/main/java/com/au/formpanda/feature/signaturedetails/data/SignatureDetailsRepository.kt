/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.signaturedetails.data

import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.feature.signaturedetails.presentation.model.SignatureDetailResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface SignatureDetailsRepository {
    suspend fun getSignatureDetails(
        jobId: Int, jobVisitId: Int, jobCheckListTemplateId: Int
    ): Response<SuccessResponse<SignatureDetailResponse>>

    suspend fun getLocalSignaturesByJobId(
        jobId: Int, jobCheckListTemplateItemId: Int
    ): List<Signature>

    fun saveSignaturesToLocal(
        jobId: Int, jobChecklistTemplateItemId: Int, signatures: List<Signature>
    )

    fun deleteSignaturesOfJob(jobId: Int, jobCheckListTemplateItemId: Int)

    suspend fun sendSignature(
        jobId: Int, signatureTypeId: Int, sendType: Int
    ): Response<SuccessResponse<Any>>

}