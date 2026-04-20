/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signup.data

import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.feature.signup.data.model.ElectricianDataRequest
import com.au.formpanda.feature.signup.data.model.SaveElectricianRequest
import com.au.formpanda.feature.signup.data.model.SignupRequest
import com.au.formpanda.feature.signup.presentation.model.GetElectricianResponse
import com.au.formpanda.feature.signup.presentation.model.GoogleAddressResponse
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response

interface SignupRepository {
    suspend fun signup(
        signupRequest: SignupRequest
    ): Response<SuccessResponse<LoginResponse>>

    suspend fun getElectrician(
        userId: Int
    ): Response<SuccessResponse<GetElectricianResponse>>

    suspend fun getExistingElectricianData(
        electricianDataRequest: ElectricianDataRequest
    ): Response<SuccessResponse<GetElectricianResponse>>

    suspend fun saveElectrician(
        userId: Int, saveElectricianRequest: SaveElectricianRequest
    ): Response<SuccessResponse<Any>>

}