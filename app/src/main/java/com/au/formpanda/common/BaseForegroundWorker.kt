package com.au.formpanda.common

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.au.formpanda.R

abstract class BaseForegroundWorker(
    appContext: Context, params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    final override suspend fun doWork(): Result {
        setForeground(foregroundInfo = createForegroundInfoInternal())
        return try {
            executeWork()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    protected abstract suspend fun executeWork(): Result

    override suspend fun getForegroundInfo(): ForegroundInfo {
        return createForegroundInfoInternal()
    }

    private fun createForegroundInfoInternal(): ForegroundInfo {
        return createForegroundInfo(
            notificationId = getNotificationId(),
            title = getNotificationTitle(),
            channelId = getChannelId(),
            channelName = getChannelName()
        )
    }

    protected open fun getNotificationId(): Int = 1001
    protected open fun getNotificationTitle(): String = "Syncing..."
    protected open fun getChannelId(): String = "default_foreground_channel"
    protected open fun getChannelName(): String = "Background Processing"

    private fun createForegroundInfo(
        notificationId: Int, title: String, channelId: String, channelName: String
    ): ForegroundInfo {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, channelName, NotificationManager.IMPORTANCE_LOW
            )
            val manager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val notification =
            NotificationCompat.Builder(applicationContext, channelId).setContentTitle(title)
                .setSmallIcon(R.mipmap.ic_launcher_circle).setOngoing(true).build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(notificationId, notification)
        }
    }
}
