/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.presentation.model

data class ConnectedDeviceResponse(
    val createdBy: Int,
    val createdOn: String,
    val deviceId: String,
    val deviceInformation: String,
    val id: Int,
    val isLoggedIn: Boolean,
    val logInDate: String,
    val platform: String,
    val userId: Int
)