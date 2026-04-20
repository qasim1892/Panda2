/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.otp.data.model

import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo

data class RequestOtpModel(
    val email: String?,
    val emailOtpType: Int?,
    val mobileNo: String?,
    val otpRequestType: Int?,
    val smsOtpType: Int?,
    val deviceId: String? = null,
    val connectingDeviceInfo: ConnectingDeviceInfo?=null
)