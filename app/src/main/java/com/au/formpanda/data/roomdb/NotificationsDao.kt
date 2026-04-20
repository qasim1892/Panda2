package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse

@Dao
interface NotificationsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
     fun insertNotificationResponse(notificationResponse: NotificationResponse)

    @Query("SELECT * FROM notification_response")
    suspend fun getAllNotificationResponses(): List<NotificationResponse>

    @Query("DELETE from notification_response")
     fun deleteNotifications()
}