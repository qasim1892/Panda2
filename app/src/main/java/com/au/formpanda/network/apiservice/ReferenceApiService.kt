/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.resources.data.model.ResourcePhotosRequest
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface ReferenceApiService {
    @GET("/api/job/{jobID}/referencephoto/list")
    suspend fun getReference(@Path("jobID") jobId: Int): Response<SuccessResponse<List<ResourceResponse>>>

    @POST("/api/job/{jobID}/referencephoto/{refPhotoID}/save")
    suspend fun addReference(
        @Path("jobID") jobId: Int,
        @Path("refPhotoID") refPhotoId: Int, //to update
        @Body referencePhotosRequest: ResourcePhotosRequest
    ):Response<SuccessResponse<ResourceResponse>>
}