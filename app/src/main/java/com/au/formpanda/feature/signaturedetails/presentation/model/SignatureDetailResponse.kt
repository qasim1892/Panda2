/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signaturedetails.presentation.model

import androidx.room.Entity
import androidx.room.Ignore
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.Utils.NA

data class SignatureDetailResponse(
    val signatures: List<Signature>, var submissionStage: SubmissionStage? = SubmissionStage()
)

@Entity(
    tableName = "signature_table",
    primaryKeys = ["jobID", "signatureTypeID", "jobChecklistTemplateItemID"]
)
data class Signature(
    val jobID: Int,
    val id: Int,
    val email: String?,
    val signatureTypeUserID: Int,
    val isGPSLOCAvailable: Boolean,
    val isOTPVerified: Boolean,
    val isSignatureCaptured: Boolean,
    val jobChecklistTemplateItemID: Int,
    val label: String?,
    val mobileNo: String?,
    val name: String?,
    val phoneNo: String?,
    val photoID: Int,
    val postalDeliveryNumber: String?,
    val postalDeliveryTypeID: Int,
    val postalDeliveryTypeName: String?,
    val signatureTypeID: Int,
    val signatureURL: String?,
    val signatureBase64: String?,
    val streetName: String?,
    val streetNumber: String?,
    val streetTypeID: Int,
    val streetTypeName: String?,
    val unitNumber: String?,
    val unitTypeID: Int,
    val unitTypeName: String?,
    val town: String?,
    val state: String?,
    val latitude: String?,
    val longitude: String?,
    val photoCaptureTime: String?,
    val postCode: String?,
    val address: String?,
    var isSync: Boolean = true,
    val is_Design_Modified: Boolean? = null,
    val is_Grid_Connected: Boolean? = null,
    val is_Third_Group: Boolean? = null,
    val gridConnectionTypeId: Int = 0,
    val isEmployee: Boolean? = false,
    val identifier: String? = "",
    val source: String?,
    val signatureSelfie: String?="",
    val isOnlineCapture: Boolean?
) {

fun getLoadSignatureImage(): String? {
    return when {
        !signatureURL.isNullOrEmpty() -> signatureURL
        !signatureBase64.isNullOrEmpty() -> signatureBase64
        else -> ""
    }
}

    val mobileNumber: String
        get() {
            return if (mobileNo.isNullOrEmpty()) {
                NA
            } else {
                mobileNo
            }
        }
    val fullName: String
        get() {
            return if (name.isNullOrEmpty()) {
                NA
            } else {
                name
            }
        }
    val emailAddress: String
        get() {
            return if (email.isNullOrEmpty()) {
                NA
            } else {
                email
            }
        }
    val completeAddress: String
        get() {
            return if (address.isNullOrEmpty()) {
                finalAddress.safeUnwrap(NA)
            } else {
                address.safeUnwrap()
            }
        }

    @Ignore
    private val finalAddress =
        listOfNotNull(
            unitTypeName.safeUnwrap().takeIf { it.isNotEmpty() },
            unitNumber.safeUnwrap().takeIf { it.isNotEmpty() },
            streetName.safeUnwrap().takeIf { it.isNotEmpty() },
            streetNumber.safeUnwrap().takeIf { it.isNotEmpty() },
            streetTypeName.safeUnwrap().takeIf { it.isNotEmpty() },
            town.safeUnwrap().takeIf { it.isNotEmpty() },
            state.safeUnwrap().takeIf { it.isNotEmpty() },
            postCode.safeUnwrap().takeIf { it.isNotEmpty() }).joinToString(",")
}

data class SubmissionStage(
    var id: Int? = null, var name: String? = null
)