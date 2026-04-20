/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.profile.data.model.UpdateStatusRequest
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import com.au.formpanda.feature.profile.presentation.model.UploadDocumentResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface ProfileApiService {
    @GET("api/account/get/userprofile")
    suspend fun getProfile(): Response<SuccessResponse<ProfileResponse>>

    @GET("api/account/userDocumentStatus/{userTypeId}/{userId}/get")
    suspend fun getUserStatus(
        @Path("userId") userId: Int, @Path("userTypeId") userTypeId: Int
    ): Response<SuccessResponse<Any>>

    @POST("api/account/userStatus/update")
    suspend fun updateUserStatus(@Body updateStatusRequest: UpdateStatusRequest): Response<SuccessResponse<String>>

    @POST("api/user/document/upload")
    suspend fun uploadDocument(@Body uploadDocumentRequest: UploadDocumentRequest): Response<SuccessResponse<UploadDocumentResponse>>
}