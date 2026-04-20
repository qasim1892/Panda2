package com.au.formpanda.service

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.workDataOf
import com.au.formpanda.extensions.safeToInt
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.Keys.NOTIFICATION_WORK_MANAGER
import com.au.formpanda.utils.WorkManagerUtil
import com.au.formpanda.utils.enums.NotificationsKeys
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.data[NotificationsKeys.TITLE.value].safeUnwrap()
        val message = remoteMessage.data[NotificationsKeys.MESSAGE.value].safeUnwrap()
        val assignJobValue = remoteMessage.data[NotificationsKeys.ASSIGNED_JOB_ID.value].safeToInt()
        if (assignJobValue != 0) {
            val constraints =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val inputData = workDataOf(
                NotificationsKeys.ASSIGNED_JOB_ID.value to assignJobValue,
                NotificationsKeys.TITLE.value to title,
                NotificationsKeys.MESSAGE.value to message
            )
            WorkManagerUtil.enqueueOneTimeWork(
                context = this,
                workerClass = JobProcessingWorker::class.java,
                uniqueWorkName = "$NOTIFICATION_WORK_MANAGER $assignJobValue",
                inputData = inputData,
                constraints = constraints,
                existingWorkPolicy = ExistingWorkPolicy.REPLACE,
                isExpedited = true
            )
        }
    }
}

