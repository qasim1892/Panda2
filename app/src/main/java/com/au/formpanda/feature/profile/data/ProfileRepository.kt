/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.data

import com.au.formpanda.feature.profile.data.model.UpdateStatusRequest
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import com.au.formpanda.feature.profile.presentation.model.UploadDocumentResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface ProfileRepository {
    suspend fun getProfile(): Response<SuccessResponse<ProfileResponse>>
    fun saveProfileLocally(profileResponse: ProfileResponse?)
    fun getLocalProfiles():ProfileResponse?
    fun deleteProfile()
    suspend fun updateUserStatus(statusRequest: UpdateStatusRequest): Response<SuccessResponse<String>>
    suspend fun getUserStatus(userId: Int): Response<SuccessResponse<Any>>
    suspend fun uploadDocument(uploadDocumentRequest: UploadDocumentRequest): Response<SuccessResponse<UploadDocumentResponse>>
}