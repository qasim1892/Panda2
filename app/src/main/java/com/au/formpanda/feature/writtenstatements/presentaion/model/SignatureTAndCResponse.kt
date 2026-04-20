/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.writtenstatements.presentaion.model

import com.au.formpanda.extensions.parseInputDateToCustomFormat
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.Utils

data class SignatureTAndCResponse(
    val installationTypeList: List<InstallationType>,
    val sitePropertyTypeList: List<SitePropertyType>,
    val statusCode_Message: StatusCodeMessage,
    val stcData: Any,
    val storyTypeList: List<StoryType>,
    val swhData: SwhData
)


data class InstallationType(
    val id: Int,
    val name: String
)

data class SitePropertyType(
    val id: Int,
    val name: String
)

data class StatusCodeMessage(
    val message: String,
    val statusCode: Int
)

data class StoryType(
    val id: Int,
    val name: String
)

data class SwhData(
    val documentId: Int,
    val documentSubTypeId: Int,
    val documentSubTypeName: String,
    val documentTypeId: Int,
    val documentTypeName: String,
    val installationAndSystemDetails: InstallationAndSystemDetails?,
    val installationDate: String? = "",
    val installationSiteAddress: InstallationSiteAddress?,
    val installerDetails: InstallerDetails,
    val jobID: Int,
    val resellerCompanyAddress: String,
    val solarRetailer: String,
    val solarRetailerABN: String,
    val stcDetails: StcDetails?,
    val systemOwner: SystemOwner?,
    val systemOwnerRepresentative: SystemOwnerRepresentative
) {
    val formatedDate: String
        get() = installationDate?.parseInputDateToCustomFormat(outputPattern = Utils.DISPLAY_DATE_FORMAT)
            .safeUnwrap()
}

data class InstallationAndSystemDetails(
    val additionalInstallationInformation: Any,
    val installationPropertyTypeId: Int,
    val installationPropertyTypeName: Any,
    val installationTypeAInfo: String,
    val installationTypeId: Int,
    val installationTypeName: Any,
    val lattitude: String,
    val longitude: String,
    val otherEquipment: OtherEquipment,
    val stcAmount: Int,
    val storyId: Int,
    val storyName: Any,
    val tank: Tank
)

data class InstallationSiteAddress(
    val address: String="N/A",
    val postcode: Any,
    val state: Any,
    val suburb: Any
)

data class InstallerDetails(
    val installer: Installer,
    val designer: Designer

)

data class StcDetails(
    val isGreaterThan700L: Boolean,
    val isMoreThanOneSWH: Boolean,
    val isStatutoryAttached: Boolean,
    val isStatutoryDeclaration: Boolean
)

data class SystemOwner(
    val address: String,
    val companyABN: String,
    val companyName: String="N/A",
    val email: String,
    val fullAddress: String,
    val mobile: String,
    val name: String,
    val phone: String,
    val postcode: String,
    val state: String,
    val suburb: String
)

data class SystemOwnerRepresentative(
    val inspectionAgent: Any,
    val sEmail: String,
    val sFirstName: String,
    val sLastName: String,
    val sMobileNo: String,
    val signatureDate: String,
    val signatureFullName: String,
    val signatureURL: String,
    val stcDeemingPeriod: String="N/A",
    val systemOwnerSTCRightsRetailer: Any,
    val witnessDetails: WitnessDetails
)

data class OtherEquipment(
    val brand: String,
    val model: String,
    val name: String,
    val qty: Int
)

data class Tank(
    val brand: String,
    val model: String,
    val name: Any,
    val qty: Int
)

data class Installer(
    val address: String,
    val email: String,
    val license: String="N/A",
    val name: String="N/A",
    val phone: String,
    val seRole: String = "N/A"
)

data class WitnessDetails(
    val sEmail: String,
    val sFirstName: String,
    val sLastName: String,
    val sMobileNo: String,
    val signatureDate: String,
    val signatureFullName: String,
    val signatureURL: String
)


data class Designer(
    val address: String,
    val cecAccreditationNo: String="N/A",
    val companyName: String,
    val email: String,
    val fullAddress: String,
    val name: String="N/A",
    val phone: String,
    val postcode: String,
    val seRole: String="N/A",
    val state: String,
    val suburb: String
)