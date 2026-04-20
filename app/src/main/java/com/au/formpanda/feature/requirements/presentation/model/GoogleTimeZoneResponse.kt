/*
 * Copyright (c) Qasim Abbasi 2025.
 */

package com.au.formpanda.feature.requirements.presentation.model

data class GoogleTimeZoneResponse(
    val dstOffset: Int, // Daylight savings offset in seconds
    val rawOffset: Int,  // Time zone offset in seconds
    val status: String,  // API response status (e.g., OK)
    val timeZoneId: String,   // Time zone ID (e.g., "Asia/Karachi")
    val timeZoneName: String // Full name (e.g., "Pakistan Standard Time")
)
