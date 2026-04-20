package com.au.formpanda.feature.login.presentation.model

data class LoginResponse(
    val connectedDevicesInfo: ConnectedDevicesInfo?, val token: String?, val userClaims: UserClaims?
)
data class ConnectedDevicesInfo(
    val action: Int?, val connectedDevices: List<ConnectedDevice?>?
)

data class UserClaims(
    val email: String?,
    val firstName: String?,
    val lastName: String?,
    val mobile: String?,
    val phone: String?,
    val userId: Int?,
    val userTypeId: Int?
)

data class ConnectedDevice(
    val appVersion: String?,
    val createdBy: Int?,
    val createdOn: String?,
    val deviceId: String?,
    val deviceInformation: String?,
    val deviceModel: String?,
    val deviceName: String?,
    val deviceOS: String?,
    val id: Int?,
    val isLoggedIn: Boolean?,
    val isVerified: Boolean?,
    val logInDate: String?,
    val platform: String?,
    val userId: Int?
)

