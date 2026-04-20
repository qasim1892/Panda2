/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.main.presentation

import androidx.lifecycle.viewModelScope
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.main.data.LocalDBDelegate
import com.au.formpanda.feature.main.data.MainRepository
import com.au.formpanda.feature.main.data.model.FcmTokenRequest
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val localDBDelegate: LocalDBDelegate,
    private val reqsPhotosDelegate: ReqsPhotosDelegate,
    private val mainRepository: MainRepository,
) : BaseViewModel(), LocalDBDelegate by localDBDelegate, ReqsPhotosDelegate by reqsPhotosDelegate {

    var isAboutLocationShown = false
    val fcmTokenResponseState = SingleLiveEvent<FetchState>()

    fun fcmTokenRequest(fcmTokenRequest: FcmTokenRequest) {
        ioJob {
            doNetworkCallAsync {
                mainRepository.fcmTokenRequest(fcmTokenRequest = fcmTokenRequest)
            }.awaitForResult().onSuccessResult { fcmResponse ->
                if (fcmResponse.isSucceeded) {
                    fcmTokenResponseState.postValue(FetchState.Success(fcmResponse))
                }
            }
        }
    }

    fun setAppUpdateDate(date: Long?) {
        viewModelScope.launch {
            preferences.setAppUpdateShownDate(date = date)
        }
    }

    fun setAppVersion(version: String?) {
        viewModelScope.launch {
            preferences.setStoredAppVersion(version = version)
        }
    }

    fun getAppVersion(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getStoredAppVersion().first().safeUnwrap()
        }
    }

    fun getAppUpdateDate(): Long {
        return runBlocking(Dispatchers.IO) {
            preferences.getAppUpdateShownDate().first().safeUnwrap()
        }
    }

    fun setFcmToken(token: String?) {
        viewModelScope.launch {
            preferences.setFcmToken(token = token)
        }
    }

    private fun getFcmToken(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getFcmToken().first().safeUnwrap()
        }
    }

    fun isNewToken(newToken: String): Boolean {
        val savedToken = getFcmToken()
        return savedToken.isEmpty() || savedToken != newToken
    }

}
