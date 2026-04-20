/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.presentation


import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.login.data.LoginRepository
import com.au.formpanda.feature.login.data.LogoutDelegate
import com.au.formpanda.feature.login.data.model.LoginRequest
import com.au.formpanda.feature.otp.data.OtpDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewmodel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val logoutDelegate: LogoutDelegate,
    private val otpDelegate: OtpDelegate
) : BaseViewModel(), LogoutDelegate by logoutDelegate, OtpDelegate by otpDelegate {

    fun login(loginRequest: LoginRequest) {
        ioJob {
            doNetworkCallAsync {
                loginRepository.login(
                    signinRequest = loginRequest
                )
            }.awaitForResult().onSuccessResult { loginResponse ->
                loginResponseState.postValue(FetchState.Success(loginResponse))

            }.onFailureResult { errorResponse ->
                loginResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }
}