/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.forgotpassword.ui

import android.os.CountDownTimer
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentForgotPasswordBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.getStringValue
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isValidEmail
import com.au.formpanda.extensions.isValidPassword
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setEditTextValue
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.forgotpassword.data.model.ResetPasswordRequest
import com.au.formpanda.feature.forgotpassword.presentation.ForgotPasswordViewmodel
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import com.au.formpanda.interfaces.OTPListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.RESEND_OTP_TIME
import com.au.formpanda.utils.enums.EmailOtpType
import com.au.formpanda.utils.enums.OtpRequestType
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ForgotPasswordFragment :
    BaseFragment<FragmentForgotPasswordBinding>(R.layout.fragment_forgot_password),
    OnClickListener {
    private val forgotPasswordViewmodel: ForgotPasswordViewmodel by viewModels()
    private var countDownTimer: CountDownTimer? = null
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var mEmail: String = ""
    private var userEnteredOtp: String = ""
    private var otpLength: Int = -1
    override fun init() {
        backPress()
    }

    override fun onBind() {
        val listener = this
        binding?.apply {
            clickListener = listener
            layoutHeader.clickListener = listener
        }
    }

    private fun forgotPasswordApiCall(email: String) {
        forgotPasswordViewmodel.requestOtp(
            viewModelScope = forgotPasswordViewmodel.viewModelScope,
            apiCallJobs = forgotPasswordViewmodel.apiCallJobs,
            requestOtpModel = RequestOtpModel(
                email = email.safeUnwrap(),
                emailOtpType = EmailOtpType.RESET_PASSWORD.intValue,
                otpRequestType = OtpRequestType.EMAIL.intValue,
                connectingDeviceInfo = ConnectingDeviceInfo(
                    deviceID = requireContext().getAndroidId(),
                    deviceName = requireContext().getDeviceName()
                ),
                mobileNo = "",
                smsOtpType = null
            ),
        )
    }

    private fun forgotPasswordVerifyOtpApiCall(email: String, otp: String) {
        forgotPasswordViewmodel.verifyOtp(
            viewModelScope = forgotPasswordViewmodel.viewModelScope,
            apiCallJobs = forgotPasswordViewmodel.apiCallJobs,
            verifyRequest = VerifyOtpRequestModel(
                email = email.safeUnwrap(),
                emailOtpType = EmailOtpType.RESET_PASSWORD.intValue,
                otpRequestType = OtpRequestType.EMAIL.intValue,
                mobileNo = "",
                smsOtpType = null,
                otp = otp
            ),
        )
    }

    private fun forgotPasswordResetPasswordApiCall(email: String, newPassword: String) {
        forgotPasswordViewmodel.resetPassword(
            resetPasswordRequest = ResetPasswordRequest(
                email = email, newPassword = newPassword
            )
        )
    }

    private fun setErrorMessage(message: String?) {
        if (message.isNullOrEmpty()) {
            binding?.tvErrorMessage?.invisible()
        } else {
            binding?.tvErrorMessage?.setSafeText(message)
            binding?.tvErrorMessage?.visible()
        }
    }

    override fun setupObservers() {
        observe(forgotPasswordViewmodel.requestOtpResponseState, ::requestOtpResponse)
        observe(forgotPasswordViewmodel.verifyOtpResponseState, ::verifyOtpResponse)
        observe(
            forgotPasswordViewmodel.forgotPasswordResetPasswordResponseState,
            ::forgotPasswordResetPasswordResponse
        )
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(RESEND_OTP_TIME, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = millisUntilFinished / 1000 % 60
                binding?.timer?.setSafeText(
                    getString(
                        R.string.send_code_again,
                        String.format(getString(R.string.send_code_again_time), minutes, seconds)
                    )
                )
            }

            override fun onFinish() {
                binding?.timer?.setSafeText(getString(R.string.i_didn_t_receive_a_code))
                binding?.btnResendCode?.visible()
            }
        }
        countDownTimer?.start()
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }
    }

    private fun requestOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> {}
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        hideProgressBar()

                        binding?.apply {
                            llForgotPassword.gone()
                            llCreateNewPassword.gone()
                            llEnterOtp.visible()
                            btnResendCode.gone()
                            startTimer()
                            registerOtp()
                            customOtpView.requestFocus()
                        }
                    } else {
                        alertDialog(
                            title = getString(R.string.error),
                            response.message.safeUnwrap()
                        ) {

                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {

                }
            }
        }
    }

    private fun registerOtp() {
        binding?.customOtpView?.otpListener = object : OTPListener {
            override fun onInteractionListener() {}
            override fun onOTPComplete(otp: String) {
                userEnteredOtp = otp
                otpLength = userEnteredOtp.length
            }

            override fun onBackspacePressed(length: Int) {
                otpLength = length
            }
        }
    }

    private fun verifyOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> {}
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    hideProgressBar()
                    if (response.isSucceeded) {
                        binding?.apply {
                            llForgotPassword.gone()
                            llEnterOtp.gone()
                            llCreateNewPassword.visible()
                            customOtpView.showSuccess()
                            tvError.gone()
                        }
                    } else {

                        alertDialog(
                            title = getString(R.string.error),
                            response.message.safeUnwrap()
                        ) {

                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                binding?.apply {
                    llForgotPassword.gone()
                    llCreateNewPassword.gone()
                    llEnterOtp.visible()
                    customOtpView.requestFocus()
                    customOtpView.showError()
                    tvError.visible()
                    customOtpView.resetOtpView()
                }
            }
        }
    }

    private fun forgotPasswordResetPasswordResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> {}
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        hideProgressBar()
                        Utils.hideKeyboard(context = requireContext(), view = binding!!.btnSuccess)
                        alertDialog(
                            title = getString(R.string.success),
                            response.message.safeUnwrap(),
                            icon = R.drawable.ic_success_dialog
                        ) {
                            navigateToLogin()
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                setErrorMessage(message = fetchState.error.message.safeUnwrap())
                hideProgressBar()
            }
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btnSendCode -> {
                binding?.apply {
                    val email = etEmail.getStringValue()
                    when {
                        email.isEmpty() -> etEmail.setEditTextValue(
                            email, getString(R.string.please_enter_email)
                        )

                        email.isValidEmail().not() -> etEmail.setEditTextValue(
                            email, getString(R.string.invalid_email)
                        )

                        else -> {
                            showProgressBar()
                            mEmail = email
                            Utils.hideKeyboard(requireContext(), binding!!.btnSendCode)
                            forgotPasswordApiCall(email = email)
                        }
                    }
                }

            }

            R.id.tv_Login -> {
                navigateToLogin()
            }

            R.id.btnResendCode -> {
                showProgressBar()
                forgotPasswordApiCall(email = mEmail)
            }

            R.id.btnVerify -> {
                if (otpLength == Utils.OTP_LENGTH) {
                    showProgressBar()
                    Utils.hideKeyboard(requireContext(), binding?.btnVerify!!)
                    forgotPasswordVerifyOtpApiCall(email = mEmail, otp = userEnteredOtp)
                } else {
                    binding?.tvError?.visible()
                    binding?.customOtpView?.showError()
                }
            }

            R.id.btnConfirm -> {
                binding?.apply {
                    val password = etPassword.getStringValue()
                    val confirmPassword = etConfirmPassword.getStringValue()
                    when {
                        password.isEmpty() -> {
                            setErrorMessage(message = getString(R.string.please_enter_password))
                        }

                        password.isValidPassword().not() -> {
                            setErrorMessage(message = getString(R.string.password_error))
                        }

                        confirmPassword.isEmpty() -> {
                            setErrorMessage(message = getString(R.string.please_enter_password))
                        }

                        confirmPassword.isValidPassword().not() -> {
                            setErrorMessage(message = getString(R.string.password_error))

                        }

                        password != confirmPassword -> {
                            setErrorMessage(message = getString(R.string.passwords_do_not_match))

                        }

                        else -> {
                            showProgressBar()
                            setErrorMessage(message = "")
                            etPassword.isEnabled = true
                            etConfirmPassword.isEnabled = true
                            forgotPasswordResetPasswordApiCall(
                                email = mEmail,
                                newPassword = password
                            )

                        }
                    }
                }
            }


            R.id.customOtpView -> {
            }

            R.id.btnSuccess -> {
                binding!!.customOtpView.showSuccess()
            }

            R.id.btnError -> {
                binding!!.customOtpView.showError()
            }

            R.id.imgBackButton -> {
                onBackPressedCallback?.handleOnBackPressed()
            }
        }
    }

    private fun navigateToLogin() {
        navigate(
            ForgotPasswordFragmentDirections.actionForgotPasswordFragmentToLoginFragment(),
            popUpTo = R.id.forgotPasswordFragment,
            inclusive = true
        )
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().popBackStack()
        }
    }

}
