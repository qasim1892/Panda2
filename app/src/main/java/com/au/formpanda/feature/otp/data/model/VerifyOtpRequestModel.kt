/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.otp.data.model

data class VerifyOtpRequestModel(
    val email: String?,
    val emailOtpType: Int?,
    val mobileNo: String?,
    val otp: String?,
    val otpRequestType: Int?,
    val smsOtpType: Int?,
    val deviceId: String? =null
)