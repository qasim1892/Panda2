/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.resources.data.model.ResourcePhotosRequest
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.network.apiservice.ReferenceApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class ResourceRepositoryImpl @Inject constructor(
    private val referenceApiService: ReferenceApiService, private val appDatabase: AppDatabase
) : ResourceRepository {
    override suspend fun getReferencePhoto(jobId: Int): Response<SuccessResponse<List<ResourceResponse>>> {
        return referenceApiService.getReference(jobId = jobId)
    }

    override suspend fun addReference(
        jobId: Int, refPhotoId: Int, referencePhotosRequest: ResourcePhotosRequest
    ): Response<SuccessResponse<ResourceResponse>> {
        return referenceApiService.addReference(
            jobId = jobId, refPhotoId = refPhotoId, referencePhotosRequest = referencePhotosRequest
        )
    }

    override suspend fun getReferenceLocally(jobId: Int): List<ResourceResponse>? {
        return appDatabase.referenceDao().getLocalReferenceByJobId(jobId = jobId)
    }

    override fun saveReference(referenceResponse: List<ResourceResponse>) {
        appDatabase.referenceDao().insert(referenceResponse = referenceResponse)
    }

    override fun deleteReference() {
        appDatabase.referenceDao().deleteReferencesTable()
    }
}