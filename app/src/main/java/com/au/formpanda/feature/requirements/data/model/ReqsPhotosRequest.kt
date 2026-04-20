/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data.model

data class ChecklistPhotosRequest(
    val checklistClassTypeID: Int,
    val signatureTypeUserID: Int = 0,
    val jobChecklistTemplateItemID: Int,
    val jobID: Int,
    val jobVisitID: Int,
    val performedByID: Int,
    val photo: List<Photo>?,
    val uploadTime: String,
    val signatureTypeID: Int = 0,
    val signatureTypePhoneNo: String? = null,
    val is_Design_Modified: Boolean? = null,
    val is_Grid_Connected: Boolean? = null,
    val is_Third_Group: Boolean? = null,
    val gridConnectionTypeId: Int = 0,
    val isEmployee: Boolean? = null,
    val appVersion: String? = null
)

data class Photo(
    val fileExtension: String = "",
    var photoBase64: String? = "",
    val photoPath: String? = null,
    val photoCaptureTime: String,
    val scannedCode: String? = "",
    val latitude: String? = "",
    val longitude: String? = "",
    val isDeleted: Boolean = false,
    val timestamp: Int? = 0,
    val userDeviceID: String,
    val ipAddress: String,
    val identifier: String?,
    val source: String?,
    val uploadTypeId: Int? = 0,
    val isTimeTempered: Boolean? = false,
    val isOTPVerified: Boolean? = null,
    val signatureSelfie: String? = "",
    val appVersion: String? = "",
    val isOnlineCapture: Boolean?
)