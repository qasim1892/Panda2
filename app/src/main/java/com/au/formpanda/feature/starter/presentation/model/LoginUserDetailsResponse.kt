package com.au.formpanda.feature.starter.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "login_user_details")
data class LoginUserDetailsResponse(
    @PrimaryKey val id: Int = 0,
    val email: String? = null,
    val address: String? = null,
    val companyABN: String? = null,
    val companyName: String? = null,
    val entityName: String? = null,
    val firstName: String? = null,
    val isActive: Boolean? = null,
    val isSaasUser: Boolean? = null,
    val lastLogin: String? = null,
    val lastName: String? = null,
    val mobileNo: String? = null,
    val phoneNo: String? = null,
    val profileImageURL: String? = null,
    val resellar: String? = null,
    val roleID: Int? = null,
    val roleName: String? = null,
    val statusName: String? = null,
    val statusId: Int? = null,
    val userName: String? = null,
    val userType: String? = null,
    val userTypeID: Int? = null,
    val userStatusRedirectionAllowed: Boolean? = null,
    val profileStatusId: Int? = null,
    val electricianAccreditationNumber: String? = null
) {
    val fullName: String
        get() = "$firstName $lastName"
}
