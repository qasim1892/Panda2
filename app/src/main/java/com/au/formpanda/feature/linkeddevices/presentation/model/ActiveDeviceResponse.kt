/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.presentation.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.toLocalTimeFromUtc
import com.au.formpanda.utils.Utils.DISPLAY_DATE_TIME_FORMAT
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "devices_table")
data class ActiveDeviceResponse(
    @PrimaryKey val id: Int = 0,
    val appVersion: String = "",
    val deviceId: String = "",
    val deviceModel: String = "",
    val deviceName: String = "",
    val deviceOS: String = "",
    val platform: String = "",
    val userId: Int = 0,
    val isLoggedIn: Boolean = false,
    val logInDate: String = "",
    val createdOn: String = "",
    val createdBy: Int = 0,
    val deviceInformation: String = "",
    val isVerified: Boolean = false
) : Parcelable {
    val deviceInfo: String
        get() = "$deviceModel $platform - $deviceOS"
    val version: String
        get() = "App version $appVersion"

    val dateTime: String
        get() {
            return logInDate.toLocalTimeFromUtc(outputFormat = DISPLAY_DATE_TIME_FORMAT)
        }
}