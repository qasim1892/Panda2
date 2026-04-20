/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.convertDateFormat
import com.au.formpanda.extensions.formatToDisplayDate
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.Utils

@Entity(tableName = "user_profile")
data class ProfileResponse(
    @PrimaryKey val id: Int = 0,
    val asoLicenseBack: String?,
    val asoLicenseExpiryDate: String?,
    val asoLicenseFront: String?,
    val asoLicenseIssueDate: String?,
    val asoLicenseNo: String?,
    val driverLicenseBack: String?,
    val driverLicenseExpiryDate: String?,
    val driverLicenseFront: String?,
    val driverLicenseIssueDate: String?,
    val driverLicenseNo: String?,
    val electricianLicenseBack: String?,
    val electricianLicenseExpiryDate: String?,
    val electricianLicenseFront: String?,
    val electricianLicenseIssueDate: String?,
    val electricianLicenseNo: String?,
    val installerSelfie: String?,
    val isPVD: Boolean?,
    val isSWH: Boolean?,
    val isTermAccepted: Boolean?,
    val signatureUrl: String?,
    val statusId: Int?,
    val statusName: String?,
    val firstName: String?,
    val lastName: String?,
    val electricianAccreditationNumber: String?,
    val electricianLicenseFrontVerifiedId: Int?,
    val electricianLicenseBackVerifiedId: Int?,
    val asoLicenseFrontVerifiedId: Int?,
    val asoLicenseBackVerifiedId: Int?,
    val driverLicenseFrontVerifiedId: Int?,
    val driverLicenseBackVerifiedId: Int?,
    val signatureVerifiedId: Int?,
    val selfieVerfiedId: Int?,
    val userStatusRedirectionAllowed: Boolean? = null,
    val profileStatusId: Int? = null,
    ) {
    val fullName: String
        get() = "$firstName $lastName"
    val dlIssueDate: String
        get() = driverLicenseIssueDate.formatToDisplayDate("")
    val dlExpiryDate: String
        get() = driverLicenseExpiryDate.formatToDisplayDate("")
    val asoIssueDate: String
        get() = asoLicenseIssueDate.formatToDisplayDate("")
    val asoExpiryDate: String
        get() = asoLicenseExpiryDate.formatToDisplayDate("")
    val electricalIssueDate: String
        get() = electricianLicenseIssueDate.formatToDisplayDate("")
    val electricalExpiryDate: String
        get() = electricianLicenseExpiryDate.formatToDisplayDate("")

}
