/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signup.data.model

import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.signup.presentation.model.ElectricianStatesLicense

data class SignupRequest(
    val connectingDeviceInfo: ConnectingDeviceInfo,
    val electricianStatesLicense: List<ElectricianStatesLicense> = listOf(),
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val password: String = "",
    val isNew: Boolean? = false
)

data class OffGridSystems(
    val isBatteryStorage: Boolean = false,
    val isDesign: Boolean = false,
    val isInstall: Boolean = false
)