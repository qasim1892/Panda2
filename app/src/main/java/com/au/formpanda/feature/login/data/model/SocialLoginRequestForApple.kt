package com.au.formpanda.feature.login.data.model

data class SocialLoginRequestForApple(
    val token: String?,
    val userTypeId: Int?,
    val resellerId: Int? = 0,
    val firstName: String? = "",
    val lastName: String? = "",
    val connectingDeviceInfo: ConnectingDeviceInfo,
)