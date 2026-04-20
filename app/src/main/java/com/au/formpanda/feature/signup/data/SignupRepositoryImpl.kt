/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signup.data

import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.feature.signup.data.model.ElectricianDataRequest
import com.au.formpanda.feature.signup.data.model.SaveElectricianRequest
import com.au.formpanda.feature.signup.data.model.SignupRequest
import com.au.formpanda.feature.signup.presentation.model.GetElectricianResponse
import com.au.formpanda.network.apiservice.SignupApiService
import com.au.formpanda.network.response.SuccessResponse
import retrofit2.Response
import javax.inject.Inject

class SignupRepositoryImpl @Inject constructor(
    private val signupApiService: SignupApiService,
) : SignupRepository {
    override suspend fun signup(signupRequest: SignupRequest): Response<SuccessResponse<LoginResponse>> {
        return signupApiService.signup(signupRequest = signupRequest)
    }

    override suspend fun getElectrician(userId: Int): Response<SuccessResponse<GetElectricianResponse>> {
        return signupApiService.getElectrician(
            userId = userId,
        )
    }

    override suspend fun getExistingElectricianData(electricianDataRequest: ElectricianDataRequest): Response<SuccessResponse<GetElectricianResponse>> {
        return signupApiService.getExistingElectricianData(electricianDataRequest = electricianDataRequest)
    }

    override suspend fun saveElectrician(
        userId: Int, saveElectricianRequest: SaveElectricianRequest
    ): Response<SuccessResponse<Any>> {
        return signupApiService.saveElectrician(
            userId = userId, saveElectricianRequest = saveElectricianRequest
        )
    }

}