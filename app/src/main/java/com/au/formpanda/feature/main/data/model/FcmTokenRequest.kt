package com.au.formpanda.feature.main.data.model

import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo

data class FcmTokenRequest(
    val deviceInfo: DeviceInfo, val job_PhotoCount: List<JobPhotoCount> = emptyList<JobPhotoCount>()
) {
    data class DeviceInfo(
        val device: ConnectingDeviceInfo, val deviceToken: String
    )

    data class JobPhotoCount(
        val appPhotoCount: Int, val jobId: Int
    )
}