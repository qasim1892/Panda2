package com.au.formpanda.feature.forgotpassword.data.model

data class ResetPasswordRequest(
    val email: String,
    val newPassword:String
)
