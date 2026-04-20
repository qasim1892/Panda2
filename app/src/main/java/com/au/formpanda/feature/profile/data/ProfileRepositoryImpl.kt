/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.profile.data.model.UpdateStatusRequest
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import com.au.formpanda.feature.profile.presentation.model.UploadDocumentResponse
import com.au.formpanda.network.apiservice.ProfileApiService
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import retrofit2.Response
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(private val profileApiService: ProfileApiService,private val appDatabase: AppDatabase) :
    ProfileRepository {
    override suspend fun getProfile(): Response<SuccessResponse<ProfileResponse>> {
        return profileApiService.getProfile()
    }

    override fun saveProfileLocally(profileResponse: ProfileResponse?) {
        profileResponse?.let { appDatabase.profileDao().saveProfileLocally(profileResponse = it) }
    }

    override fun getLocalProfiles():ProfileResponse? {
      return appDatabase.profileDao().getLocalProfiles()
    }

    override fun deleteProfile() {
      appDatabase.profileDao().clearLocalProfileTable()
    }

    override suspend fun updateUserStatus(statusRequest: UpdateStatusRequest): Response<SuccessResponse<String>> {
        return profileApiService.updateUserStatus(updateStatusRequest = statusRequest)
    }

    override suspend fun getUserStatus(userId: Int): Response<SuccessResponse<Any>> {
        return profileApiService.getUserStatus(userId = userId, userTypeId = Keys.ELECTRICIAN_ID)
    }

    override suspend fun uploadDocument(uploadDocumentRequest: UploadDocumentRequest): Response<SuccessResponse<UploadDocumentResponse>> {
        return profileApiService.uploadDocument(uploadDocumentRequest = uploadDocumentRequest)
    }
}