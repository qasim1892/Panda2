/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.signaturedetails.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.feature.signaturedetails.presentation.model.SignatureDetailResponse
import com.au.formpanda.network.apiservice.SignatureDetailsApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class SignatureDetailsRepositoryImpl @Inject constructor(
    private val signatureDetailsApiService: SignatureDetailsApiService,
    private val appDatabase: AppDatabase
) : SignatureDetailsRepository {

    override suspend fun getSignatureDetails(
        jobId: Int, jobVisitId: Int, jobCheckListTemplateId: Int
    ): Response<SuccessResponse<SignatureDetailResponse>> {
        return signatureDetailsApiService.getSignatureDetails(
            jobId = jobId, jobVisitId = jobVisitId, template = jobCheckListTemplateId
        )

    }

    override suspend fun getLocalSignaturesByJobId(
        jobId: Int, jobCheckListTemplateItemId: Int
    ): List<Signature> {
        return ArrayList(
            appDatabase.signatureDao().getSignaturesByJobDetails(
                jobId = jobId, jobCheckListTemplateItemId = jobCheckListTemplateItemId
            )
        )
    }

    override fun saveSignaturesToLocal(
        jobId: Int, jobChecklistTemplateItemId: Int, signatures: List<Signature>
    ) {
        appDatabase.signatureDao().insertSignaturesDetails(signaturesList = signatures)
    }

    override fun deleteSignaturesOfJob(jobId: Int, jobCheckListTemplateItemId: Int) {
        appDatabase.signatureDao().deleteSignaturesOfJob(
            jobId = jobId, jobChecklistTemplateItemID = jobCheckListTemplateItemId
        )
    }

    override suspend fun sendSignature(
        jobId: Int, signatureTypeId: Int, sendType: Int
    ): Response<SuccessResponse<Any>> {
        return signatureDetailsApiService.sendSignature(
            jobId = jobId, signatureTypeId = signatureTypeId, sendType = sendType
        )
    }

}