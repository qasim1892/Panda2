package com.au.formpanda.feature.profile.data.model

import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo

data class UpdateStatusRequest(
    val statusId: Int?, val userId: Int?, val userTypeId: Int?, val connectingDeviceInfo: ConnectingDeviceInfo,
)