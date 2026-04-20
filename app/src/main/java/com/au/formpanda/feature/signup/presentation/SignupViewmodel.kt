/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signup.presentation


import androidx.lifecycle.SavedStateHandle
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.login.data.LogoutDelegate
import com.au.formpanda.feature.otp.data.OtpDelegate
import com.au.formpanda.feature.signup.data.SignupRepository
import com.au.formpanda.feature.signup.data.model.ElectricianDataRequest
import com.au.formpanda.feature.signup.data.model.SaveElectricianRequest
import com.au.formpanda.feature.signup.data.model.SignupRequest
import com.au.formpanda.network.response.ErrorResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignupViewmodel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val signupRepository: SignupRepository,
    private val otpDelegate: OtpDelegate,
    private val logoutDelegate: LogoutDelegate
) : BaseViewModel(), OtpDelegate by otpDelegate, LogoutDelegate by logoutDelegate {
    val signupResponseState = SingleLiveEvent<FetchState>()
    val getElectricianResponseState = SingleLiveEvent<FetchState>()
    val getElectricianExistingDataResponseState = SingleLiveEvent<FetchState>()
    val saveElectricianResponseState = SingleLiveEvent<FetchState>()

    var isSignupEmailVerify: Boolean
        get() = savedStateHandle["emailVerify"] ?: false
        set(value) = savedStateHandle.set("emailVerify", value)

    var isSignupNumVerify: Boolean
        get() = savedStateHandle["numVerified"] ?: false
        set(value) = savedStateHandle.set("numVerified", value)
    var enteredNumberForSignup: String
        get() = savedStateHandle["enteredNumberForSignup"] ?: ""
        set(value) = savedStateHandle.set("enteredNumberForSignup", value)
    var existingCountryCode: String
        get() = savedStateHandle["existingCountryCode"] ?: ""
        set(value) = savedStateHandle.set("existingCountryCode", value)
    var enteredEmailForSignup: String
        get() = savedStateHandle["enteredEmailForSignup"] ?: ""
        set(value) = savedStateHandle.set("enteredEmailForSignup", value)

    fun signup(signupRequest: SignupRequest) {
        ioJob {
            doNetworkCallAsync {
                signupRepository.signup(
                    signupRequest = signupRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                signupResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                signupResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun getElectrician(userId: Int) {
        ioJob {
            doNetworkCallAsync {
                signupRepository.getElectrician(
                    userId = userId,
                )
            }.awaitForResult().onSuccessResult { response ->
                getElectricianResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                getElectricianResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun getElectricianExistingData(electricianDataRequest: ElectricianDataRequest) {
        ioJob {
            doNetworkCallAsync {
                signupRepository.getExistingElectricianData(
                    electricianDataRequest = electricianDataRequest,
                )
            }.awaitForResult().onSuccessResult { response ->
                getElectricianExistingDataResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                getElectricianExistingDataResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun saveElectrician(userId: Int, saveElectricianRequest: SaveElectricianRequest) {
        ioJob {
            doNetworkCallAsync {
                signupRepository.saveElectrician(
                    userId = userId, saveElectricianRequest = saveElectricianRequest
                )
            }.awaitForResult().onSuccessResult { response ->
                saveElectricianResponseState.postValue(FetchState.Success(response))

            }.onFailureResult { errorResponse ->
                saveElectricianResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

}