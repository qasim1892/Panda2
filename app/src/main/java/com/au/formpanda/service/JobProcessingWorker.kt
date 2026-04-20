package com.au.formpanda.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.navigation.NavDeepLinkBuilder
import androidx.work.WorkerParameters
import com.au.formpanda.R
import com.au.formpanda.common.BaseForegroundWorker
import com.au.formpanda.data.roomdb.LoginUserDetailsDao
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.home.data.HomeRepository
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.main.MainActivity
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.JOB_ID
import com.au.formpanda.utils.Keys.JOB_TYPE_ID
import com.au.formpanda.utils.Keys.JOB_VISIT_STATUS_ID
import com.au.formpanda.utils.enums.NotificationsKeys
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import retrofit2.Response
import javax.inject.Inject

@HiltWorker
class JobProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val homeRepository: HomeRepository
) : BaseForegroundWorker(context, workerParams) {

    @Inject
    lateinit var loginUserDetailsDao: LoginUserDetailsDao

    override suspend fun executeWork(): Result {
        val jobId = inputData.getInt(NotificationsKeys.ASSIGNED_JOB_ID.value, 0)
        val title = inputData.getString(NotificationsKeys.TITLE.value) ?: ""
        val message = inputData.getString(NotificationsKeys.MESSAGE.value) ?: ""

        try {
            val userId = loginUserDetailsDao.getLoggedInUserId() ?: 0
            val jobResponse = homeRepository.getJobById(jobId = jobId, userId = userId)
            return if (jobResponse.isSuccessful.safeUnwrap()) {
                showNotification(
                    context = applicationContext,
                    jobId = jobId,
                    title = title,
                    message = message,
                    jobResponse = jobResponse
                )
                Result.success()
            } else {
                Result.retry()
            }

        } catch (_: Exception) {
            return Result.retry()
        }
    }

    private fun showNotification(
        context: Context,
        jobId: Int,
        title: String,
        message: String,
        jobResponse: Response<SuccessResponse<List<JobsListResponse>>>
    ) {
        val channelId = "job_notification_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Job Alerts", NotificationManager.IMPORTANCE_HIGH
            )
            channel.setShowBadge(true)
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
        val firstItem = jobResponse.body()?.data.safeCast<List<JobsListResponse>>()?.firstOrNull()
        val args = Bundle().apply {
            putInt(JOB_ID, jobId.safeUnwrap())
            putInt(JOB_TYPE_ID, firstItem?.jobTypeId.safeUnwrap())
            putInt(Keys.JOB_VISIT_ID, firstItem?.jobVisitId.safeUnwrap())
            putInt(JOB_VISIT_STATUS_ID, firstItem?.visitStatusId.safeUnwrap())
        }
        Keys.IS_FRAGMENT = context.getString(R.string.isOverview)
        val pendingIntent = NavDeepLinkBuilder(context).setGraph(R.navigation.main_graph)
            .setDestination(R.id.jobsFragment).setArguments(args)
            .setComponentName(MainActivity::class.java).createPendingIntent()

        val notification =
            NotificationCompat.Builder(context, channelId).setSmallIcon(R.mipmap.ic_launcher_circle)
                .setColor(Color.WHITE).setContentTitle(title).setContentText(message)
                .setContentIntent(pendingIntent).setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true).build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(jobId.hashCode(), notification)
    }

    override fun getNotificationTitle(): String {
        return "Syncing..."
    }

    override fun getChannelId(): String {
        return "job_processing_channel"
    }

    override fun getChannelName(): String {
        return "Sync Processing"
    }
}
