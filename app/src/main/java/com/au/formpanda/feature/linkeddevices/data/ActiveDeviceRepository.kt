/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.data

import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface ActiveDeviceRepository {
    suspend fun getDevices():Response<SuccessResponse<List<ActiveDeviceResponse>>>
    fun saveDevicesLocally(activeDeviceResponse: List<ActiveDeviceResponse>)
    fun getLocalDevices(): List<ActiveDeviceResponse>
    fun deleteDevices()
    fun deleteByDeviceId(deviceId: String)
}