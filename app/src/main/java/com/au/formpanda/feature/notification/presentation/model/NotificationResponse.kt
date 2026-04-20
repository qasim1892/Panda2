/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.presentation.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.convertDateFormat
import com.au.formpanda.utils.Utils.DISPLAY_DATE_TIME_FORMAT
import com.au.formpanda.utils.Utils.DATE_FORMAT_WITH_SECONDS
import kotlinx.parcelize.Parcelize

@Entity(tableName = "notification_response")
@Parcelize
data class NotificationResponse(
    @PrimaryKey val id: Int = 0,
    val news: List<News>? = emptyList(),
    val notification: List<Notification>?,
    val totalUnreadNews: Int,
    val totalUnreadNotification: Int
) : Parcelable

@Parcelize
data class News(
    val id: Int?,
    val startDate: String,
    val title: String,
    val category: Int,
    val createdById: Int,
    val createdByName: String,
    val description: String,
    val endDate: String,
    val hasRead: Boolean,
    val updatedById: Int,
    val updatedByName: String
) : Parcelable

@Parcelize
data class Notification(
    val id: Int,
    val description: String,
    var hasRead: Boolean,
    val startDate: String?,
    val title: String,
) : Parcelable {
    val formattedDate: String
        get() {
            return startDate?.convertDateFormat(
                inputDate = DATE_FORMAT_WITH_SECONDS, outputFormat = DISPLAY_DATE_TIME_FORMAT
            ).toString()
        }
}
