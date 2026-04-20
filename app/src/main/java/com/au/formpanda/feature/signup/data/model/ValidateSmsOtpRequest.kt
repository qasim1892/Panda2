package com.au.formpanda.feature.signup.data.model

data class ValidateSmsOtpRequest(
    val otpTypeId: Int,
    val recipientNumber: String,
    val otp: String
)
