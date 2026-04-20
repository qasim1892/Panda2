package com.au.formpanda.feature.signup.presentation.model

import com.au.formpanda.extensions.safeUnwrap

data class GetElectricianResponse(
    val address: String?,
    val asoLicenseNumber: String?,
    val electricianStatesLicense: List<ELicenseState>?,
    val email: String?,
    val firstName: String?,
    val isBatteryStorage: Boolean?,
    val isDesign: Boolean?,
    val isInstall: Boolean?,
    val isPOBoxAddress: Boolean?,
    val isPhotoVoltaic: Boolean?,
    val isPhysicalAddress: Boolean?,
    val isSWH: Boolean?,
    val lastName: String?,
    val latitude: String?,
    val longitude: String?,
    val mobileNo: String?,
    val postCode: String?,
    val state: String?,
    val streetName: String?,
    val streetNumber: String?,
    val streetTypeId: Int?,
    val streetTypeName: String?,
    val town: String?,
    val unitNumber: String?,
    val unitTypeId: Int?,
    val unitTypeName: String?,
    val electricalLicenseNumber: String? = ""
) {
    val fullName: String
        get() = "${firstName.safeUnwrap()} ${lastName.safeUnwrap()}"
}

data class ELicenseState(
    val licenseNumber: String?, val stateId: StateId?
)

data class StateId(
    val id: Int?, val name: String?
)

