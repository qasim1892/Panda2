/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.data.model

data class ResourcePhotosRequest(
    val captureTime: String,
    val description: String,
    val ipAddress: String,
    val isPhotoUpdate: Boolean,
    val latitude: String,
    val longitude: String,
    val performedByID: Int,
    val photoBase64: String,
    val title: String,
    val uploadTime: String,
    val userDeviceID: String
)