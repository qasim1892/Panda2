/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data.model

data class SocialLoginRequest(
    val token: String?,
    val userTypeId: Int?,
    val resellerId: Int? = 0,
    val connectingDeviceInfo: ConnectingDeviceInfo,
)

