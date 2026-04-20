/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.data

import com.au.formpanda.feature.resources.data.model.ResourcePhotosRequest
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface ResourceRepository {
    suspend fun getReferencePhoto(jobId: Int): Response<SuccessResponse<List<ResourceResponse>>>
    suspend fun addReference(
        jobId: Int, refPhotoId: Int, referencePhotosRequest: ResourcePhotosRequest
    ): Response<SuccessResponse<ResourceResponse>>

    suspend fun getReferenceLocally(jobId: Int): List<ResourceResponse>?
    fun saveReference(referenceResponse: List<ResourceResponse>)

    fun deleteReference()

}