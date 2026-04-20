/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.login.presentation.model

data class UserLogin(
    val userId: Int?,
    val username: String?,
    val userType: String?,
    val userRole: String?,
    val companyABN:String?,
    val accreditations:String?=null
)
