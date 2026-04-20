/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.network.apiservice.ActiveDeviceApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class ActiveDeviceRepositoryImpl @Inject constructor(
    private val appDatabase: AppDatabase, private val activeDeviceApiService: ActiveDeviceApiService
) : ActiveDeviceRepository {
    override suspend fun getDevices(): Response<SuccessResponse<List<ActiveDeviceResponse>>> {
        return activeDeviceApiService.getActiveDevices()
    }

    override fun saveDevicesLocally(activeDeviceResponse: List<ActiveDeviceResponse>) {
        appDatabase.linkedDevicesDao().saveDevicesLocally(deviceResponse = activeDeviceResponse)
    }

    override fun getLocalDevices(): List<ActiveDeviceResponse> {
        return appDatabase.linkedDevicesDao().getLocalDevices()
    }

    override fun deleteDevices() {
        appDatabase.linkedDevicesDao().clearLocalDevicesTable()
    }

    override fun deleteByDeviceId(deviceId: String) {
       appDatabase.linkedDevicesDao().clearLocalDeviceById(deviceId = deviceId)
    }
}