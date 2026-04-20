/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.data.model

import android.os.Build
import com.au.formpanda.BuildConfig
import com.au.formpanda.utils.Keys

data class LoginRequest(
    val email: String?,
    val password: String?,
    val connectingDeviceInfo: ConnectingDeviceInfo,
)

data class ConnectingDeviceInfo(
    val appVersion: String? = BuildConfig.VERSION_NAME,
    val deviceID: String?,
    val deviceModel: String? = Build.MODEL,
    val deviceName: String?,
    val deviceOS: String? = "${Build.VERSION.RELEASE}.0",
    val platform: String? = Keys.PLATFORM_ANDROID,
)
