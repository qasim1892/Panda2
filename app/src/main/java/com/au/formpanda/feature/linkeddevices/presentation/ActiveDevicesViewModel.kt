/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.linkeddevices.data.ActiveDeviceRepository
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ActiveDevicesViewModel @Inject constructor(
    private val activeDeviceRepository: ActiveDeviceRepository,
) : BaseViewModel() {
    val devicesResponseState = SingleLiveEvent<FetchState>()
    fun getDevicesList(isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                activeDeviceRepository.deleteDevices()
            }
            val localDevicesResponse = activeDeviceRepository.getLocalDevices()
            if (localDevicesResponse.isNotEmpty()) {
                devicesResponseState.postValue(FetchState.Success(localDevicesResponse))
                return@ioJob
            }

            doNetworkCallAsync {
                activeDeviceRepository.getDevices()
            }.awaitForResult().onSuccessResult { deviceResponse ->
                if (deviceResponse.isSucceeded) {
                    val devicesResponse = deviceResponse.data.safeCast<List<ActiveDeviceResponse>>()
                    activeDeviceRepository.saveDevicesLocally(activeDeviceResponse = devicesResponse.safeUnwrap())
                    devicesResponseState.postValue(FetchState.Success(devicesResponse))
                }
            }.onFailureResult { errorResponse ->
                devicesResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun deleteDevices(device: String) {
        ioJob {
            activeDeviceRepository.deleteByDeviceId(deviceId = device)
        }
    }
}