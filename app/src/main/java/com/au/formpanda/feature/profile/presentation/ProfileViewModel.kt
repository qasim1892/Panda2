/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.presentation

import androidx.lifecycle.viewModelScope
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.profile.data.ProfileDelegate
import com.au.formpanda.feature.profile.data.ProfileRepository
import com.au.formpanda.feature.profile.data.model.UpdateStatusRequest
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository, profileDelegate: ProfileDelegate

) : BaseViewModel(), ProfileDelegate by profileDelegate {

    val profileResponseState = SingleLiveEvent<FetchState>()
    val updateStatusResponseState = SingleLiveEvent<FetchState>()
    val getStatusResponseState = SingleLiveEvent<FetchState>()

    fun getProfile(isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                repository.deleteProfile()
            }
            val localProfile = repository.getLocalProfiles()
            if (localProfile != null) {
                profileResponseState.postValue(FetchState.Success(localProfile))
                return@ioJob
            }

            doNetworkCallAsync {
                repository.getProfile()
            }.awaitForResult().onSuccessResult { response ->
                if (response.isSucceeded) {
                    val profileResponse = response.data.safeCast<ProfileResponse>()
                    profileResponseState.postValue(FetchState.Success(profileResponse))
                    repository.saveProfileLocally(profileResponse = profileResponse)
                }
            }.onFailureResult { errorResponse ->
                profileResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }

        }
    }

    fun setAccreditationNum(accNum: String?) {
        viewModelScope.launch {
            preferences.setAccreditationNumber(accNum = accNum)
        }
    }

    fun setProfileSignature(profileSignature: String?) {
        viewModelScope.launch {
            preferences.setProfileSignature(signature = profileSignature)
        }
    }

    fun updateUserStatus(statusRequest: UpdateStatusRequest) {
        ioJob {
            doNetworkCallAsync {
                repository.updateUserStatus(statusRequest = statusRequest)
            }.awaitForResult().onSuccessResult { statusResponse ->
                updateStatusResponseState.postValue(FetchState.Success(statusResponse))
            }.onFailureResult { errorResponse ->
                updateStatusResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun getUserStatus(userId: Int) {
        ioJob {
            doNetworkCallAsync {
                repository.getUserStatus(userId = userId)
            }.awaitForResult().onSuccessResult { statusResponse ->
                getStatusResponseState.postValue(FetchState.Success(statusResponse))
            }.onFailureResult { errorResponse ->
                getStatusResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }
}