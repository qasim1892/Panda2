package com.au.formpanda.feature.signup.data.model

import com.au.formpanda.feature.signup.presentation.model.ElectricianStatesLicense

data class SaveElectricianRequest(
    val address: String,
    val asoLicenseNumber: String,
    val electricianStatesLicense: List<ElectricianStatesLicense> = listOf(),
    val email: String,
    val firstName: String,
    val isBatteryStorage: Boolean?=false,
    val isDesign: Boolean?=false,
    val isInstall: Boolean?=false,
    val isPhotoVoltaic: Boolean,
    val isSWH: Boolean,
    val lastName: String,
    val mobileNo: String,
    val postCode: String,
    val state: String,
    val streetName: String,
    val streetNumber: String,
    val town: String,
    val longitude: String="",
    val latitude: String="",
    val unitTypeId: Int,
    val streetTypeId: Int,
    val unitNumber: String,
    val unitType: String? = "",
    val streetType: String? = "",
)
