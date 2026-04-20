/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.presentation.model

import com.au.formpanda.extensions.formatToDisplayDate
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.utils.Utils.NA

data class JobDetailResponse(
    val jobDetails: JobDetails,
    val jobOwnerAddress: JobOwnerAddress,
    val jobOwnerDetails: JobOwnerDetails,
    val jobPanel: List<JobPanel>? = emptyList(),
    val jobBattery: List<JobBattery>? = emptyList(),
    val jobInverter: List<JobInverter>? = emptyList(),
    val systemBrand: List<JobSystemBrand>? = emptyList(),
)

data class JobDetails(
    val companyName: Any,
    val id: Int,
    val visitEndDate: String?,
    val visitStartDate: String?,
    val jobID: Int,
    val jobNumber: String,
    val jobTypeId: Int,
    val refNumber: String,
    val resellerID: Int,
    val solarCompanyID: Int,
    val title: String,
    val jobTypeName: String,
    val jobVisitId: Int?,
    val visitStatusId: Int?,
) {

    val scheduleDate: String
        get() {
            return visitStartDate.formatToDisplayDate(na = "")

        }


    val visitId: String
        get() = if (jobVisitId == null || jobVisitId == 0) NA else jobVisitId.toStringOrEmpty()

}

data class JobOwnerAddress(
    val jobOwnerId: Int,
    val postCode: String?,
    val state: String?,
    val streetName: String?,
    val streetNumber: String?,
    val streetTypeId: Int,
    val town: String?,
    var completeAddressInstallation: String?,
    val postalDeliveryTypeNameOwner: String?,
    val postalDeliveryNumberOwner: String?,
) {
    val installationCompleteAddress: String
        get() = if (completeAddressInstallation.isNullOrEmpty()) {
            "${postalDeliveryTypeNameOwner.safeUnwrap()} ${postalDeliveryNumberOwner.safeUnwrap()} ${town.safeUnwrap()} ${state.safeUnwrap()} ${postCode.safeUnwrap()}"
        } else {
            completeAddressInstallation.safeUnwrap()
        }


}

data class JobOwnerDetails(
    val companyAbn: String,
    val email: String,
    val jobId: Int,
    val jobOwnerTypeId: Int,
    val mobile: String,
    val organizationName: String,
    val phone: String,
    val nmi: String,
    val fullName: String? = null
) {
    val abnNumber: String
        get() {
            return if (companyAbn.isNotEmpty()) {
                "ABN: ${companyAbn.safeUnwrap()}"
            } else {
                ""
            }
        }
    val emailAddress: String
        get() {
            return if (email.isNotEmpty()) {
                email.safeUnwrap()
            } else {
                NA
            }
        }
    val phoneNumber: String
        get() {
            return if (phone.isNotEmpty()) {
                phone.safeUnwrap()
            } else {
                NA
            }
        }
    val companyName: String
        get() {
            return organizationName.ifEmpty {
                ""
            }
        }
}

data class JobBattery(
    val id: Int,
    val isAggregatedControl: Boolean,
    val isManufacturerSetting: Boolean,
    val jobId: Int,
    val manufacturer: String? = "",
    val model: String? = "",
    val numberOfBattery: Int? = 0,
    val performedBy: Int? = 0,
    val batteryStorageId: Int? = 0,
    val brand: String? = "",
    val series: String? = "",
    val nominalPowerOutput: Double? = 0.0,
    val usablePowerOutput: Double? = 0.0
)

data class JobInverter(
    val brand: String? = "",
    val cecApprovedDate: String,
    val expiryDate: String,
    val id: Int,
    val jobId: Int,
    val model: String? = "",
    val numberOfInverter: Int? = 0,
    val performedBy: Int,
    val series: String
)


data class JobPanel(
    val brand: String?,
    val cecApproveddate: String,
    val expiryDate: String,
    val id: Int? = 0,
    val jobId: Int? = 0,
    val model: String? = "",
    val numberOfPanel: Int? = 0,
    val performedBy: Int,
    val pvId: Int
)

data class JobSystemBrand(
    var id: Int?,
    var jobId: Int?,
    var pvId: Int?,
    var model: String?,
    var brand: String?,
    var cecApprovedDate: String?,
    var expiryDate: String?,
    var numberOfPanel: Int?,
    var createdById: Int?,
    var createdByName: String?,
    var updatedById: Int?,
    var updatedByName: String?,
    var deletedById: String?,
    var deletedByName: String?

)