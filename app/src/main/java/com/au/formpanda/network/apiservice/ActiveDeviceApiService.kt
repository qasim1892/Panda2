/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import retrofit2.http.GET


fun interface ActiveDeviceApiService {
    @GET("api/auth/connecteddevices/list")
    suspend fun getActiveDevices(): Response<SuccessResponse<List<ActiveDeviceResponse>>>
}