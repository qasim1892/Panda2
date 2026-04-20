package com.au.formpanda.feature.login.data.model

data class LogoutRequest(
    val allDeviceLogout: Boolean?,
    val deviceIdToLogout: String?
)