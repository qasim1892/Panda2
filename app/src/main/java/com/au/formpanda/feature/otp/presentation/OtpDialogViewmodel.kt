package com.au.formpanda.feature.otp.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.feature.otp.data.OtpDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel

class OtpDialogViewmodel @Inject constructor(
    private val otpDelegate: OtpDelegate
) : BaseViewModel(), OtpDelegate by otpDelegate