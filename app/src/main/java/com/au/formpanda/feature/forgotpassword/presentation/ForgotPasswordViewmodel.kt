package com.au.formpanda.feature.forgotpassword.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.forgotpassword.data.ForgotPasswordRepository
import com.au.formpanda.feature.forgotpassword.data.model.ResetPasswordRequest
import com.au.formpanda.feature.otp.data.OtpDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewmodel @Inject constructor(
    private val forgotPasswordRepository: ForgotPasswordRepository,
    private val otpDelegate: OtpDelegate
) : BaseViewModel(), OtpDelegate by otpDelegate {
    val forgotPasswordResetPasswordResponseState = SingleLiveEvent<FetchState>()
    fun resetPassword(resetPasswordRequest: ResetPasswordRequest) {
        ioJob {
            doNetworkCallAsync {
                forgotPasswordRepository.forgotPasswordResetPassword(
                    resetPasswordRequest = resetPasswordRequest
                )
            }.awaitForResult().onSuccessResult { refResponse ->
                forgotPasswordResetPasswordResponseState.postValue(FetchState.Success(refResponse))

            }.onFailureResult { errorResponse ->
                forgotPasswordResetPasswordResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }
}