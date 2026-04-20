package com.au.formpanda.feature.otp.ui

import android.os.CountDownTimer
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentOtpDialogBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.data.model.VerifyOtpRequestModel
import com.au.formpanda.feature.otp.presentation.OtpDialogViewmodel
import com.au.formpanda.interfaces.OTPListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OtpDialogClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.OTP_AUTHORIZED
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.RESEND_OTP_TIME
import com.au.formpanda.utils.enums.EmailOtpType
import com.au.formpanda.utils.enums.OtpRequestType
import com.au.formpanda.utils.enums.SmsOtpType
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OtpDialogFragment :
    BaseDialogFragment<FragmentOtpDialogBinding>(R.layout.fragment_otp_dialog),
    OtpDialogClickListener, OnClickListener {

    private var otpLength: Int = -1
    private var dialogClickListener: OtpDialogClickListener? = null
    private var countDownTimer: CountDownTimer? = null
    private var userEnteredOtp: String = ""
    private var mtag = ""
    private var isOTPAuthorized: Boolean = false
    private var mRecipientNumber = ""
    private var mRecipientEmail = ""
    private val otpDialogViewModel: OtpDialogViewmodel by viewModels()
    private var smsOtpType: SmsOtpType? = null
    private var emailOtpType: EmailOtpType? = null

    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawableResource(R.drawable.dialog_inset_bg)
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
        isCancelable = false
    }

    override fun init() {
        getArgument()
    }

    override fun onBind() {
        startTimer()
        binding?.apply {
            clickListener = this@OtpDialogFragment

            customOtpView.otpListener = object : OTPListener {
                override fun onInteractionListener() = Unit
                override fun onOTPComplete(otp: String) {
                    userEnteredOtp = otp
                    otpLength = userEnteredOtp.length
                }

                override fun onBackspacePressed(length: Int) {
                    otpLength = length
                }
            }
            if (tag == Keys.OTP_EMAIL_TAG) {
                tvNumber.text = mRecipientEmail
                tvSubheading.text = requireContext().getString(R.string.we_have_sent_OTP_to_email)
                tvTitle.setSafeText(getString(R.string.email_verification))
            } else {
                tvNumber.text = mRecipientNumber
                tvSubheading.text = requireContext().getString(R.string.we_have_sent_OTP_to_number)
                tvTitle.setSafeText(getString(R.string.number_verification))
            }
        }
    }

    override fun setupObservers() {
        observe(otpDialogViewModel.requestOtpResponseState, ::sendOtpResponse)
        observe(otpDialogViewModel.verifyOtpResponseState, ::verifyOtpResponse)
    }

    private fun sendOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> Unit
            is FetchState.Failure -> Unit
        }
    }

    private fun verifyOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    binding?.apply {
                        if (response.isSucceeded) {
                            Utils.hideKeyboard(context = requireContext(), view = customOtpView)
                            dialog?.dismiss()
                            dialogClickListener?.onOtpDialogClick(mtag)
                            customOtpView.showSuccess()
                        } else {
                            customOtpView.showError()
                            customOtpView.resetOtpView()
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                binding?.customOtpView?.showError()
                binding?.customOtpView?.resetOtpView()
                binding?.tvError?.visible()
            }
        }
    }

    fun setSmsOtpType(smsOtpType: SmsOtpType?) {
        this.smsOtpType = smsOtpType
    }

    fun setEmailOtpType(emailOtpType: EmailOtpType?) {
        this.emailOtpType = emailOtpType
    }

    fun setClickListener(listener: OtpDialogClickListener?) {
        dialogClickListener = listener
    }

    private fun getArgument() {
        val mArgument = requireArguments()
        isOTPAuthorized = mArgument.getBoolean(OTP_AUTHORIZED)
        mtag = mArgument.getString(Keys.OTP_TAG).safeUnwrap()
        mRecipientNumber = mArgument.getString(Keys.OTP_NUMBER).safeUnwrap()
        mRecipientEmail = mArgument.getString(Keys.OTP_EMAIL).safeUnwrap()
    }

    private fun requestOtpApi(
        email: String,
        recipientNumber: String,
        otpRequestType: OtpRequestType,
        smsOtpType: SmsOtpType,
        emailOtpType: EmailOtpType,
        isOtpAuthorized: Boolean
    ) {
        if (isOtpAuthorized) {
            otpDialogViewModel.requestOtpAuthorized(
                viewModelScope = otpDialogViewModel.viewModelScope,
                apiCallJobs = otpDialogViewModel.apiCallJobs,
                requestOtpModel = RequestOtpModel(
                    mobileNo = recipientNumber,
                    smsOtpType = smsOtpType.intValue,
                    email = email,
                    emailOtpType = emailOtpType.intValue,
                    otpRequestType = otpRequestType.intValue,
                    connectingDeviceInfo = ConnectingDeviceInfo(
                        deviceID = requireContext().getAndroidId(),
                        deviceName = requireContext().getDeviceName()
                    )
                )
            )
        } else {
            otpDialogViewModel.requestOtp(
                viewModelScope = otpDialogViewModel.viewModelScope,
                apiCallJobs = otpDialogViewModel.apiCallJobs,
                requestOtpModel = RequestOtpModel(
                    mobileNo = recipientNumber,
                    smsOtpType = smsOtpType.intValue,
                    email = email,
                    emailOtpType = emailOtpType.intValue,
                    otpRequestType = otpRequestType.intValue,
                    connectingDeviceInfo = ConnectingDeviceInfo(
                        deviceID = requireContext().getAndroidId(),
                        deviceName = requireContext().getDeviceName()
                    )
                )
            )
        }
    }

    private fun verifyOtpApi(
        recipientNumber: String,
        otp: String,
        emailOtpType: EmailOtpType?,
        email: String,
        otpRequestType: OtpRequestType,
        smsOtpType: SmsOtpType?,
        isOtpAuthorized: Boolean
    ) {
        if (isOtpAuthorized) {
            otpDialogViewModel.verifyOtpAuthorized(
                viewModelScope = otpDialogViewModel.viewModelScope,
                apiCallJobs = otpDialogViewModel.apiCallJobs,
                verifyRequest = VerifyOtpRequestModel(
                    emailOtpType = emailOtpType?.intValue,
                    email = email,
                    mobileNo = recipientNumber,
                    otp = otp,
                    otpRequestType = otpRequestType.intValue,
                    smsOtpType = smsOtpType?.intValue,
                    deviceId = requireContext().getAndroidId(),
                ),
            )
        } else {
            otpDialogViewModel.verifyOtp(
                viewModelScope = otpDialogViewModel.viewModelScope,
                apiCallJobs = otpDialogViewModel.apiCallJobs,
                verifyRequest = VerifyOtpRequestModel(
                    emailOtpType = emailOtpType?.intValue,
                    email = email,
                    mobileNo = recipientNumber,
                    otp = otp,
                    otpRequestType = otpRequestType.intValue,
                    smsOtpType = smsOtpType?.intValue,
                    deviceId = requireContext().getAndroidId(),
                ),
            )
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(RESEND_OTP_TIME, 1000L) {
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

    override fun onOtpDialogClick(tag: String) {
        dialogClickListener?.onOtpDialogClick(tag = tag)
        dialog?.dismiss()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_verify -> {
                userEnteredOtp = binding?.customOtpView?.getOtp().orEmpty()
                otpLength = userEnteredOtp.length
                if (otpLength == Utils.OTP_LENGTH) {
                    binding?.tvError?.gone()
                    if (mtag == Keys.OTP_EMAIL_TAG) {
                        verifyOtpApi(
                            email = mRecipientEmail,
                            otp = userEnteredOtp,
                            otpRequestType = OtpRequestType.EMAIL,
                            recipientNumber = "",
                            emailOtpType = emailOtpType,
                            smsOtpType = smsOtpType,
                            isOtpAuthorized = isOTPAuthorized
                        )
                    } else {
                        verifyOtpApi(
                            recipientNumber = mRecipientNumber,
                            otp = userEnteredOtp,
                            emailOtpType = emailOtpType,
                            email = mRecipientEmail,
                            otpRequestType = OtpRequestType.MOBILE,
                            smsOtpType = smsOtpType,
                            isOtpAuthorized = isOTPAuthorized
                        )
                    }
                } else {
                    binding?.tvError?.visible()
                    binding?.customOtpView?.showError()
                }
            }

            R.id.btnResendCode -> {
                binding?.apply {
                    if (mtag == Keys.OTP_EMAIL_TAG) {
                        startTimer()
                        customOtpView.resetOtpView()
                        btnResendCode.gone()
                        smsOtpType?.let { smsOtp ->
                            emailOtpType?.let { emailOtp ->
                                requestOtpApi(
                                    email = mRecipientEmail,
                                    otpRequestType = OtpRequestType.EMAIL,
                                    recipientNumber = "",
                                    smsOtpType = smsOtp,
                                    emailOtpType = emailOtp,
                                    isOtpAuthorized = isOTPAuthorized
                                )
                            }
                        }
                    } else {
                        startTimer()
                        customOtpView.resetOtpView()
                        btnResendCode.gone()
                        tvError.gone()
                        smsOtpType?.let { smsOtp ->
                            emailOtpType?.let { emailOtp ->
                                requestOtpApi(
                                    email = "",
                                    recipientNumber = mRecipientNumber,
                                    otpRequestType = OtpRequestType.MOBILE,
                                    smsOtpType = smsOtp,
                                    emailOtpType = emailOtp,
                                    isOtpAuthorized = isOTPAuthorized
                                )
                            }
                        }
                    }
                }
            }

            R.id.imgBackBtn -> {
                dialog?.dismiss()
            }
        }
    }

}

